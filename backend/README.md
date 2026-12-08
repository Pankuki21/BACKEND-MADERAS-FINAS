# Backend Maderas Finas
API REST del proyecto `maderas-finas-react`, implementada con Spring Boot 4.0.1 y Java 21.

## Iniciar la tienda local completa

Desde la carpeta raíz `BACKEND-MADERAS-FINAS`, ejecuta en PowerShell:

```powershell
.\iniciar-tienda.ps1
```

El iniciador compila si hace falta e inicia los siete microservicios y el Gateway. Usa H2 local y guarda los registros en `.runtime/registros/`.

Para detener los procesos que inició:

```powershell
.\detener-tienda.ps1
```

Después inicia el frontend desde su repositorio con `npm run dev`.

## Capas
- `controlador`: endpoints REST para autenticación, productos, usuarios y pedidos.
- `servicio`: reglas de negocio y transacciones.
- `repositorio`: persistencia con Spring Data JPA.
- `modelo`: entidades de productos, usuarios, pedidos y detalles.
- `dto`: contratos de entrada y salida de la API.
- `configuracion`: seguridad JWT, CORS, OpenAPI y datos iniciales.

## Base de datos
El perfil local usa H2 relacional en archivo y modo compatible con MySQL. El perfil `prod` usa MySQL con `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`.

## Usuarios semilla
Configura `BOOTSTRAP_ADMIN_EMAIL` y `BOOTSTRAP_ADMIN_PASSWORD`; opcionalmente `BOOTSTRAP_SELLER_EMAIL` y `BOOTSTRAP_SELLER_PASSWORD`.

## Rutas
- `GET /api/v1/products`, `GET /{codigo}` catálogo público.
- `POST`, `PUT /{codigo}`, `DELETE /{codigo}` productos: Admin.
- `/api/v1/auth`: login, registro de clientes, sesión actual, renovación y cierre con cookie JWT HttpOnly.
- `/api/v1/users`: gestión de usuarios para Admin.
- `/api/v1/orders`: pedidos; el servicio calcula total y valida stock.
- Swagger UI: `/swagger-ui.html`.

En producción, configurar HTTPS, `COOKIE_SECURE=true` y un proxy inverso para servir frontend y API bajo el mismo origen.
