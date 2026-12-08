package cl.maderasfinas.returns.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.maderasfinas.returns.client.BackendClient;
import cl.maderasfinas.returns.client.BackendClient.VentaExterna;
import cl.maderasfinas.returns.dto.DespachoDto;
import cl.maderasfinas.returns.repository.DespachoRepository;
import cl.maderasfinas.returns.repository.DevolucionRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class ReturnsServiceOwnershipTest {

    @Test
    void clienteNoPuedeCrearDespachoDeVentaAjena() {
        BackendClient clientes = mock(BackendClient.class);
        DevolucionRepository devoluciones = mock(DevolucionRepository.class);
        DespachoRepository despachos = mock(DespachoRepository.class);
        ReturnsService service = new ReturnsService(
            clientes,
            devoluciones,
            despachos
        );

        when(clientes.obtenerVenta("PED-15", "token-cliente"))
            .thenReturn(new VentaExterna(
                "PED-15",
                "Otra persona",
                "otra.persona@example.com",
                "",
                List.of(),
                BigDecimal.ZERO,
                "Pendiente"
            ));

        DespachoDto.Solicitud solicitud = new DespachoDto.Solicitud(
            "PED-15",
            "Calle Ejemplo 123",
            null,
            "Región Metropolitana de Santiago",
            "Santiago",
            null,
            null,
            null
        );

        ResponseStatusException error = assertThrows(
            ResponseStatusException.class,
            () -> service.crearDespacho(
                solicitud,
                "token-cliente",
                "cliente@example.com",
                true
            )
        );

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        verify(clientes, never()).actualizarEstadoVenta(
            "PED-15",
            "En preparación",
            "token-cliente"
        );
    }
}
