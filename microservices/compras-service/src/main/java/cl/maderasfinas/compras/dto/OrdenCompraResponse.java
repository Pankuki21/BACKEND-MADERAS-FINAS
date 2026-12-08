package cl.maderasfinas.compras.dto;

import cl.maderasfinas.compras.model.OrdenCompra;
import cl.maderasfinas.compras.model.EstadoCompra;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrdenCompraResponse(
    Long id,
    String numero,
    Long proveedorId,
    String proveedor,
    EstadoCompra estado,
    Instant fechaCreacion,
    BigDecimal total,
    List<DetalleCompraResponse> detalles
) {
    public static OrdenCompraResponse desde(OrdenCompra orden) {
        return new OrdenCompraResponse(
            orden.getId(),
            orden.getNumero(),
            orden.getProveedor().getId(),
            orden.getProveedor().getRazonSocial(),
            orden.getEstado(),
            orden.getFechaCreacion(),
            orden.getTotal(),
            orden.getDetalles()
                .stream()
                .map(DetalleCompraResponse::desde)
                .toList()
        );
    }
}