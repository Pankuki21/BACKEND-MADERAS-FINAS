package cl.maderasfinas.compras.service;

import cl.maderasfinas.compras.dto.DetalleCompraRequest;
import cl.maderasfinas.compras.dto.OrdenCompraRequest;
import cl.maderasfinas.compras.model.EstadoCompra;
import cl.maderasfinas.compras.model.OrdenCompra;
import cl.maderasfinas.compras.model.Proveedor;
import cl.maderasfinas.compras.repository.OrdenCompraRepository;
import cl.maderasfinas.compras.repository.ProveedorRepository;
import java.math.BigDecimal;
import java.util.List;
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
class OrdenCompraServiceTest {

    @Mock
    private OrdenCompraRepository ordenes;

    @Mock
    private ProveedorRepository proveedores;

    @InjectMocks
    private OrdenCompraService ordenCompraService;

    @Test
    void createCalculaTotalYEstadoPendiente() {
        Proveedor proveedor = proveedorActivo();

        when(ordenes.findByNumeroIgnoreCase("OC-001"))
            .thenReturn(Optional.empty());
        when(proveedores.findById(1L))
            .thenReturn(Optional.of(proveedor));
        when(ordenes.saveAndFlush(any(OrdenCompra.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        OrdenCompra resultado = ordenCompraService.create(
            solicitudValida()
        );

        assertEquals(EstadoCompra.PENDIENTE, resultado.getEstado());
        assertEquals(new BigDecimal("50000.00"), resultado.getTotal());
        assertEquals(1, resultado.getDetalles().size());
    }

    @Test
    void createRechazaNumeroDuplicado() {
        when(ordenes.findByNumeroIgnoreCase("OC-001"))
            .thenReturn(Optional.of(new OrdenCompra(
                "OC-001",
                proveedorActivo(),
                EstadoCompra.PENDIENTE
            )));

        ResponseStatusException error = assertThrows(
            ResponseStatusException.class,
            () -> ordenCompraService.create(solicitudValida())
        );

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(ordenes, never()).saveAndFlush(any());
    }

    @Test
    void createRechazaProveedorInexistente() {
        when(ordenes.findByNumeroIgnoreCase("OC-001"))
            .thenReturn(Optional.empty());
        when(proveedores.findById(1L))
            .thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(
            ResponseStatusException.class,
            () -> ordenCompraService.create(solicitudValida())
        );

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    private OrdenCompraRequest solicitudValida() {
        return new OrdenCompraRequest(
            "OC-001",
            1L,
            null,
            List.of(new DetalleCompraRequest(
                "PR001",
                "Mesa de comedor",
                2,
                new BigDecimal("25000.00")
            ))
        );
    }

    private Proveedor proveedorActivo() {
        return new Proveedor(
            "761234567",
            "Maderas del Sur",
            "Ana Pérez",
            "contacto@maderas.cl",
            "+56912345678",
            "Calle 123",
            true
        );
    }
}