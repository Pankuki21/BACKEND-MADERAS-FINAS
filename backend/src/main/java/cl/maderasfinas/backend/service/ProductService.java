package cl.maderasfinas.backend.service;

import cl.maderasfinas.backend.model.Product;
import cl.maderasfinas.backend.repository.ProductRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository repo;

    public ProductService(ProductRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<Product> all() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public Product byCode(String codigo) {

        return repo.findByCodigoIgnoreCase(codigo)

            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Producto no encontrado"
                )
            );
    }

    @Transactional
    public Product create(Product producto) {

        if (repo.findByCodigoIgnoreCase(
            producto.getCodigo()
        ).isPresent()) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El codigo de producto ya existe"
            );
        }

        try {

            return repo.saveAndFlush(producto);

        } catch (DataIntegrityViolationException error) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No fue posible registrar el producto"
            );
        }
    }

    @Transactional
    public Product update(
        String codigo,
        Product producto
    ) {

        Product existente =
            buscarParaActualizar(codigo);

        if (!existente.getCodigo()
            .equals(producto.getCodigo())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No se permite modificar el codigo del producto"
            );
        }

        existente.updateFrom(producto);

        try {

            return repo.saveAndFlush(existente);

        } catch (DataIntegrityViolationException error) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No fue posible actualizar el producto"
            );
        }
    }

    @Transactional
    public void delete(String codigo) {

        Product producto =
            buscarParaActualizar(codigo);

        try {

            repo.delete(producto);

            repo.flush();

        } catch (DataIntegrityViolationException error) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se puede eliminar un producto asociado a otros registros"
            );
        }
    }

    private Product buscarParaActualizar(
        String codigo
    ) {

        return repo.findByCodigoForUpdate(codigo)

            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Producto no encontrado"
                )
            );
    }
}
