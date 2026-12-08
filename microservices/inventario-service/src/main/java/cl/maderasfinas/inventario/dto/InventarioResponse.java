package cl.maderasfinas.inventario.dto;

import cl.maderasfinas.inventario.model.Inventario;
import java.time.Instant;

public record InventarioResponse(
    Long id,
    String codigoProducto,
    int stockActual,
    int stockCritico,
    boolean stockBajo,
    Instant actualizadoEn
) {
    public static InventarioResponse desde(Inventario inventario) {
        return new InventarioResponse(
            inventario.getId(),
            inventario.getCodigoProducto(),
            inventario.getStockActual(),
            inventario.getStockCritico(),
            inventario.getStockActual() <= inventario.getStockCritico(),
            inventario.getActualizadoEn()
        );
    }
}