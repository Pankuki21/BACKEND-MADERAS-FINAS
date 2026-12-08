package cl.maderasfinas.compras.dto;

import cl.maderasfinas.compras.model.DetalleCompra;
import java.math.BigDecimal;

public record DetalleCompraResponse(
    Long id,
    String codigoProducto,
    String descripcion,
    int cantidad,
    BigDecimal costoUnitario,
    BigDecimal subtotal
) {
    public static DetalleCompraResponse desde(DetalleCompra detalle) {
        return new DetalleCompraResponse(
            detalle.getId(),
            detalle.getCodigoProducto(),
            detalle.getDescripcion(),
            detalle.getCantidad(),
            detalle.getCostoUnitario(),
            detalle.getSubtotal()
        );
    }
}