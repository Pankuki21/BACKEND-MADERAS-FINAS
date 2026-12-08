package cl.maderasfinas.inventario.service;

import cl.maderasfinas.inventario.dto.InventarioRequest;
import cl.maderasfinas.inventario.model.Inventario;
import cl.maderasfinas.inventario.repository.InventarioRepository;
import cl.maderasfinas.inventario.repository.MovimientoInventarioRepository;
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
class InventarioServiceTest {

    @Mock
    private InventarioRepository inventarios;

    @Mock
    private MovimientoInventarioRepository movimientos;

    @InjectMocks
    private InventarioService inventarioService;

    @Test
    void createCreaInventario() {
        when(inventarios.existsByCodigoProductoIgnoreCase("PR001"))
            .thenReturn(false);
        when(inventarios.saveAndFlush(any(Inventario.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Inventario resultado = inventarioService.create(
            new InventarioRequest("PR001", 20, 5)
        );

        assertEquals("PR001", resultado.getCodigoProducto());
        assertEquals(20, resultado.getStockActual());
        assertEquals(5, resultado.getStockCritico());
    }

    @Test
    void updateRegistraAjusteCuandoCambiaStock() {
        Inventario inventario = new Inventario("PR001", 10, 3);

        when(inventarios.buscarParaActualizar("PR001"))
            .thenReturn(Optional.of(inventario));
        when(inventarios.saveAndFlush(any(Inventario.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Inventario resultado = inventarioService.update(
            "PR001",
            new InventarioRequest("PR001", 15, 4)
        );

        assertEquals(15, resultado.getStockActual());
        assertEquals(4, resultado.getStockCritico());
        verify(movimientos).save(any());
    }

    @Test
    void deleteRechazaInventarioConMovimientos() {
        Inventario inventario = new Inventario("PR001", 10, 3);

        when(inventarios.buscarParaActualizar("PR001"))
            .thenReturn(Optional.of(inventario));
        when(movimientos.existsByCodigoProductoIgnoreCase("PR001"))
            .thenReturn(true);

        ResponseStatusException error = assertThrows(
            ResponseStatusException.class,
            () -> inventarioService.delete("PR001")
        );

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(inventarios, never()).delete(any(Inventario.class));
    }
}