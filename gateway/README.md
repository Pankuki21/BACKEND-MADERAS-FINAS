# Maderas Finas Gateway

API Gateway Spring Cloud Gateway Server WebFlux. Spring Boot 4.0.1, Spring Cloud 2025.1.5, Java 21.

## Alias de la API

El identificador de ruta y prefijo público es `maderas-finas-api`.

- Request del frontend: `/maderas-finas-api/api/v1/...`
- Prefijo configurado en Gateway: `/maderas-finas-api/**`
- `StripPrefix=1` transforma la ruta a `/api/v1/...`
- Backend interno por defecto: `http://127.0.0.1:8081`
- Gateway escucha en `8080`, el puerto permitido desde Frontend EC2.

Swagger se conserva detrás del gateway en `/swagger-ui.html` y `/v3/api-docs`.

Configura `BACKEND_URI` si el servicio de negocio cambia de host o puerto. No expongas el puerto 8081 a Internet.
