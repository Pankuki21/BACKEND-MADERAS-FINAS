package cl.maderasfinas.ventas.service;

import cl.maderasfinas.ventas.dto.VentasDtos.ArticuloRequest;
import cl.maderasfinas.ventas.dto.VentasDtos.CarritoArticuloRequest;
import cl.maderasfinas.ventas.dto.VentasDtos.CarritoRequest;
import cl.maderasfinas.ventas.dto.VentasDtos.PagoRequest;
import cl.maderasfinas.ventas.dto.VentasDtos.VentaRequest;
import cl.maderasfinas.ventas.model.Carrito;
import cl.maderasfinas.ventas.model.DetalleVenta;
import cl.maderasfinas.ventas.model.Pago;
import cl.maderasfinas.ventas.model.Venta;
import cl.maderasfinas.ventas.repository.CarritoRepository;
import cl.maderasfinas.ventas.repository.PagoRepository;
import cl.maderasfinas.ventas.repository.VentaRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class VentasService {

    private final CarritoRepository carritos;
    private final VentaRepository ventas;
    private final PagoRepository pagos;
    private final RestClient catalogoClient;
    private final RestClient inventarioClient;
    private final String claveServicios;

    public VentasService(
        CarritoRepository carritos,
        VentaRepository ventas,
        PagoRepository pagos,
        @Value("${app.catalogo.base-url}") String catalogoBaseUrl,
        @Value("${app.inventario.base-url}") String inventarioBaseUrl,
        @Value("${app.servicios.clave}") String claveServicios
    ) {
        this.carritos = carritos;
        this.ventas = ventas;
        this.pagos = pagos;
        this.catalogoClient = RestClient.builder()
            .baseUrl(catalogoBaseUrl)
            .build();
        this.inventarioClient = RestClient.builder()
            .baseUrl(inventarioBaseUrl)
            .build();
        this.claveServicios = claveServicios;
    }

    @Transactional(readOnly = true)
    public List<Venta> listarVentas() {
        return ventas.findAllByOrderByCreadoEnDesc();
    }

    @Transactional(readOnly = true)
    public Venta buscarVenta(Long id) {
        return ventas.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Venta no encontrada"
            ));
    }

    @Transactional
    public Venta crearVenta(VentaRequest request) {
        if (request == null || request.articulos() == null
            || request.articulos().isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "La venta debe incluir artículos"
            );
        }

        Venta venta = new Venta(
            request.cliente().trim(),
            request.email().trim().toLowerCase(Locale.ROOT),
            request.telefono() == null ? "" : request.telefono().trim(),
            limpiar(request.direccion()),
            limpiar(request.piso()),
            limpiar(request.region()),
            limpiar(request.comuna()),
            limpiar(request.indicaciones())
        );

        Map<String, Integer> cantidades = new LinkedHashMap<>();
        for (ArticuloRequest articulo : request.articulos()) {
            String codigo = articulo.codigo().trim().toUpperCase(Locale.ROOT);
            ProductoCatalogo producto = buscarProductoEnCatalogo(codigo);
            int totalCodigo = cantidades.getOrDefault(codigo, 0) + articulo.cantidad();
            cantidades.put(codigo, totalCodigo);

            if (totalCodigo > producto.stock()) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Stock insuficiente para el producto " + codigo
                );
            }

            venta.agregarArticulo(new DetalleVenta(
                producto.codigo(),
                producto.nombre(),
                producto.precio(),
                articulo.cantidad()
            ));
        }

        PagoRequest resultadoPago = request.pago();
        String estadoPago = resultadoPago == null
            ? "APROBADO"
            : resultadoPago.estado().trim().toUpperCase(Locale.ROOT);
        String metodoPago = resultadoPago == null
            ? "SIMULADO"
            : resultadoPago.metodo().trim().toUpperCase(Locale.ROOT);

        if (!List.of("APROBADO", "RECHAZADO").contains(estadoPago)
            || !"SIMULADO".equals(metodoPago)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El resultado o método de pago no es válido"
            );
        }

        if ("RECHAZADO".equals(estadoPago)) {
            venta.setEstado("Anulado");
            venta.asignarPago(new Pago(
                estadoPago,
                metodoPago,
                venta.getTotal(),
                resultadoPago == null ? null : limpiar(resultadoPago.referencia())
            ));
            return ventas.saveAndFlush(venta);
        }

        venta.asignarPago(new Pago(
            estadoPago,
            metodoPago,
            venta.getTotal(),
            resultadoPago == null ? null : limpiar(resultadoPago.referencia())
        ));
        Venta guardada = ventas.saveAndFlush(venta);
        Map<String, Integer> descontadas = new LinkedHashMap<>();
        try {
            for (Map.Entry<String, Integer> articulo : cantidades.entrySet()) {
                registrarMovimiento(
                    articulo.getKey(),
                    "SALIDA",
                    articulo.getValue(),
                    "Venta PED-" + guardada.getId(),
                    "VENTA-PED-" + guardada.getId() + "-" + articulo.getKey()
                );
                descontadas.put(articulo.getKey(), articulo.getValue());
            }
        } catch (RuntimeException error) {
            descontadas.forEach((codigo, cantidad) -> {
                try {
                    registrarMovimiento(
                        codigo,
                        "ENTRADA",
                        cantidad,
                        "Reversión de venta PED-" + guardada.getId(),
                        "REV-VENTA-PED-" + guardada.getId() + "-" + codigo
                    );
                } catch (RuntimeException errorReversion) {
                    error.addSuppressed(errorReversion);
                }
            });
            throw error;
        }
        return guardada;
    }

    private void registrarMovimiento(
        String codigo,
        String tipo,
        int cantidad,
        String motivo,
        String referencia
    ) {
        try {
            inventarioClient.post()
                .uri("/api/v1/inventory/movements")
                .header("X-Internal-Key", claveServicios)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                    "codigoProducto", codigo,
                    "tipo", tipo,
                    "cantidad", cantidad,
                    "motivo", motivo,
                    "referencia", referencia
                ))
                .retrieve()
                .toBodilessEntity();
        } catch (Exception error) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "No fue posible actualizar el inventario para " + codigo,
                error
            );
        }
    }

    @Transactional
    public Venta actualizarEstado(Long id, String estado) {
        List<String> estados = List.of(
            "Pendiente",
            "En preparación",
            "Despachado",
            "Entregado",
            "Anulado"
        );

        if (!estados.contains(estado)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Estado de venta inválido"
            );
        }

        Venta venta = buscarVenta(id);
        venta.setEstado(estado);
        return ventas.saveAndFlush(venta);
    }

    @Transactional
    public void eliminarVenta(Long id) {
        Venta venta = buscarVenta(id);
        if (!"Anulado".equals(venta.getEstado())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Solo se puede eliminar una venta anulada"
            );
        }
        ventas.delete(venta);
    }

    @Transactional(readOnly = true)
    public Pago buscarPagoDeVenta(Long ventaId) {
        return pagos.findByVenta_Id(ventaId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Pago no encontrado para la venta"
            ));
    }

    @Transactional(readOnly = true)
    public Carrito obtenerCarrito(String email) {
        return carritos.findByEmailIgnoreCase(email)
            .orElseGet(() -> new Carrito(email.toLowerCase(Locale.ROOT)));
    }

    @Transactional
    public Carrito reemplazarCarrito(String email, CarritoRequest request) {
        Carrito carrito = carritos.findByEmailIgnoreCase(email)
            .orElseGet(() -> new Carrito(email.toLowerCase(Locale.ROOT)));

        List<Carrito.Linea> lineas = request.articulos().stream()
            .map(articulo -> crearLineaCarrito(articulo))
            .toList();

        carrito.reemplazarArticulos(lineas);
        return carritos.saveAndFlush(carrito);
    }

    @Transactional
    public Carrito agregarAlCarrito(
        String email,
        CarritoArticuloRequest request
    ) {
        Carrito carrito = carritos.findByEmailIgnoreCase(email)
            .orElseGet(() -> new Carrito(email.toLowerCase(Locale.ROOT)));

        carrito.agregarOActualizar(crearLineaCarrito(request));
        return carritos.saveAndFlush(carrito);
    }

    @Transactional
    public Carrito actualizarCantidad(
        String email,
        String codigo,
        CarritoArticuloRequest request
    ) {
        if (!codigo.equalsIgnoreCase(request.codigo())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El código de la ruta debe coincidir con el del artículo"
            );
        }
        return agregarAlCarrito(email, request);
    }

    @Transactional
    public Carrito quitarDelCarrito(String email, String codigo) {
        Carrito carrito = carritos.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Carrito no encontrado"
            ));

        carrito.quitar(codigo);
        return carritos.saveAndFlush(carrito);
    }

    @Transactional
    public void vaciarCarrito(String email) {
        carritos.findByEmailIgnoreCase(email).ifPresent(carritos::delete);
    }

    private Carrito.Linea crearLineaCarrito(
        CarritoArticuloRequest request
    ) {
        String codigo = request.codigo().trim().toUpperCase(Locale.ROOT);
        ProductoCatalogo producto = buscarProductoEnCatalogo(codigo);

        if (request.cantidad() > producto.stock()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Stock insuficiente para el producto " + codigo
            );
        }

        return new Carrito.Linea(
            producto.codigo(),
            producto.nombre(),
            producto.precio(),
            producto.imagen(),
            request.cantidad()
        );
    }

    private ProductoCatalogo buscarProductoEnCatalogo(String codigo) {
        try {
            ProductoCatalogo producto = catalogoClient.get()
                .uri("/api/v1/products/{codigo}", codigo)
                .retrieve()
                .body(ProductoCatalogo.class);

            if (producto == null || producto.precio() == null
                || producto.stock() < 0) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "El catálogo entregó datos inválidos"
                );
            }
            return producto;
        } catch (ResponseStatusException error) {
            throw error;
        } catch (Exception error) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "No fue posible consultar catalogo-service"
            );
        }
    }

    private static String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private record ProductoCatalogo(
        Long id,
        String codigo,
        String nombre,
        String categoria,
        String material,
        int tiempo,
        BigDecimal precio,
        int stock,
        int stockCritico,
        String imagen
    ) {
    }
}
