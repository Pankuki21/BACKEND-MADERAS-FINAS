# Maderas Finas Gateway

El Gateway concentra las rutas públicas de la tienda en el puerto `8080`. El frontend solicita sus API a través de `/maderas-finas-api/api/v1/` y usa únicamente las máscaras públicas configuradas aquí:

| Máscara pública | Función |
| --- | --- |
| `q7m4` | acceso y cuentas |
| `x2k8` | productos y categorías |
| `m3p9` | ofertas |

La consulta pública de ofertas usa `GET /maderas-finas-api/api/v1/m3p9`. Su documentación está disponible en `/maderas-finas-api/docs/m3p9`. El Gateway dirige esta solicitud al servicio correspondiente y presenta la documentación bajo la máscara pública.

| `v9c3` | existencias y movimientos |
| `b4n6` | proveedores y compras |
| `r5d1` | carrito, ventas y pagos |
| `t8p2` | despachos y devoluciones |
| `z3h7` | reportes e historial |

Los nombres internos permanecen en las rutas de cada servicio; solo el Gateway define la máscara pública y la traducción al destino. El Swagger público del Gateway está en `/swagger-ui.html`. Sus documentos por servicio se publican en `/maderas-finas-api/docs/{máscara}` y adaptan las rutas para ejecutar las operaciones a través de las máscaras.

Cada servicio usa H2 local según su propia configuración. Los destinos del Gateway se pueden cambiar mediante `USUARIOS_URI`, `CATALOGO_URI`, `INVENTARIO_URI`, `COMPRAS_URI`, `VENTAS_URI`, `RETURNS_URI` y `REPORTS_URI`.
