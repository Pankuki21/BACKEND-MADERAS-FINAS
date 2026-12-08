package cl.maderasfinas.catalogo.service;

import cl.maderasfinas.catalogo.dto.CategoriaRequest;
import cl.maderasfinas.catalogo.model.Categoria;
import cl.maderasfinas.catalogo.repository.CategoriaRepository;
import cl.maderasfinas.catalogo.repository.ProductoRepository;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CategoriaService {

    private final CategoriaRepository categorias;
    private final ProductoRepository productos;

    public CategoriaService(
        CategoriaRepository categorias,
        ProductoRepository productos
    ) {
        this.categorias = categorias;
        this.productos = productos;
    }

    @Transactional(readOnly = true)
    public List<Categoria> all() {
        return categorias.findAll()
            .stream()
            .sorted((a, b) ->
                a.getNombre().compareToIgnoreCase(b.getNombre())
            )
            .toList();
    }

    @Transactional(readOnly = true)
    public Categoria byId(Long id) {
        return categorias.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Categoría no encontrada"
            ));
    }

    @Transactional
    public Categoria create(CategoriaRequest request) {
        String nombre = limpiar(request.nombre());

        if (categorias.existsByNombreIgnoreCase(nombre)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe una categoría con ese nombre"
            );
        }

        boolean activa = request.activa() == null || request.activa();

        return categorias.saveAndFlush(new Categoria(
            nombre,
            limpiar(request.descripcion()),
            activa
        ));
    }

    @Transactional
    public Categoria update(Long id, CategoriaRequest request) {
        Categoria categoria = byId(id);
        String nombre = limpiar(request.nombre());

        categorias.findByNombreIgnoreCase(nombre).ifPresent(existente -> {
            if (!existente.getId().equals(id)) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una categoría con ese nombre"
                );
            }
        });

        boolean activa = request.activa() == null
            ? categoria.isActiva()
            : request.activa();

        categoria.actualizar(
            nombre,
            limpiar(request.descripcion()),
            activa
        );

        return categorias.saveAndFlush(categoria);
    }

    @Transactional
    public void delete(Long id) {
        Categoria categoria = byId(id);

        if (productos.existsByCategoria_Id(id)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se puede eliminar una categoría que tiene productos"
            );
        }

        categorias.delete(categoria);
        categorias.flush();
    }

    private String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }
}