package cl.maderasfinas.reportes.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PedidoDto(
    String id,
    String cliente,
    String email,
    String telefono,
    List<ArticuloPedidoDto> articulos,
    BigDecimal total,
    String estado,
    Instant creadoEn,
    PagoPedidoDto pago
) {
    public PedidoDto {
        articulos = articulos == null ? List.of() : List.copyOf(articulos);
        total = total == null ? BigDecimal.ZERO : total;
    }

    public boolean esAnulado() {
        return "Anulado".equalsIgnoreCase(estado);
    }

    public boolean esEntregado() {
        return "Entregado".equalsIgnoreCase(estado);
    }

    public long totalUnidades() {
        return articulos.stream()
            .mapToLong(ArticuloPedidoDto::cantidad)
            .sum();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ArticuloPedidoDto(
        String codigo,
        String nombre,
        BigDecimal precio,
        int cantidad
    ) {
        public BigDecimal subtotal() {
            return precio == null
                ? BigDecimal.ZERO
                : precio.multiply(BigDecimal.valueOf(cantidad));
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PagoPedidoDto(
        Long id,
        String estado,
        String metodo,
        BigDecimal monto,
        Instant creadoEn
    ) {
        public BigDecimal montoSeguro() {
            return monto == null ? BigDecimal.ZERO : monto;
        }

        public boolean aprobado() {
            return "APROBADO".equalsIgnoreCase(estado)
                || "APROBADO".equalsIgnoreCase(estado == null ? "" : estado.trim());
        }
    }
}