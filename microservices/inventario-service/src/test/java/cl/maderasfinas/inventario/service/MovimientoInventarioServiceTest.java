package cl.maderasfinas.inventario.service;

import cl.maderasfinas.inventario.dto.MovimientoRequest;
import cl.maderasfinas.inventario.model.Inventario;
import cl.maderasfinas.inventario.model.MovimientoInventario;
import cl.maderasfinas.inventario.model.TipoMovimiento;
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
class MovimientoInventarioServiceTest {

    @Mock
    private InventarioRepository inventarios;

    @Mock
    private MovimientoInventarioRepository movimientos;

    @InjectMocks
    private MovimientoInventarioService movimientoService;

    @Test
    void createEntradaAumentaStock() {
        Inventario inventario = new Inventario("PR001", 10, 3);

        when(inventarios.buscarParaActualizar("PR001"))
            .thenReturn(Optional.of(inventario));
        when(inventarios.saveAndFlush(any(Inventario.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        when(movimientos.saveAndFlush(any(MovimientoInventario.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        MovimientoInventario resultado = movimientoService.create(
            new MovimientoRequest(
                "PR001",
                TipoMovimiento.ENTRADA,
                5,
                "Reposición"
            )
        );

        assertEquals(15, resultado.getStockPosterior());
        assertEquals(15, inventario.getStockActual());
    }

    @Test
    void createSalidaDescuentaStock() {
        Inventario inventario = new Inventario("PR001", 10, 3);

        when(inventarios.buscarParaActualizar("PR001"))
            .thenReturn(Optional.of(inventario));
        when(inventarios.saveAndFlush(any(Inventario.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        when(movimientos.saveAndFlush(any(MovimientoInventario.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        MovimientoInventario resultado = movimientoService.create(
            new MovimientoRequest(
                "PR001",
                TipoMovimiento.SALIDA,
                4,
                "Merma"
            )
        );

        assertEquals(6, resultado.getStockPosterior());
        assertEquals(6, inventario.getStockActual());
    }

    @Test
    void createSalidaRechazaStockInsuficiente() {
        Inventario inventario = new Inventario("PR001", 2, 1);

        when(inventarios.buscarParaActualizar("PR001"))
            .thenReturn(Optional.of(inventario));

        ResponseStatusException error = assertThrows(
            ResponseStatusException.class,
            () -> movimientoService.create(
                new MovimientoRequest(
                    "PR001",
                    TipoMovimiento.SALIDA,
                    4,
                    "Venta"
                )
            )
        );

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(movimientos, never()).saveAndFlush(any());
    }

    @Test
    void createAjusteEstableceElStockIndicado() {
        Inventario inventario = new Inventario("PR001", 10, 3);

        when(inventarios.buscarParaActualizar("PR001"))
            .thenReturn(Optional.of(inventario));
        when(inventarios.saveAndFlush(any(Inventario.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        when(movimientos.saveAndFlush(any(MovimientoInventario.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        MovimientoInventario resultado = movimientoService.create(
            new MovimientoRequest(
                "PR001",
                TipoMovimiento.AJUSTE,
                7,
                "Conteo físico"
            )
        );

        assertEquals(7, resultado.getStockPosterior());
        assertEquals(7, inventario.getStockActual());
    }
}