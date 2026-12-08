package cl.maderasfinas.reportes.service;

import cl.maderasfinas.reportes.client.BackendClient;
import cl.maderasfinas.reportes.dto.PedidoDto;
import cl.maderasfinas.reportes.dto.ReporteGuardadoDto;
import cl.maderasfinas.reportes.dto.ReporteVentasDto;
import cl.maderasfinas.reportes.dto.ReporteVentasDto.EstadoPago;
import cl.maderasfinas.reportes.dto.ReporteVentasDto.EstadoPedido;
import cl.maderasfinas.reportes.dto.ReporteVentasDto.ProductoVendido;
import cl.maderasfinas.reportes.dto.ReporteVentasDto.VentaDiaria;
import cl.maderasfinas.reportes.model.ReporteGuardado;
import cl.maderasfinas.reportes.repository.ReporteGuardadoRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReportesService {

    private static final ZoneId ZONA_CHILE =
        ZoneId.of("America/Santiago");
    private static final BigDecimal CERO = BigDecimal.ZERO;
    private static final List<String> ESTADOS_PEDIDO = List.of(
        "Pendiente",
        "En preparación",
        "Despachado",
        "Entregado",
        "Anulado"
    );

    private final BackendClient backendClient;
    private final ReporteGuardadoRepository reportes;
    private final ObjectMapper objectMapper;

    public ReportesService(
        BackendClient backendClient,
        ReporteGuardadoRepository reportes,
        ObjectMapper objectMapper
    ) {
        this.backendClient = backendClient;
        this.reportes = reportes;
        this.objectMapper = objectMapper;
    }

    public ReporteVentasDto generarReporte(
        LocalDate desde,
        LocalDate hasta,
        String token
    ) {
        LocalDate fechaHasta = hasta == null
            ? LocalDate.now(ZONA_CHILE)
            : hasta;
        LocalDate fechaDesde = desde == null
            ? fechaHasta.withDayOfMonth(1)
            : desde;

        validarFechas(fechaDesde, fechaHasta);

        List<PedidoDto> pedidos = backendClient.obtenerPedidos(token)
            .stream()
            .filter(pedido -> pedido.creadoEn() != null)
            .filter(pedido -> {
                LocalDate fecha = pedido.creadoEn()
                    .atZone(ZONA_CHILE)
                    .toLocalDate();
                return !fecha.isBefore(fechaDesde)
                    && !fecha.isAfter(fechaHasta);
            })
            .toList();

        List<PedidoDto> pedidosActivos = pedidos.stream()
            .filter(pedido -> !pedido.esAnulado())
            .toList();

        List<PedidoDto> pagosAprobados = pedidos.stream()
            .filter(this::pagoAprobado)
            .toList();
        List<PedidoDto> pagosPendientes = pedidos.stream()
            .filter(pedido -> estadoPago(pedido).equals("PENDIENTE"))
            .toList();
        List<PedidoDto> pagosRechazados = pedidos.stream()
            .filter(pedido -> estadoPago(pedido).equals("RECHAZADO"))
            .toList();

        BigDecimal totalVentas = sumarVentas(pedidosActivos);
        BigDecimal totalEntregado = sumarVentas(
            pedidos.stream().filter(PedidoDto::esEntregado).toList()
        );
        BigDecimal totalAnulado = sumarVentas(
            pedidos.stream().filter(PedidoDto::esAnulado).toList()
        );

        BigDecimal montoAprobado = sumarPagos(pagosAprobados);
        BigDecimal montoPendiente = sumarPagos(pagosPendientes);
        BigDecimal montoRechazado = sumarPagos(pagosRechazados);

        BigDecimal ticket = pedidosActivos.isEmpty()
            ? CERO
            : totalVentas.divide(
                BigDecimal.valueOf(pedidosActivos.size()),
                2,
                RoundingMode.HALF_UP
            );

        return new ReporteVentasDto(
            fechaDesde,
            fechaHasta,
            Instant.now(),
            "CLP",
            pedidos.size(),
            contarPedido(pedidos, "Pendiente"),
            contarPedido(pedidos, "En preparación"),
            contarPedido(pedidos, "Despachado"),
            contarPedido(pedidos, "Entregado"),
            contarPedido(pedidos, "Anulado"),
            pedidosActivos.stream()
                .mapToLong(PedidoDto::totalUnidades)
                .sum(),
            totalVentas,
            totalEntregado,
            totalAnulado,
            ticket,
            pedidos.stream().filter(p -> p.pago() != null).count(),
            pagosAprobados.size(),
            pagosPendientes.size(),
            pagosRechazados.size(),
            montoAprobado,
            montoPendiente,
            montoRechazado,
            generarVentasDiarias(pedidosActivos, fechaDesde, fechaHasta),
            generarProductosMasVendidos(pedidosActivos),
            generarEstadosPedido(pedidos),
            generarEstadosPago(pedidos)
        );
    }

    @Transactional
    public ReporteGuardadoDto generarYGuardar(
        String nombre,
        String descripcion,
        LocalDate desde,
        LocalDate hasta,
        String token
    ) {
        if (nombre == null || nombre.isBlank() || nombre.trim().length() > 100) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El nombre es obligatorio y admite hasta 100 caracteres"
            );
        }

        ReporteVentasDto contenido = generarReporte(desde, hasta, token);
        String json;

        try {
            json = objectMapper.writeValueAsString(contenido);
        } catch (JsonProcessingException error) {
            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "No se pudo guardar el contenido del reporte"
            );
        }

        ReporteGuardado guardado = reportes.saveAndFlush(
            new ReporteGuardado(
                nombre.trim(),
                limpiar(descripcion),
                contenido.desde(),
                contenido.hasta(),
                json
            )
        );

        return ReporteGuardadoDto.desde(guardado);
    }

    @Transactional(readOnly = true)
    public List<ReporteGuardadoDto> listarGuardados() {
        return reportes.findAllByOrderByCreadoEnDesc()
            .stream()
            .map(ReporteGuardadoDto::desde)
            .toList();
    }

    @Transactional(readOnly = true)
    public ReporteGuardadoDto buscarGuardado(Long id) {
        return ReporteGuardadoDto.desde(buscar(id));
    }

    @Transactional
    public ReporteGuardadoDto actualizarGuardado(
        Long id,
        ReporteGuardadoDto.SolicitudNombre solicitud
    ) {
        if (solicitud == null || solicitud.nombre() == null
            || solicitud.nombre().isBlank()
            || solicitud.nombre().trim().length() > 100) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El nombre es obligatorio y admite hasta 100 caracteres"
            );
        }

        ReporteGuardado reporte = buscar(id);
        reporte.actualizar(
            solicitud.nombre().trim(),
            limpiar(solicitud.descripcion())
        );

        return ReporteGuardadoDto.desde(reportes.saveAndFlush(reporte));
    }

    @Transactional
    public void eliminarGuardado(Long id) {
        reportes.delete(buscar(id));
    }

    private ReporteGuardado buscar(Long id) {
        return reportes.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Reporte guardado no encontrado"
            ));
    }

    private void validarFechas(LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La fecha inicial no puede ser posterior a la fecha final"
            );
        }
        if (ChronoUnit.DAYS.between(desde, hasta) > 365) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El reporte admite un máximo de 366 días"
            );
        }
    }

    private long contarPedido(List<PedidoDto> pedidos, String estado) {
        return pedidos.stream()
            .filter(pedido -> estado.equalsIgnoreCase(pedido.estado()))
            .count();
    }

    private BigDecimal sumarVentas(List<PedidoDto> pedidos) {
        return pedidos.stream()
            .map(PedidoDto::total)
            .reduce(CERO, BigDecimal::add);
    }

    private BigDecimal sumarPagos(List<PedidoDto> pedidos) {
        return pedidos.stream()
            .filter(pedido -> pedido.pago() != null)
            .map(pedido -> pedido.pago().montoSeguro())
            .reduce(CERO, BigDecimal::add);
    }

    private String estadoPago(PedidoDto pedido) {
        return pedido.pago() == null || pedido.pago().estado() == null
            ? "SIN PAGO"
            : pedido.pago().estado().trim().toUpperCase();
    }

    private boolean pagoAprobado(PedidoDto pedido) {
        return pedido.pago() != null && pedido.pago().aprobado();
    }

    private LocalDate fecha(PedidoDto pedido) {
        return pedido.creadoEn().atZone(ZONA_CHILE).toLocalDate();
    }

    private List<VentaDiaria> generarVentasDiarias(
        List<PedidoDto> pedidos,
        LocalDate desde,
        LocalDate hasta
    ) {
        List<VentaDiaria> resultado = new ArrayList<>();

        for (LocalDate dia = desde; !dia.isAfter(hasta); dia = dia.plusDays(1)) {
            LocalDate fechaDia = dia;
            List<PedidoDto> delDia = pedidos.stream()
                .filter(pedido -> fecha(pedido).equals(fechaDia))
                .toList();

            resultado.add(new VentaDiaria(
                fechaDia,
                delDia.size(),
                delDia.stream().mapToLong(PedidoDto::totalUnidades).sum(),
                sumarVentas(delDia)
            ));
        }

        return resultado;
    }

    private List<ProductoVendido> generarProductosMasVendidos(
        List<PedidoDto> pedidos
    ) {
        Map<String, ProductoVendido> acumulados = new HashMap<>();

        for (PedidoDto pedido : pedidos) {
            for (PedidoDto.ArticuloPedidoDto articulo : pedido.articulos()) {
                ProductoVendido anterior = acumulados.get(articulo.codigo());
                long cantidad = articulo.cantidad()
                    + (anterior == null ? 0 : anterior.cantidadVendida());
                BigDecimal monto = articulo.subtotal()
                    .add(anterior == null ? CERO : anterior.montoTotal());

                acumulados.put(
                    articulo.codigo(),
                    new ProductoVendido(
                        articulo.codigo(),
                        articulo.nombre(),
                        cantidad,
                        monto
                    )
                );
            }
        }

        return acumulados.values().stream()
            .sorted(
                Comparator.comparingLong(ProductoVendido::cantidadVendida)
                    .reversed()
                    .thenComparing(
                        ProductoVendido::montoTotal,
                        Comparator.reverseOrder()
                    )
                    .thenComparing(ProductoVendido::codigo)
            )
            .toList();
    }

    private List<EstadoPedido> generarEstadosPedido(
        List<PedidoDto> pedidos
    ) {
        return ESTADOS_PEDIDO.stream()
            .map(estado -> {
                List<PedidoDto> filtrados = pedidos.stream()
                    .filter(p -> estado.equalsIgnoreCase(p.estado()))
                    .toList();
                return new EstadoPedido(
                    estado,
                    filtrados.size(),
                    sumarVentas(filtrados)
                );
            })
            .toList();
    }

    private List<EstadoPago> generarEstadosPago(List<PedidoDto> pedidos) {
        Map<String, List<PedidoDto>> agrupados = new HashMap<>();

        for (PedidoDto pedido : pedidos) {
            agrupados.computeIfAbsent(
                estadoPago(pedido),
                ignorado -> new ArrayList<>()
            ).add(pedido);
        }

        return agrupados.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .map(entrada -> new EstadoPago(
                entrada.getKey(),
                entrada.getValue().size(),
                sumarPagos(entrada.getValue())
            ))
            .toList();
    }

    private String limpiar(String texto) {
        return texto == null || texto.isBlank()
            ? null
            : texto.trim();
    }
}