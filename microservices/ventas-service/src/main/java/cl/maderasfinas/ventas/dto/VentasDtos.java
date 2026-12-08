package cl.maderasfinas.ventas.dto;

import cl.maderasfinas.ventas.model.Carrito;
import cl.maderasfinas.ventas.model.DetalleVenta;
import cl.maderasfinas.ventas.model.Pago;
import cl.maderasfinas.ventas.model.Venta;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class VentasDtos {

    private VentasDtos() {
    }

    public record ArticuloRequest(
        @NotBlank @Size(max = 20) String codigo,
        @NotNull @Min(1) Integer cantidad
    ) {
    }

    public record VentaRequest(
        @NotBlank @Size(max = 100) String cliente,
        @NotBlank @Email @Size(max = 120) String email,
        @Size(max = 20) String telefono,
        @Size(max = 150) String direccion,
        @Size(max = 50) String piso,
        @Size(max = 80) String region,
        @Size(max = 80) String comuna,
        @Size(max = 300) String indicaciones,
        @NotEmpty @Size(max = 100) List<@Valid ArticuloRequest> articulos,
        @Valid PagoRequest pago
    ) {
        public VentaRequest(
            String cliente,
            String email,
            String telefono,
            String direccion,
            String piso,
            String region,
            String comuna,
            String indicaciones,
            List<ArticuloRequest> articulos
        ) {
            this(cliente, email, telefono, direccion, piso, region, comuna, indicaciones, articulos, null);
        }
    }

    public record PagoRequest(
        @NotBlank @Size(max = 30) String estado,
        @NotBlank @Size(max = 40) String metodo,
        @Size(max = 160) String referencia
    ) {
    }

    public record EstadoRequest(
        @NotBlank String estado
    ) {
    }

    public record ArticuloVentaResponse(
        String codigo,
        String nombre,
        BigDecimal precio,
        int cantidad
    ) {
        public static ArticuloVentaResponse desde(DetalleVenta detalle) {
            return new ArticuloVentaResponse(
                detalle.getCodigo(),
                detalle.getNombre(),
                detalle.getPrecioUnitario(),
                detalle.getCantidad()
            );
        }
    }

    public record VentaResponse(
        String id,
        String cliente,
        String email,
        String telefono,
        String direccion,
        String piso,
        String region,
        String comuna,
        String indicaciones,
        List<ArticuloVentaResponse> articulos,
        BigDecimal total,
        String estado,
        Instant creadoEn,
        PagoResponse pago
    ) {
        public static VentaResponse desde(Venta venta) {
            return new VentaResponse(
                "PED-" + venta.getId(),
                venta.getCliente(),
                venta.getEmail(),
                venta.getTelefono(),
                venta.getDireccion(),
                venta.getPiso(),
                venta.getRegion(),
                venta.getComuna(),
                venta.getIndicaciones(),
                venta.getArticulos().stream()
                    .map(ArticuloVentaResponse::desde)
                    .toList(),
                venta.getTotal(),
                venta.getEstado(),
                venta.getCreadoEn(),
                venta.getPago() == null
                    ? null
                    : PagoResponse.desde(venta.getPago())
            );
        }
    }

    public record PagoResponse(
        Long id,
        String estado,
        String metodo,
        String referencia,
        BigDecimal monto,
        Instant creadoEn
    ) {
        public static PagoResponse desde(Pago pago) {
            return new PagoResponse(
                pago.getId(),
                pago.getEstado(),
                pago.getMetodo(),
                pago.getReferencia(),
                pago.getMonto(),
                pago.getCreadoEn()
            );
        }
    }

    public record CarritoArticuloRequest(
        @NotBlank @Size(max = 20) String codigo,
        @NotNull @Min(1) Integer cantidad
    ) {
    }

    public record CarritoRequest(
        @NotEmpty @Size(max = 100)
        List<@Valid CarritoArticuloRequest> articulos
    ) {
    }

    public record CarritoArticuloResponse(
        String codigo,
        String nombre,
        BigDecimal precio,
        String imagen,
        int cantidad,
        BigDecimal subtotal
    ) {
        public static CarritoArticuloResponse desde(Carrito.Linea linea) {
            return new CarritoArticuloResponse(
                linea.getCodigo(),
                linea.getNombre(),
                linea.getPrecio(),
                linea.getImagen(),
                linea.getCantidad(),
                linea.getPrecio().multiply(
                    BigDecimal.valueOf(linea.getCantidad())
                )
            );
        }
    }

    public record CarritoResponse(
        String email,
        List<CarritoArticuloResponse> articulos,
        BigDecimal total,
        Instant actualizadoEn
    ) {
        public static CarritoResponse desde(Carrito carrito) {
            List<CarritoArticuloResponse> articulos =
                carrito.getArticulos().stream()
                    .map(CarritoArticuloResponse::desde)
                    .toList();

            BigDecimal total = articulos.stream()
                .map(CarritoArticuloResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            return new CarritoResponse(
                carrito.getEmail(),
                articulos,
                total,
                carrito.getActualizadoEn()
            );
        }
    }
}
