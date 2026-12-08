package cl.maderasfinas.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI api() {
        return new OpenAPI()
                .info(new Info()
                        .title("Maderas Finas API")
                        .version("v1")
                        .description("API REST para catálogo, usuarios, autenticación y pedidos."))
                .servers(List.of(new Server()
                        .url("/maderas-finas-api")
                        .description("API Gateway")));
    }
}
