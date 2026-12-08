package cl.maderasfinas.returns.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;

import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;

import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI returnsOpenAPI() {

        return new OpenAPI()

            .info(

                new Info()

                    .title(
                        "Maderas Finas - API de Devoluciones"
                    )

                    .description(
                        """
                        Microservicio de devoluciones de productos
                        de Maderas Finas.

                        Funcionalidades:

                        - Registrar devoluciones parciales y totales.
                        - Consultar historial de devoluciones.
                        - Consultar devoluciones por pedido.
                        - Calcular montos segun el precio original.
                        - Reponer inventario cuando corresponda.
                        - Evitar devoluciones duplicadas mediante
                          claves de idempotencia.

                        Acceso exclusivo para administradores
                        mediante autenticacion JWT.
                        """
                    )

                    .version("1.0.0")

                    .contact(

                        new Contact()

                            .name(
                                "Equipo de desarrollo Maderas Finas"
                            )

                            .url(
                                "https://github.com/valentin188/maderas-finas-react"
                            )
                    )
            )

            .components(

                new Components()

                    .addSecuritySchemes(

                        "bearerAuth",

                        new SecurityScheme()

                            .name("bearerAuth")

                            .type(
                                SecurityScheme.Type.HTTP
                            )

                            .scheme("bearer")

                            .bearerFormat("JWT")

                            .description(
                                "Ingrese un token JWT valido de administrador"
                            )
                    )
            );
    }
}
