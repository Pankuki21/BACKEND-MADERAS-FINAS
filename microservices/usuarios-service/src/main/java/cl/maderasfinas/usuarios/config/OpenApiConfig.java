package cl.maderasfinas.usuarios.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI usuariosOpenApi() {
        return new OpenAPI()
            .info(new Info()
                .title("Usuarios y clientes")
                .version("v1")
                .description("Autenticación y administración de usuarios"))
            .servers(List.of(
                new Server()
                    .url("/maderas-finas-api")
                    .description("API Gateway")
            ));
    }
}