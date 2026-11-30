# Backend del portal de clientes DigitalFix

Monolito Spring Boot 4 (Java 21) del portal para **clientes y equipo comercial**. Maneja lo que es propio del
portal (identidad, cupones, pedidos, reseñas) y **delega en los microservicios** lo que ya es de ellos:
catálogo y stock en `ms-catalog`, órdenes de trabajo y seguimiento en `ms-workorders`. Cada pedido se convierte
en una orden de trabajo que el **panel de gestión** ve y opera de inmediato.

```text
Frontend portal ──JWT del portal──► Backend portal ──────────────────────► ms-catalog
                                      │    │                                repuestos, stock, reserva (hold)
                                      │    └──X-Portal-Api-Key───────────► ms-workorders /api/externo/**
                                      ▼                                     servicios, comunas, OT, seguimiento
                             Oracle (tablas PORTAL_*)                              ▲
Panel de gestión (Angular) ──Entra ID──► BFF ──────────────────────────────────────┘ ve y opera las mismas OT
```

## Modelo de datos (3FN)

Tablas en la Oracle compartida con el panel de gestión, creadas por Flyway
(`src/main/resources/db/migration`). Hibernate no modifica el esquema.

| Tabla | Guarda | No guarda (y por qué) |
| --- | --- | --- |
| `PORTAL_USUARIO` | Clientes y equipo comercial, hash BCrypt, `ID_COMUNA` | Nombres de comuna/región: son del catálogo de ms-workorders |
| `PORTAL_ITEM` | Código y nombre de cada repuesto/servicio usado | Precio y stock: se consultan en vivo |
| `PORTAL_CUPON` | Cupones de Marketing y su contador de usos | — |
| `PORTAL_PEDIDO` | Dirección, cupón (FK), descuento aplicado, OT asociada | Subtotal y total: se calculan desde las líneas |
| `PORTAL_PEDIDO_ITEM` | Ítem (FK), cantidad y precio cobrado | Código y nombre: están en `PORTAL_ITEM` |
| `PORTAL_RESENIA` | Ítem (FK), cliente (FK), estrellas, comentario, plan de mejora | Nombre/comuna del cliente y "compra verificada": se derivan |

## Flujo del checkout (`POST /api/v1/orders`)

1. Precios vigentes de ms-catalog y ms-workorders (el navegador no envía precios).
2. Cupón (si viene), validado contra el subtotal.
3. Reserva de stock de los repuestos en ms-catalog (`verify-and-hold`, todo o nada) → 409 con detalle si falta.
4. OT en ms-workorders (`POST /api/externo/ordenes-trabajo`): reutiliza al cliente por **RUT** o lo crea.
   Si falla, se **libera la reserva** y no queda nada a medias.
5. Se guarda el pedido y el uso del cupón en una transacción local.

## Endpoints

| Ruta | Acceso |
| --- | --- |
| `POST /api/v1/auth/register` · `/login` · `/refresh` | público |
| `GET /api/v1/ubicaciones/regiones` · `/regiones/{id}/comunas` | público |
| `GET /api/v1/resenias/item/{REPUESTO\|SERVICIO}/{id}` · `/resumen` | público |
| `GET·PUT·DELETE /api/v1/users/me`, `PUT /api/v1/users/me/password` | con sesión |
| `GET /api/v1/promo-codes/{codigo}?subtotal=` | con sesión |
| `POST /api/v1/stock/verify-and-hold` · `/release-hold` | CLIENTE |
| `POST /api/v1/orders` · `GET /orders/my-orders` · `GET /orders/{PED-…\|OT-…}` | CLIENTE |
| `POST /api/v1/resenias` | CLIENTE |
| `GET·POST /api/v1/promo-codes` · `PUT·DELETE /promo-codes/admin/{id}` | MARKETING |
| `/api/v1/resenias/admin/**` | MARKETING, VENDEDOR, JEFE_VENTAS |

Swagger: `http://localhost:8090/swagger-ui.html` (botón *Authorize* con el `accessToken` del login).

## Ejecutar

1. Copiar `.env.example` a `.env` y completar `SPRING_DATASOURCE_PASSWORD`, `PORTAL_JWT_SECRET` y `MS_WORKORDERS_API_KEY`.
2. Copiar la wallet de Oracle (la misma de los microservicios) a `./wallet`.
3. En **ms-workorders**, `PORTAL_API_KEY` con el mismo valor que `MS_WORKORDERS_API_KEY`.
4. `./mvnw spring-boot:run`. La primera vez Flyway crea las tablas `PORTAL_*`.

Con `PORTAL_DATOS_DEMO=true`: `cliente@digitalfix.cl / Cliente123!`, `marketing@digitalfix.cl / Marketing123!`,
`vendedor@digitalfix.cl / Vendedor123!`, `jefe@digitalfix.cl / JefeVentas123!` y el cupón `BIENVENIDA10`.

## Estructura

`controller/<Área>` → `services/<Área>` (interfaz + `Impl`) → `repository/` → `model/`. Además: `remote/` con los
clientes de los microservicios, `security/` (JWT del portal), `dto/`, `validations/RUN`, `exceptions/` y `config/`.
