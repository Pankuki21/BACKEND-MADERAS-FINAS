package cl.maderasfinas.catalogo;

import cl.maderasfinas.catalogo.dto.ProductoRequest;
import cl.maderasfinas.catalogo.model.Categoria;
import cl.maderasfinas.catalogo.model.Producto;
import cl.maderasfinas.catalogo.repository.CategoriaRepository;
import cl.maderasfinas.catalogo.repository.ProductoRepository;
import cl.maderasfinas.catalogo.service.ProductoService;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productos;

    @Mock
    private CategoriaRepository categorias;

    @InjectMocks
    private ProductoService productoService;

    @Test
    void createGuardaProductoConCategoria() {
        Categoria categoria = categoriaMuebles();

        when(productos.findByCodigoIgnoreCase("PR001"))
            .thenReturn(Optional.empty());
        when(categorias.findByNombreIgnoreCase("Muebles"))
            .thenReturn(Optional.of(categoria));
        when(productos.saveAndFlush(any(Producto.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Producto resultado = productoService.create(solicitudValida());

        assertEquals("PR001", resultado.getCodigo());
        assertEquals("Mesa de comedor", resultado.getNombre());
        assertEquals("Muebles", resultado.getCategoria().getNombre());
    }

    @Test
    void createRechazaCodigoDuplicado() {
        when(productos.findByCodigoIgnoreCase("PR001"))
            .thenReturn(Optional.of(productoMuebles()));

        ResponseStatusException error = assertThrows(
            ResponseStatusException.class,
            () -> productoService.create(solicitudValida())
        );

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(productos, never()).saveAndFlush(any());
    }

    @Test
    void byCodeRechazaProductoInexistente() {
        when(productos.findByCodigoIgnoreCase("PR999"))
            .thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(
            ResponseStatusException.class,
            () -> productoService.byCode("PR999")
        );

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void deleteEliminaProductoExistente() {
        Producto producto = productoMuebles();

        when(productos.findByCodigoIgnoreCase("PR001"))
            .thenReturn(Optional.of(producto));

        productoService.delete("PR001");

        verify(productos).delete(producto);
        verify(productos).flush();
    }

    private ProductoRequest solicitudValida() {
        return new ProductoRequest(
            "PR001",
            "Mesa de comedor",
            "Muebles",
            "Madera de roble",
            8,
            new BigDecimal("250000"),
            25,
            5,
            "mesa-comedor.jpg"
        );
    }

    private Categoria categoriaMuebles() {
        return new Categoria(
            "Muebles",
            "Muebles para el hogar",
            true
        );
    }

    private Producto productoMuebles() {
        return new Producto(
            "PR001",
            "Mesa de comedor",
            categoriaMuebles(),
            "Madera de roble",
            8,
            new BigDecimal("250000"),
            25,
            5,
            "mesa-comedor.jpg"
        );
    }
}