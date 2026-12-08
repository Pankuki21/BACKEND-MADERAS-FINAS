# Maderas Finas — Backend

Este repositorio contiene el Gateway y los microservicios de la tienda. El frontend se conecta a los servicios a través del Gateway.

## Componentes

| Componente | Carpeta | Puerto |
|---|---|---:|
| Gateway | `gateway` | 8080 |
| Usuarios y autenticación | `microservices/usuarios-service` | 8084 |
| Catálogo y ofertas | `microservices/catalogo-service` | 8085 |
| Inventario | `microservices/inventario-service` | 8086 |
| Proveedores y compras | `microservices/compras-service` | 8087 |
| Carrito, ventas y pagos | `microservices/ventas-service` | 8088 |
| Despachos y devoluciones | `microservices/returns-service` | 8083 |
| Reportes | `microservices/reportes-service` | 8082 |

## Iniciar localmente

Desde la raíz del repositorio, abre PowerShell y ejecuta:

```powershell
.\iniciar-tienda.ps1
```

El script inicia los siete microservicios y el Gateway. El frontend se inicia por separado desde su repositorio con `npm run dev`.

Para detener la tienda:

```powershell
.\detener-tienda.ps1
```

El Gateway queda disponible en `http://localhost:8080`.

## Base de datos

Los microservicios usan H2 local, según la configuración de cada servicio. Las operaciones de venta, pago, inventario, compras, despacho, devoluciones e informes se coordinan entre los servicios correspondientes.

## Rutas públicas del Gateway

El frontend envía las solicitudes bajo `/maderas-finas-api/api/v1/` y utiliza estas máscaras:

| Máscara | Función |
|---|---|
| `q7m4` | Autenticación y usuarios |
| `x2k8` | Productos y categorías |
| `m3p9` | Ofertas |
| `v9c3` | Existencias y movimientos |
| `b4n6` | Proveedores y compras |
| `r5d1` | Carrito, ventas y pagos |
| `t8p2` | Despachos y devoluciones |
| `z3h7` | Reportes e historial |

La consulta de ofertas usa `GET /maderas-finas-api/api/v1/m3p9`. El Gateway aplica las máscaras y dirige cada solicitud al servicio correspondiente.

La documentación OpenAPI del Gateway está disponible en `/swagger-ui.html`. Los documentos por máscara se publican en `/maderas-finas-api/docs/{máscara}`.