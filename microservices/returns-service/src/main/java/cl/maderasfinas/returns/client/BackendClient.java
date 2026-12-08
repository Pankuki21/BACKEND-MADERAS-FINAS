package cl.maderasfinas.returns.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class BackendClient {

    private final RestClient ventasClient;
    private final RestClient inventarioClient;

    public BackendClient(
        @Value("${app.ventas.url}") String ventasUrl,
        @Value("${app.inventario.url}") String inventarioUrl
    ) {
        ventasClient = RestClient.builder()
            .baseUrl(ventasUrl)
            .build();

        inventarioClient = RestClient.builder()
            .baseUrl(inventarioUrl)
            .build();
    }

    public VentaExterna obtenerVenta(String pedidoId, String token) {
        long id = extraerId(pedidoId, "PED-");

        try {
            VentaExterna venta = ventasClient.get()
                .uri("/api/v1/orders/{id}", id)
                .headers(headers -> headers.setBearerAuth(token))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(VentaExterna.class);

            if (venta == null) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "ventas-service entregó una respuesta vacía"
                );
            }
            return venta;
        } catch (RestClientResponseException error) {
            throw traducirError(error, "No se pudo consultar la venta");
        } catch (ResourceAccessException error) {
            throw servicioNoDisponible("ventas-service");
        } catch (RestClientException error) {
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Respuesta inválida de ventas-service"
            );
        }
    }

    public void actualizarEstadoVenta(
        String pedidoId,
        String estado,
        String token
    ) {
        long id = extraerId(pedidoId, "PED-");

        try {
            ventasClient.put()
                .uri("/api/v1/orders/{id}/status", id)
                .headers(headers -> headers.setBearerAuth(token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("estado", estado))
                .retrieve()
                .toBodilessEntity();
        } catch (RestClientResponseException error) {
            throw traducirError(error, "No se pudo actualizar la venta");
        } catch (ResourceAccessException error) {
            throw servicioNoDisponible("ventas-service");
        } catch (RestClientException error) {
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Respuesta inválida de ventas-service"
            );
        }
    }

    public void registrarEntradaInventario(
        String codigoProducto,
        int cantidad,
        String motivo,
        String token
    ) {
        Map<String, Object> movimiento = Map.of(
            "codigoProducto", codigoProducto,
            "tipo", "ENTRADA",
            "cantidad", cantidad,
            "motivo", motivo
        );

        try {
            inventarioClient.post()
                .uri("/api/v1/inventory/movements")
                .headers(headers -> headers.setBearerAuth(token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(movimiento)
                .retrieve()
                .toBodilessEntity();
        } catch (RestClientResponseException error) {
            throw traducirError(error, "No se pudo reponer el inventario");
        } catch (ResourceAccessException error) {
            throw servicioNoDisponible("inventario-service");
        } catch (RestClientException error) {
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Respuesta inválida de inventario-service"
            );
        }
    }

    private static long extraerId(String valor, String prefijo) {
        if (valor == null || !valor.matches(
            prefijo + "[1-9][0-9]*"
        )) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Identificador inválido"
            );
        }

        try {
            return Long.parseLong(valor.substring(prefijo.length()));
        } catch (NumberFormatException error) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Identificador fuera de rango"
            );
        }
    }

    private static ResponseStatusException traducirError(
        RestClientResponseException error,
        String mensaje
    ) {
        HttpStatus estado = switch (error.getStatusCode().value()) {
            case 400 -> HttpStatus.BAD_REQUEST;
            case 401 -> HttpStatus.UNAUTHORIZED;
            case 403 -> HttpStatus.FORBIDDEN;
            case 404 -> HttpStatus.NOT_FOUND;
            case 409 -> HttpStatus.CONFLICT;
            case 503 -> HttpStatus.SERVICE_UNAVAILABLE;
            default -> HttpStatus.BAD_GATEWAY;
        };

        return new ResponseStatusException(estado, mensaje);
    }

    private static ResponseStatusException servicioNoDisponible(
        String servicio
    ) {
        return new ResponseStatusException(
            HttpStatus.SERVICE_UNAVAILABLE,
            servicio + " no está disponible"
        );
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record VentaExterna(
        String id,
        String cliente,
        String email,
        String telefono,
        List<ArticuloVentaExterna> articulos,
        BigDecimal total,
        String estado
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ArticuloVentaExterna(
        String codigo,
        String nombre,
        BigDecimal precio,
        int cantidad
    ) {
    }
}