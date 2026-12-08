package cl.maderasfinas.backend.service;

import cl.maderasfinas.backend.dto.ReturnDtos.*;
import cl.maderasfinas.backend.model.*;
import cl.maderasfinas.backend.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

@Service
public class ProductReturnService {

    private final ProductReturnRepository returns;
    private final OrderRepository orders;
    private final ProductRepository products;
    private final EntityManager entityManager;

    public ProductReturnService(
        ProductReturnRepository returns,
        OrderRepository orders,
        ProductRepository products,
        EntityManager entityManager
    ) {
        this.returns = returns;
        this.orders = orders;
        this.products = products;
        this.entityManager = entityManager;
    }

    private record Compra(
        Long productoId,
        String codigo,
        String nombre,
        int cantidad,
        BigDecimal precio
    ) {}

    private record CantidadSolicitada(
        int cantidad,
        boolean reponerStock
    ) {}

    // CONSULTAR TODAS LAS DEVOLUCIONES

    @Transactional(readOnly = true)
    public List<ReturnResponse> all(String pedidoId) {

        List<ProductReturn> resultado;

        if (pedidoId == null || pedidoId.isBlank()) {

            resultado =
                returns.findAllByOrderByFechaRegistroDesc();

        } else {

            Long id = extraerId(pedidoId, "PED-");

            resultado =
                returns.findByPedido_IdOrderByFechaRegistroDesc(id);

        }

        return resultado.stream()
            .map(ReturnResponse::from)
            .toList();
    }

    // CONSULTAR DEVOLUCION POR ID

    @Transactional(readOnly = true)
    public ReturnResponse byId(String devolucionId) {

        Long id = extraerId(devolucionId, "DEV-");

        return returns.findById(id)
            .map(ReturnResponse::from)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Devolucion no encontrada"
                )
            );
    }

    // REGISTRAR DEVOLUCION

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ReturnResponse create(
        ReturnRequest solicitud,
        String claveIdempotencia,
        String registradoPor
    ) {

        validarSolicitud(
            solicitud,
            claveIdempotencia,
            registradoPor
        );

        Long pedidoId =
            extraerId(solicitud.pedidoId(), "PED-");

        String motivo = solicitud.motivo().trim();

        Map<String, CantidadSolicitada> cantidades =
            agruparSolicitud(solicitud.articulos());

        String clave = sha256(
            registradoPor.length() + ":" +
            registradoPor + ":" +
            claveIdempotencia
        );

        String huella = generarHuella(
            pedidoId,
            motivo,
            cantidades
        );

        // BLOQUEAR PEDIDO

        PurchaseOrder pedido =
            orders.findByIdForUpdate(pedidoId)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pedido no encontrado"
                    )
                );

        // EVITAR REGISTROS DUPLICADOS

        Optional<ProductReturn> existente =
            returns.findByClaveIdempotencia(clave);

        if (existente.isPresent()) {

            ProductReturn anterior = existente.get();

            if (
                !anterior.getHuellaSolicitud().equals(huella) ||
                !anterior.getRegistradoPor().equals(registradoPor)
            ) {

                throw conflicto(
                    "La clave de idempotencia ya fue utilizada"
                );
            }

            return ReturnResponse.from(anterior);
        }

        // VALIDAR ESTADO DEL PEDIDO

        if (!"Entregado".equals(pedido.getEstado())) {

            throw conflicto(
                "Solo se permiten devoluciones de pedidos entregados"
            );
        }

        Map<String, Compra> compras =
            obtenerCompras(pedido);

        Map<String, Long> anteriores =
            obtenerDevolucionesAnteriores(pedidoId);

        // VALIDAR CANTIDADES

        for (var entrada : cantidades.entrySet()) {

            String codigo = entrada.getKey();

            Compra compra = compras.get(codigo);

            if (compra == null) {

                throw solicitudInvalida(
                    "El producto no pertenece al pedido: " + codigo
                );
            }

            long devuelto =
                anteriores.getOrDefault(codigo, 0L);

            long disponible =
                (long) compra.cantidad() - devuelto;

            if (entrada.getValue().cantidad() > disponible) {

                throw conflicto(
                    "Cantidad superior a la disponible para devolver: "
                    + codigo
                );
            }
        }

        // CALCULAR TIPO DE DEVOLUCION

        long unidadesCompradas = compras.values()
            .stream()
            .mapToLong(Compra::cantidad)
            .sum();

        long unidadesAnteriores = anteriores.values()
            .stream()
            .mapToLong(Long::longValue)
            .sum();

        long unidadesActuales = cantidades.values()
            .stream()
            .mapToLong(CantidadSolicitada::cantidad)
            .sum();

        String tipo =
            unidadesAnteriores + unidadesActuales
                == unidadesCompradas
                    ? "Total"
                    : "Parcial";

        ProductReturn devolucion = new ProductReturn(
            pedido,
            motivo,
            tipo,
            registradoPor,
            clave,
            huella
        );

        // PROCESAR PRODUCTOS

        for (var entrada : cantidades.entrySet()) {

            String codigo = entrada.getKey();

            Compra compra = compras.get(codigo);

            CantidadSolicitada cantidad =
                entrada.getValue();

            if (cantidad.reponerStock()) {

                Product producto =
                    products.findByIdForUpdate(
                        compra.productoId()
                    ).orElseThrow(() ->
                        conflicto(
                            "Producto no disponible: " + codigo
                        )
                    );

                entityManager.refresh(
                    producto,
                    LockModeType.PESSIMISTIC_WRITE
                );

                try {

                    producto.restoreStock(
                        cantidad.cantidad()
                    );

                } catch (IllegalArgumentException error) {

                    throw conflicto(error.getMessage());

                }
            }

            devolucion.agregarArticulo(
                new ProductReturn.ReturnLine(
                    compra.codigo(),
                    compra.nombre(),
                    compra.cantidad(),
                    cantidad.cantidad(),
                    compra.precio(),
                    cantidad.reponerStock()
                )
            );
        }

        // GUARDAR DEVOLUCION

        try {

            ProductReturn guardada =
                returns.saveAndFlush(devolucion);

            return ReturnResponse.from(guardada);

        } catch (DataIntegrityViolationException error) {

            throw conflicto(
                "Conflicto al registrar la devolucion. Reintente con la misma clave."
            );
        }
    }

    // VALIDAR SOLICITUD

    private void validarSolicitud(
        ReturnRequest solicitud,
        String clave,
        String usuario
    ) {

        if (
            solicitud == null ||
            solicitud.pedidoId() == null ||
            solicitud.motivo() == null ||
            solicitud.motivo().trim().length() < 5 ||
            solicitud.motivo().length() > 500 ||
            solicitud.articulos() == null ||
            solicitud.articulos().isEmpty() ||
            solicitud.articulos().size() > 100
        ) {

            throw solicitudInvalida(
                "Datos de devolucion invalidos"
            );
        }

        if (
            clave == null ||
            !clave.matches("[A-Za-z0-9._:-]{1,64}")
        ) {

            throw solicitudInvalida(
                "La clave de idempotencia es obligatoria o invalida"
            );
        }

        if (
            usuario == null ||
            usuario.isBlank() ||
            usuario.length() > 120
        ) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Usuario no autorizado"
            );
        }
    }

    // AGRUPAR PRODUCTOS SOLICITADOS

    private Map<String, CantidadSolicitada> agruparSolicitud(
        List<ReturnItemRequest> articulos
    ) {

        Map<String, CantidadSolicitada> resultado =
            new TreeMap<>();

        for (ReturnItemRequest articulo : articulos) {

            if (
                articulo == null ||
                articulo.codigo() == null ||
                articulo.codigo().isBlank() ||
                articulo.codigo().length() > 20 ||
                articulo.cantidad() == null ||
                articulo.cantidad() < 1 ||
                articulo.reponerStock() == null
            ) {

                throw solicitudInvalida(
                    "Producto o cantidad invalida"
                );
            }

            String codigo = normalizar(
                articulo.codigo()
            );

            if (resultado.containsKey(codigo)) {

                throw solicitudInvalida(
                    "Producto repetido en la solicitud: " + codigo
                );
            }

            resultado.put(
                codigo,
                new CantidadSolicitada(
                    articulo.cantidad(),
                    articulo.reponerStock()
                )
            );
        }

        return resultado;
    }

    // RECUPERAR PRODUCTOS Y PRECIOS ORIGINALES

    private Map<String, Compra> obtenerCompras(
        PurchaseOrder pedido
    ) {

        Map<String, Compra> compras = new TreeMap<>();

        for (OrderLine linea : pedido.getArticulos()) {

            Product producto = linea.getProducto();

            String codigo =
                normalizar(producto.getCodigo());

            Compra previa = compras.get(codigo);

            int cantidad = linea.getCantidad();

            if (previa != null) {

                if (
                    !previa.productoId().equals(producto.getId()) ||
                    previa.precio().compareTo(
                        linea.getPrecioUnitario()
                    ) != 0
                ) {

                    throw conflicto(
                        "El pedido contiene detalles historicos ambiguos: "
                        + codigo
                    );
                }

                try {

                    cantidad = Math.addExact(
                        previa.cantidad(),
                        cantidad
                    );

                } catch (ArithmeticException error) {

                    throw conflicto(
                        "Cantidad historica fuera de rango"
                    );
                }
            }

            compras.put(
                codigo,
                new Compra(
                    producto.getId(),
                    producto.getCodigo(),
                    previa == null
                        ? linea.getNombreProducto()
                        : previa.nombre(),
                    cantidad,
                    linea.getPrecioUnitario()
                )
            );
        }

        return compras;
    }

    // RECUPERAR DEVOLUCIONES ANTERIORES

    private Map<String, Long> obtenerDevolucionesAnteriores(
        Long pedidoId
    ) {

        Map<String, Long> cantidades =
            new HashMap<>();

        List<ProductReturn> historial =
            returns.findByPedido_IdOrderByFechaRegistroDesc(
                pedidoId
            );

        for (ProductReturn devolucion : historial) {

            for (
                ProductReturn.ReturnLine articulo
                : devolucion.getArticulos()
            ) {

                cantidades.merge(
                    normalizar(articulo.getCodigo()),
                    (long) articulo.getCantidadDevuelta(),
                    Long::sum
                );
            }
        }

        return cantidades;
    }

    // GENERAR HUELLA DE LA SOLICITUD

    private String generarHuella(
        Long pedidoId,
        String motivo,
        Map<String, CantidadSolicitada> cantidades
    ) {

        StringBuilder contenido = new StringBuilder();

        contenido.append(pedidoId)
            .append(":")
            .append(motivo.length())
            .append(":")
            .append(motivo);

        cantidades.forEach((codigo, cantidad) -> {

            contenido.append(":")
                .append(codigo.length())
                .append(":")
                .append(codigo)
                .append(":")
                .append(cantidad.cantidad())
                .append(":")
                .append(cantidad.reponerStock());

        });

        return sha256(contenido.toString());
    }

    // HASH SHA-256

    private String sha256(String contenido) {

        try {

            byte[] hash = MessageDigest
                .getInstance("SHA-256")
                .digest(
                    contenido.getBytes(
                        StandardCharsets.UTF_8
                    )
                );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException error) {

            throw new IllegalStateException(
                "SHA-256 no disponible",
                error
            );
        }
    }

    // VALIDAR IDENTIFICADOR

    private Long extraerId(
        String valor,
        String prefijo
    ) {

        if (
            valor == null ||
            !valor.matches(prefijo + "[1-9][0-9]*")
        ) {

            throw solicitudInvalida(
                "Identificador invalido"
            );
        }

        try {

            return Long.parseLong(
                valor.substring(prefijo.length())
            );

        } catch (NumberFormatException error) {

            throw solicitudInvalida(
                "Identificador fuera de rango"
            );
        }
    }

    private String normalizar(String codigo) {

        return codigo.trim()
            .toUpperCase(Locale.ROOT);
    }

    private ResponseStatusException conflicto(
        String mensaje
    ) {

        return new ResponseStatusException(
            HttpStatus.CONFLICT,
            mensaje
        );
    }

    private ResponseStatusException solicitudInvalida(
        String mensaje
    ) {

        return new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            mensaje
        );
    }
}
