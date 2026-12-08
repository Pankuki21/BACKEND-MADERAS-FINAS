package cl.maderasfinas.catalogo;

import cl.maderasfinas.catalogo.dto.CategoriaRequest;
import cl.maderasfinas.catalogo.model.Categoria;
import cl.maderasfinas.catalogo.repository.CategoriaRepository;
import cl.maderasfinas.catalogo.repository.ProductoRepository;
import cl.maderasfinas.catalogo.service.CategoriaService;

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
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categorias;

    @Mock
    private ProductoRepository productos;

    @InjectMocks
    private CategoriaService categoriaService;

    @Test
    void createGuardaCategoriaActivaPorDefecto() {
        CategoriaRequest request = new CategoriaRequest(
            "Muebles",
            "Muebles para el hogar",
            null
        );

        when(categorias.existsByNombreIgnoreCase("Muebles"))
            .thenReturn(false);
        when(categorias.saveAndFlush(any(Categoria.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Categoria resultado = categoriaService.create(request);

        assertEquals("Muebles", resultado.getNombre());
        assertTrue(resultado.isActiva());
    }

    @Test
    void createRechazaNombreDuplicado() {
        when(categorias.existsByNombreIgnoreCase("Muebles"))
            .thenReturn(true);

        ResponseStatusException error = assertThrows(
            ResponseStatusException.class,
            () -> categoriaService.create(
                new CategoriaRequest("Muebles", null, true)
            )
        );

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }

    @Test
    void deleteRechazaCategoriaConProductos() {
        Categoria categoria = new Categoria(
            "Muebles",
            "Muebles para el hogar",
            true
        );

        when(categorias.findById(1L))
            .thenReturn(Optional.of(categoria));
        when(productos.existsByCategoria_Id(1L))
            .thenReturn(true);

        ResponseStatusException error = assertThrows(
            ResponseStatusException.class,
            () -> categoriaService.delete(1L)
        );

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(categorias, never()).delete(any(Categoria.class));
    }
}