package cl.maderasfinas.compras.client;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class InventarioClient {

    private final RestClient inventario;
    private final String clave;

    public InventarioClient(
        @Value("${app.inventario.base-url}") String baseUrl,
        @Value("${app.servicios.clave}") String clave
    ) {
        this.inventario = RestClient.builder().baseUrl(baseUrl).build();
        this.clave = clave;
    }

    public void registrarMovimiento(
        String codigo,
        String tipo,
        int cantidad,
        String motivo,
        String referencia
    ) {
        inventario.post()
            .uri("/api/v1/inventory/movements")
            .header("X-Internal-Key", clave)
            .contentType(MediaType.APPLICATION_JSON)
            .body(Map.of(
                "codigoProducto", codigo,
                "tipo", tipo,
                "cantidad", cantidad,
                "motivo", motivo,
                "referencia", referencia
            ))
            .retrieve()
            .toBodilessEntity();
    }
}
