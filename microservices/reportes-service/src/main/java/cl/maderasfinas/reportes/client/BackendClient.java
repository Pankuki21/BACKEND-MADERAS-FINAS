package cl.maderasfinas.reportes.client;

import cl.maderasfinas.reportes.dto.PedidoDto;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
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

    public BackendClient(
        @Value("${app.ventas.url}") String ventasUrl
    ) {
        ventasClient = RestClient.builder()
            .baseUrl(ventasUrl)
            .build();
    }

    public List<PedidoDto> obtenerPedidos(String token) {
        if (token == null || token.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Token de autenticación requerido"
            );
        }

        try {
            List<PedidoDto> pedidos = ventasClient.get()
                .uri("/api/v1/orders")
                .headers(headers -> headers.setBearerAuth(token))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(new ParameterizedTypeReference<List<PedidoDto>>() {});

            if (pedidos == null) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "ventas-service entregó una respuesta vacía"
                );
            }

            return pedidos;
        } catch (RestClientResponseException error) {
            HttpStatus estado = switch (error.getStatusCode().value()) {
                case 401 -> HttpStatus.UNAUTHORIZED;
                case 403 -> HttpStatus.FORBIDDEN;
                case 404 -> HttpStatus.NOT_FOUND;
                case 503 -> HttpStatus.SERVICE_UNAVAILABLE;
                default -> HttpStatus.BAD_GATEWAY;
            };

            throw new ResponseStatusException(
                estado,
                "No se pudieron consultar ventas y pagos"
            );
        } catch (ResourceAccessException error) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "ventas-service no está disponible"
            );
        } catch (RestClientException error) {
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Respuesta inválida de ventas-service"
            );
        }
    }
}