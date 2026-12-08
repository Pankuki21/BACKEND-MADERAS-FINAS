package cl.maderasfinas.catalogo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI catalogoOpenApi() {
        return new OpenAPI()
            .info(new Info()
                .title("Catálogo")
                .version("v1")
                .description("Administración de productos y categorías"));
    }
}