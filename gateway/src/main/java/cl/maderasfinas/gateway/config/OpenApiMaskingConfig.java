package cl.maderasfinas.gateway.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.cloud.gateway.filter.factory.rewrite.RewriteFunction;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Configuration
public class OpenApiMaskingConfig {

    @Bean
    RewriteFunction<String, String> openApiMaskingFunction(
    ) {
        ObjectMapper objectMapper = new ObjectMapper();
        return (exchange, body) -> Mono.just(mascarar(exchange, body, objectMapper));
    }

    private String mascarar(
        ServerWebExchange exchange,
        String body,
        ObjectMapper objectMapper
    ) {
        if (body == null || body.isBlank()) {
            return body;
        }

        Route rutaGateway = exchange.getAttribute(
            ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR
        );
        String alias = rutaGateway == null
            ? exchange.getRequest().getURI().getPath()
                .substring(exchange.getRequest().getURI().getPath().lastIndexOf('/') + 1)
            : rutaGateway.getId().substring(rutaGateway.getId().lastIndexOf('-') + 1);

        try {
            ObjectNode documento = (ObjectNode) objectMapper.readTree(body);
            JsonNode rutasActuales = documento.path("paths");
            if (rutasActuales instanceof ObjectNode rutas) {
                ObjectNode rutasPublicas = objectMapper.createObjectNode();
                rutas.fields().forEachRemaining(entrada -> {
                    String camino = entrada.getKey();
                    if (camino.startsWith("/internal/")
                        || camino.startsWith("/api/v1/internal/")) {
                        return;
                    }
                    if ("m3p9".equals(alias)) {
                        if ("/api/v1/products/offers".equals(camino)) {
                            rutasPublicas.set("/", entrada.getValue());
                        }
                        return;
                    }
                    String publico = camino.startsWith("/api/v1/")
                        ? camino.substring("/api/v1".length())
                        : camino;
                    rutasPublicas.set(publico, entrada.getValue());
                });
                documento.set("paths", rutasPublicas);
            }

            ArrayNode servidores = objectMapper.createArrayNode();
            ObjectNode servidor = objectMapper.createObjectNode();
            servidor.put("url", "/maderas-finas-api/api/v1/" + alias);
            servidor.put("description", "Acceso público mediante Gateway");
            servidores.add(servidor);
            documento.set("servers", servidores);
            return objectMapper.writeValueAsString(documento);
        } catch (Exception error) {
            return body;
        }
    }
}
