package cl.maderasfinas.catalogo.dto;

import cl.maderasfinas.catalogo.model.Categoria;

public record CategoriaResponse(
    Long id,
    String nombre,
    String descripcion,
    boolean activa
) {
    public static CategoriaResponse desde(Categoria categoria) {
        return new CategoriaResponse(
            categoria.getId(),
            categoria.getNombre(),
            categoria.getDescripcion(),
            categoria.isActiva()
        );
    }
}