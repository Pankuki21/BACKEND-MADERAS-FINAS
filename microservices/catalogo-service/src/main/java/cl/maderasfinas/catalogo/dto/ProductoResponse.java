package cl.maderasfinas.catalogo.dto;

import cl.maderasfinas.catalogo.model.Producto;
import java.math.BigDecimal;

public record ProductoResponse(
    Long id,
    String codigo,
    String nombre,
    String categoria,
    String material,
    int tiempo,
    BigDecimal precio,
    int stock,
    int stockCritico,
    String imagen,
    BigDecimal precioAnterior
) {
    public static ProductoResponse desde(Producto producto) {
        return new ProductoResponse(
            producto.getId(),
            producto.getCodigo(),
            producto.getNombre(),
            producto.getCategoria().getNombre(),
            producto.getMaterial(),
            producto.getTiempo(),
            producto.getPrecio(),
            producto.getStock(),
            producto.getStockCritico(),
            producto.getImagen(),
            producto.getPrecioAnterior()
        );
    }
}
