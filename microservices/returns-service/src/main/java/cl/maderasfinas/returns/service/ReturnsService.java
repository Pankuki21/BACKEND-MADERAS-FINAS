package cl.maderasfinas.returns.service;

import cl.maderasfinas.returns.client.BackendClient;
import cl.maderasfinas.returns.client.BackendClient.ArticuloVentaExterna;
import cl.maderasfinas.returns.client.BackendClient.VentaExterna;
import cl.maderasfinas.returns.dto.DespachoDto;
import cl.maderasfinas.returns.dto.ReturnRequestDto;
import cl.maderasfinas.returns.dto.ReturnRequestDto.ReturnItemDto;
import cl.maderasfinas.returns.dto.ReturnResponseDto;
import cl.maderasfinas.returns.dto.ReturnResponseDto.ReturnItemResponseDto;
import cl.maderasfinas.returns.model.Despacho;
import cl.maderasfinas.returns.model.Devolucion;
import cl.maderasfinas.returns.repository.DespachoRepository;
import cl.maderasfinas.returns.repository.DevolucionRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReturnsService {

    private final BackendClient servicios;
    private final DevolucionRepository devoluciones;
    private final DespachoRepository despachos;

    public ReturnsService(
        BackendClient servicios,
        DevolucionRepository devoluciones,
        DespachoRepository despachos
    ) {
        this.servicios = servicios;
        this.devoluciones = devoluciones;
        this.despachos = despachos;
    }

    @Transactional(readOnly = true)
    public List<ReturnResponseDto> obtenerDevoluciones(
        String pedidoId
    ) {
        if (pedidoId == null || pedidoId.isBlank()) {
            return devoluciones.findAllByOrderByFechaRegistroDesc()
                .stream()
                .map(this::respuestaDevolucion)
                .toList();
        }

        validarId(pedidoId, "PED-");

        return devoluciones.findByVentaIdOrderByFechaRegistroDesc(pedidoId)
            .stream()
            .map(this::respuestaDevolucion)
            .toList();
    }

    @Transactional(readOnly = true)
    public ReturnResponseDto obtenerDevolucion(String id) {
        long numero = validarId(id, "DEV-");

        Devolucion devolucion = devoluciones.findById(numero)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Devolución no encontrada"
            ));

        return respuestaDevolucion(devolucion);
    }

    @Transactional
    public ReturnResponseDto registrarDevolucion(
        ReturnRequestDto solicitud,
        String claveIdempotencia,
        String token,
        String registradoPor
    ) {
        validarClave(claveIdempotencia);

        var existente = devoluciones
            .findByClaveIdempotencia(claveIdempotencia);

        if (existente.isPresent()) {
            return respuestaDevolucion(existente.get());
        }

        validarSolicitud(solicitud);

        VentaExterna venta = servicios.obtenerVenta(
            solicitud.pedidoId(),
            token
        );

        if (!"Entregado".equalsIgnoreCase(venta.estado())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Solo se pueden devolver productos de ventas entregadas"
            );
        }

        Map<String, ArticuloVentaExterna> articulosComprados =
            agruparCompra(venta);

        Map<String, Integer> yaDevueltos =
            cantidadesDevueltas(solicitud.pedidoId());

        Map<String, ReturnItemDto> solicitudPorCodigo =
            validarYNormalizarArticulos(
                solicitud.articulos(),
                articulosComprados,
                yaDevueltos
            );

        BigDecimal monto = BigDecimal.ZERO;
        long unidadesSolicitadas = 0;
        long unidadesRepuestas = 0;
        boolean devolucionCompleta = true;

        for (Map.Entry<String, ReturnItemDto> entrada
            : solicitudPorCodigo.entrySet()) {
            String codigo = entrada.getKey();
            ReturnItemDto item = entrada.getValue();
            ArticuloVentaExterna comprado = articulosComprados.get(codigo);

            monto = monto.add(
                comprado.precio().multiply(
                    BigDecimal.valueOf(item.cantidad())
                )
            );

            unidadesSolicitadas += item.cantidad();

            if (Boolean.TRUE.equals(item.reponerStock())) {
                unidadesRepuestas += item.cantidad();
            }
        }

        for (Map.Entry<String, ArticuloVentaExterna> entrada
            : articulosComprados.entrySet()) {
            String codigo = entrada.getKey();
            int devueltoAntes = yaDevueltos.getOrDefault(codigo, 0);
            int devueltoAhora = solicitudPorCodigo.containsKey(codigo)
                ? solicitudPorCodigo.get(codigo).cantidad()
                : 0;

            if (devueltoAntes + devueltoAhora
                < entrada.getValue().cantidad()) {
                devolucionCompleta = false;
                break;
            }
        }

        String motivo = solicitud.motivo().trim();
        String operador = registradoPor == null || registradoPor.isBlank()
            ? "administrador"
            : registradoPor;

        Devolucion devolucion = new Devolucion(
            solicitud.pedidoId(),
            venta.cliente(),
            motivo,
            devolucionCompleta ? "Total" : "Parcial",
            operador,
            claveIdempotencia,
            monto
        );

        List<ReturnItemResponseDto> detallesRespuesta = new ArrayList<>();

        for (Map.Entry<String, ReturnItemDto> entrada
            : solicitudPorCodigo.entrySet()) {
            String codigo = entrada.getKey();
            ReturnItemDto solicitado = entrada.getValue();
            ArticuloVentaExterna comprado = articulosComprados.get(codigo);
            boolean reponer = Boolean.TRUE.equals(
                solicitado.reponerStock()
            );

            if (reponer) {
                servicios.registrarEntradaInventario(
                    codigo,
                    solicitado.cantidad(),
                    "Devolución " + claveIdempotencia,
                    token
                );
            }

            devolucion.agregarArticulo(new Devolucion.Linea(
                codigo,
                comprado.nombre(),
                comprado.cantidad(),
                solicitado.cantidad(),
                comprado.precio(),
                reponer
            ));

            BigDecimal subtotal = comprado.precio().multiply(
                BigDecimal.valueOf(solicitado.cantidad())
            );

            detallesRespuesta.add(new ReturnItemResponseDto(
                codigo,
                comprado.nombre(),
                comprado.cantidad(),
                solicitado.cantidad(),
                comprado.precio(),
                subtotal,
                reponer
            ));
        }

        Devolucion guardada = devoluciones.saveAndFlush(devolucion);

        return new ReturnResponseDto(
            "DEV-" + guardada.getId(),
            guardada.getVentaId(),
            guardada.getCliente(),
            guardada.getMotivo(),
            guardada.getEstado(),
            guardada.getTipoDevolucion(),
            unidadesSolicitadas,
            unidadesRepuestas,
            guardada.getMontoDevolucion(),
            "CLP",
            guardada.getRegistradoPor(),
            guardada.getFechaRegistro(),
            detallesRespuesta
        );
    }

    @Transactional(readOnly = true)
    public List<DespachoDto.Respuesta> obtenerDespachos() {
        return despachos.findAllByOrderByCreadoEnDesc()
            .stream()
            .map(this::respuestaDespacho)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<DespachoDto.Respuesta> obtenerDespachosDeCliente(String email) {
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "No se pudo identificar al cliente"
            );
        }
        return despachos.findAllByEmailIgnoreCaseOrderByCreadoEnDesc(email.trim())
            .stream()
            .map(this::respuestaDespacho)
            .toList();
    }

    @Transactional(readOnly = true)
    public DespachoDto.Respuesta obtenerDespacho(Long id) {
        return respuestaDespacho(buscarDespacho(id));
    }

    @Transactional
    public DespachoDto.Respuesta crearDespacho(
        DespachoDto.Solicitud solicitud,
        String token,
        String solicitante,
        boolean esCliente
    ) {
        validarId(solicitud.ventaId(), "PED-");

        VentaExterna venta = servicios.obtenerVenta(
            solicitud.ventaId(),
            token
        );

        if (esCliente && (solicitante == null || solicitante.isBlank()
            || venta.email() == null
            || !venta.email().equalsIgnoreCase(solicitante))) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Solo puedes crear el despacho de una venta de tu cuenta"
            );
        }

        var despachoExistente = despachos.findByVentaId(solicitud.ventaId());
        if (despachoExistente.isPresent()) {
            return respuestaDespacho(despachoExistente.get());
        }

        if ("Anulado".equalsIgnoreCase(venta.estado())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se puede despachar una venta anulada"
            );
        }

        Despacho despacho = new Despacho(
            solicitud.ventaId(),
            venta.cliente(),
            venta.email(),
            solicitud.direccion().trim(),
            limpiar(solicitud.piso()),
            solicitud.region().trim(),
            solicitud.comuna().trim(),
            limpiar(solicitud.indicaciones()),
            limpiar(solicitud.transportista()),
            generarCodigoSeguimiento()
        );

        servicios.actualizarEstadoVenta(
            solicitud.ventaId(),
            "En preparación",
            token
        );

        return respuestaDespacho(despachos.saveAndFlush(despacho));
    }

    @Transactional
    public DespachoDto.Respuesta actualizarDespacho(
        Long id,
        DespachoDto.Actualizacion actualizacion,
        String token
    ) {
        Despacho despacho = buscarDespacho(id);
        String estado = actualizacion.estado().trim();

        if (!List.of(
            "Preparando",
            "Despachado",
            "Entregado",
            "Anulado"
        ).contains(estado)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Estado de despacho inválido"
            );
        }

        String estadoVenta = switch (estado) {
            case "Preparando" -> "En preparación";
            case "Despachado" -> "Despachado";
            case "Entregado" -> "Entregado";
            case "Anulado" -> "Anulado";
            default -> throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Estado de despacho inválido"
            );
        };

        servicios.actualizarEstadoVenta(
            despacho.getVentaId(),
            estadoVenta,
            token
        );

        String codigoSeguimiento = limpiar(
            actualizacion.codigoSeguimiento()
        );
        if (codigoSeguimiento == null) {
            codigoSeguimiento = despacho.getCodigoSeguimiento();
        }
        if (codigoSeguimiento == null) {
            codigoSeguimiento = generarCodigoSeguimiento();
        }

        despacho.actualizar(
            estado,
            limpiar(actualizacion.transportista()),
            codigoSeguimiento,
            limpiar(actualizacion.observacion())
        );

        return respuestaDespacho(despachos.saveAndFlush(despacho));
    }

    @Transactional
    public void eliminarDespacho(Long id, String token) {
        Despacho despacho = buscarDespacho(id);

        if (!List.of("Preparando", "Anulado")
            .contains(despacho.getEstado())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Solo se puede eliminar un despacho en preparación o anulado"
            );
        }

        if ("Preparando".equals(despacho.getEstado())) {
            servicios.actualizarEstadoVenta(
                despacho.getVentaId(),
                "Pendiente",
                token
            );
        }

        despachos.delete(despacho);
    }

    private Map<String, ArticuloVentaExterna> agruparCompra(
        VentaExterna venta
    ) {
        if (venta.articulos() == null || venta.articulos().isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La venta no contiene artículos"
            );
        }

        Map<String, ArticuloVentaExterna> compra = new HashMap<>();

        for (ArticuloVentaExterna item : venta.articulos()) {
            if (item.codigo() == null || item.precio() == null
                || item.cantidad() < 1) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "La venta contiene un artículo inválido"
                );
            }

            String codigo = normalizarCodigo(item.codigo());
            ArticuloVentaExterna anterior = compra.get(codigo);

            if (anterior == null) {
                compra.put(codigo, new ArticuloVentaExterna(
                    codigo,
                    item.nombre(),
                    item.precio(),
                    item.cantidad()
                ));
            } else {
                compra.put(codigo, new ArticuloVentaExterna(
                    codigo,
                    anterior.nombre(),
                    anterior.precio(),
                    anterior.cantidad() + item.cantidad()
                ));
            }
        }

        return compra;
    }

    private Map<String, Integer> cantidadesDevueltas(String pedidoId) {
        Map<String, Integer> cantidades = new HashMap<>();

        for (Devolucion devolucion :
            devoluciones.findByVentaIdOrderByFechaRegistroDesc(pedidoId)) {
            for (Devolucion.Linea linea : devolucion.getArticulos()) {
                cantidades.merge(
                    linea.getCodigo(),
                    linea.getCantidadDevuelta(),
                    Integer::sum
                );
            }
        }

        return cantidades;
    }

    private Map<String, ReturnItemDto> validarYNormalizarArticulos(
        List<ReturnItemDto> articulos,
        Map<String, ArticuloVentaExterna> compra,
        Map<String, Integer> yaDevueltos
    ) {
        if (articulos == null || articulos.isEmpty() || articulos.size() > 100) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La devolución debe incluir entre 1 y 100 artículos"
            );
        }

        Map<String, ReturnItemDto> solicitados = new HashMap<>();

        for (ReturnItemDto item : articulos) {
            if (item == null || item.codigo() == null
                || item.cantidad() == null || item.cantidad() < 1
                || item.reponerStock() == null) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Artículo de devolución inválido"
                );
            }

            String codigo = normalizarCodigo(item.codigo());

            if (solicitados.containsKey(codigo)) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No repitas el mismo producto en la solicitud"
                );
            }

            ArticuloVentaExterna comprado = compra.get(codigo);
            if (comprado == null) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El producto no pertenece a la venta: " + codigo
                );
            }

            int disponible = comprado.cantidad()
                - yaDevueltos.getOrDefault(codigo, 0);

            if (item.cantidad() > disponible) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La cantidad supera lo que queda por devolver: " + codigo
                );
            }

            solicitados.put(codigo, new ReturnItemDto(
                codigo,
                item.cantidad(),
                item.reponerStock()
            ));
        }

        return solicitados;
    }

    private void validarSolicitud(ReturnRequestDto solicitud) {
        if (solicitud == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La solicitud es obligatoria"
            );
        }

        validarId(solicitud.pedidoId(), "PED-");

        if (solicitud.motivo() == null
            || solicitud.motivo().trim().length() < 5
            || solicitud.motivo().trim().length() > 500) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El motivo debe tener entre 5 y 500 caracteres"
            );
        }
    }

    private ReturnResponseDto respuestaDevolucion(
        Devolucion devolucion
    ) {
        List<ReturnItemResponseDto> articulos =
            devolucion.getArticulos().stream()
                .map(linea -> new ReturnItemResponseDto(
                    linea.getCodigo(),
                    linea.getNombre(),
                    linea.getCantidadComprada(),
                    linea.getCantidadDevuelta(),
                    linea.getPrecioUnitario(),
                    linea.getSubtotal(),
                    linea.isStockRepuesto()
                ))
                .toList();

        long unidades = devolucion.getArticulos().stream()
            .mapToLong(Devolucion.Linea::getCantidadDevuelta)
            .sum();

        long repuestas = devolucion.getArticulos().stream()
            .filter(Devolucion.Linea::isStockRepuesto)
            .mapToLong(Devolucion.Linea::getCantidadDevuelta)
            .sum();

        return new ReturnResponseDto(
            "DEV-" + devolucion.getId(),
            devolucion.getVentaId(),
            devolucion.getCliente(),
            devolucion.getMotivo(),
            devolucion.getEstado(),
            devolucion.getTipoDevolucion(),
            unidades,
            repuestas,
            devolucion.getMontoDevolucion(),
            "CLP",
            devolucion.getRegistradoPor(),
            devolucion.getFechaRegistro(),
            articulos
        );
    }

    private Despacho buscarDespacho(Long id) {
        return despachos.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Despacho no encontrado"
            ));
    }

    private DespachoDto.Respuesta respuestaDespacho(Despacho despacho) {
        return new DespachoDto.Respuesta(
            "DES-" + despacho.getId(),
            despacho.getVentaId(),
            despacho.getCliente(),
            despacho.getEmail(),
            despacho.getDireccion(),
            despacho.getPiso(),
            despacho.getRegion(),
            despacho.getComuna(),
            despacho.getIndicaciones(),
            despacho.getTransportista(),
            despacho.getCodigoSeguimiento(),
            despacho.getEstado(),
            despacho.getObservacion(),
            despacho.getCreadoEn(),
            despacho.getActualizadoEn()
        );
    }

    private static long validarId(String valor, String prefijo) {
        if (valor == null || !valor.matches(
            prefijo + "[1-9][0-9]*"
        )) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Identificador inválido"
            );
        }

        try {
            return Long.parseLong(valor.substring(prefijo.length()));
        } catch (NumberFormatException error) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Identificador fuera de rango"
            );
        }
    }

    private static String normalizarCodigo(String codigo) {
        return codigo.trim().toUpperCase(Locale.ROOT);
    }

    private static String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private static String generarCodigoSeguimiento() {
        return "MF-" + UUID.randomUUID()
            .toString()
            .replace("-", "")
            .substring(0, 12)
            .toUpperCase(Locale.ROOT);
    }

    private static void validarClave(String clave) {
        if (clave == null || !clave.matches("[A-Za-z0-9._:-]{1,64}")) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Clave de idempotencia inválida"
            );
        }
    }
}
