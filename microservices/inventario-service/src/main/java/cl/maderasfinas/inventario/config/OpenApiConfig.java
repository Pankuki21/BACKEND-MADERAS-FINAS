package cl.maderasfinas.inventario.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI inventarioOpenApi() {
        return new OpenAPI()
            .info(new Info()
                .title("Inventario")
                .version("v1")
                .description("Stock y movimientos de inventario"));
    }
}