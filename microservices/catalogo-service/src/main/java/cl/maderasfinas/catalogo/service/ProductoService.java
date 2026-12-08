package cl.maderasfinas.catalogo.service;

import cl.maderasfinas.catalogo.dto.ProductoRequest;
import cl.maderasfinas.catalogo.model.Categoria;
import cl.maderasfinas.catalogo.model.Producto;
import cl.maderasfinas.catalogo.repository.CategoriaRepository;
import cl.maderasfinas.catalogo.repository.ProductoRepository;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductoService {

    private final ProductoRepository productos;
    private final CategoriaRepository categorias;

    public ProductoService(
        ProductoRepository productos,
        CategoriaRepository categorias
    ) {
        this.productos = productos;
        this.categorias = categorias;
    }

    @Transactional(readOnly = true)
    public List<Producto> all() {
        return productos.findAll()
            .stream()
            .sorted((a, b) ->
                a.getNombre().compareToIgnoreCase(b.getNombre())
            )
            .toList();
    }

    @Transactional(readOnly = true)
    public List<Producto> ofertas() {
        return productos.findAll()
            .stream()
            .filter(producto -> producto.getStock() > 0)
            .filter(producto -> producto.getPrecioAnterior() != null)
            .filter(producto ->
                producto.getPrecioAnterior().compareTo(producto.getPrecio()) > 0
            )
            .sorted((a, b) ->
                a.getNombre().compareToIgnoreCase(b.getNombre())
            )
            .toList();
    }

    @Transactional(readOnly = true)
    public Producto byCode(String codigo) {
        return productos.findByCodigoIgnoreCase(limpiar(codigo))
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Producto no encontrado"
            ));
    }

    @Transactional
    public Producto create(ProductoRequest request) {
        String codigo = limpiar(request.codigo());
        validarPrecioAnterior(request.precioAnterior(), request.precio());

        if (productos.findByCodigoIgnoreCase(codigo).isPresent()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El código de producto ya existe"
            );
        }

        Categoria categoria = buscarCategoria(request.categoria());
        Producto producto = new Producto(
            codigo,
            limpiar(request.nombre()),
            categoria,
            limpiar(request.material()),
            request.tiempo(),
            request.precio(),
            request.stock(),
            request.stockCritico(),
            limpiar(request.imagen()),
            request.precioAnterior()
        );

        try {
            return productos.saveAndFlush(producto);
        } catch (DataIntegrityViolationException error) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No fue posible registrar el producto"
            );
        }
    }

    @Transactional
    public Producto update(String codigo, ProductoRequest request) {
        Producto existente = byCode(codigo);
        String codigoRequest = limpiar(request.codigo());
        validarPrecioAnterior(request.precioAnterior(), request.precio());

        if (!existente.getCodigo().equalsIgnoreCase(codigoRequest)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No se permite modificar el código del producto"
            );
        }

        Categoria categoria = buscarCategoria(request.categoria());

        Producto cambios = new Producto(
            existente.getCodigo(),
            limpiar(request.nombre()),
            categoria,
            limpiar(request.material()),
            request.tiempo(),
            request.precio(),
            request.stock(),
            request.stockCritico(),
            limpiar(request.imagen()),
            request.precioAnterior()
        );

        existente.actualizar(cambios, categoria);

        try {
            return productos.saveAndFlush(existente);
        } catch (DataIntegrityViolationException error) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No fue posible actualizar el producto"
            );
        }
    }

    @Transactional
    public void delete(String codigo) {
        Producto producto = byCode(codigo);

        try {
            productos.delete(producto);
            productos.flush();
        } catch (DataIntegrityViolationException error) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se puede eliminar el producto asociado a otros registros"
            );
        }
    }

    @Transactional
    public void actualizarStockInterno(String codigo, int stock) {
        if (stock < 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El stock no puede ser negativo"
            );
        }
        Producto producto = byCode(codigo);
        producto.actualizarStock(stock);
        productos.saveAndFlush(producto);
    }

    private Categoria buscarCategoria(String nombre) {
        return categorias.findByNombreIgnoreCase(limpiar(nombre))
            .filter(Categoria::isActiva)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La categoría no existe o está inactiva"
            ));
    }

    private void validarPrecioAnterior(
        java.math.BigDecimal precioAnterior,
        java.math.BigDecimal precioActual
    ) {
        if (
            precioAnterior != null
                && precioAnterior.compareTo(precioActual) <= 0
        ) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El precio anterior debe ser mayor que el precio actual"
            );
        }
    }

    private String limpiar(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
