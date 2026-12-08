package cl.maderasfinas.compras.service;

import cl.maderasfinas.compras.dto.ProveedorRequest;
import cl.maderasfinas.compras.model.Proveedor;
import cl.maderasfinas.compras.repository.OrdenCompraRepository;
import cl.maderasfinas.compras.repository.ProveedorRepository;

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
class ProveedorServiceTest {

    @Mock
    private ProveedorRepository proveedores;

    @Mock
    private OrdenCompraRepository ordenes;

    @InjectMocks
    private ProveedorService proveedorService;

    @Test
    void createGuardaProveedorActivoPorDefecto() {
        when(proveedores.existsByRutIgnoreCase("761234567"))
            .thenReturn(false);
        when(proveedores.saveAndFlush(any(Proveedor.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Proveedor resultado = proveedorService.create(
            new ProveedorRequest(
                "76.123.456-7",
                "Maderas del Sur",
                "Ana Pérez",
                "contacto@maderas.cl",
                "+56912345678",
                "Calle 123",
                null
            )
        );

        assertEquals("761234567", resultado.getRut());
        assertEquals("Maderas del Sur", resultado.getRazonSocial());
        assertTrue(resultado.isActivo());
    }

    @Test
    void createRechazaRutDuplicado() {
        when(proveedores.existsByRutIgnoreCase("761234567"))
            .thenReturn(true);

        ResponseStatusException error = assertThrows(
            ResponseStatusException.class,
            () -> proveedorService.create(
                new ProveedorRequest(
                    "76.123.456-7",
                    "Maderas del Sur",
                    null,
                    null,
                    null,
                    null,
                    true
                )
            )
        );

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(proveedores, never()).saveAndFlush(any());
    }
}