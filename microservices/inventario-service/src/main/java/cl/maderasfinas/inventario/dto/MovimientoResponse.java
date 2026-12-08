package cl.maderasfinas.inventario.dto;

import cl.maderasfinas.inventario.model.MovimientoInventario;
import cl.maderasfinas.inventario.model.TipoMovimiento;
import java.time.Instant;

public record MovimientoResponse(
    Long id,
    String codigoProducto,
    TipoMovimiento tipo,
    int cantidad,
    int stockAnterior,
    int stockPosterior,
    String motivo,
    Instant fechaMovimiento
) {
    public static MovimientoResponse desde(
        MovimientoInventario movimiento
    ) {
        return new MovimientoResponse(
            movimiento.getId(),
            movimiento.getCodigoProducto(),
            movimiento.getTipo(),
            movimiento.getCantidad(),
            movimiento.getStockAnterior(),
            movimiento.getStockPosterior(),
            movimiento.getMotivo(),
            movimiento.getFechaMovimiento()
        );
    }
}