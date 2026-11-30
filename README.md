# DigitalFix · Portal de clientes

Tienda y seguimiento de órdenes para clientes, más las vistas del equipo comercial (vendedor, marketing y jefe de ventas).

- `frontend/`: React + Vite.
- `backend/`: Spring Boot. Maneja la identidad y el JWT propios del portal, y consume ms-catalog y ms-workorders del panel de gestión.

Los datos del portal viven en la **misma Oracle Autonomous (OCI) del panel de gestión**, en tablas `PORTAL_*` creadas por Flyway (`backend/src/main/resources/db/migration`).

## Con Docker

1. Copia la plantilla de variables y complétala:

   ```bash
   cp .env.example .env
   ```

   Completa `ORACLE_DB_PASSWORD`, `PORTAL_JWT_SECRET` (genéralo con `openssl rand -hex 32`) y `PORTAL_API_KEY`, que debe ser igual a `PORTAL_API_KEY` en el `.env` de `digitalfix-infrastructure` (la lee ms-workorders).
2. Copia la wallet de Oracle (la misma de los microservicios) a `backend/wallet/`. No se versiona.
3. Levanta el portal según dónde esté el panel de gestión:

   | El panel está... | Comando | `MS_CATALOG_URL` / `MS_WORKORDERS_URL` |
   | --- | --- | --- |
   | En tu equipo, fuera de Docker (IDE) | `docker compose up -d --build` | `http://host.docker.internal:8088` / `:8085` (valor por defecto) |
   | En otro servidor | `docker compose up -d --build` | `http://<ip-o-dominio>:<puerto>` |
   | En este mismo Docker (`digitalfix-infrastructure`) | `docker compose -f docker-compose.yml -f docker-compose.panel.yml up -d --build` | Las fija `docker-compose.panel.yml` |

4. Abre el portal en <http://localhost:3000>. El Swagger del backend está en <http://localhost:8091/swagger-ui.html> (solo desde el propio equipo) y el estado en <http://localhost:8091/actuator/health>.

| Contenedor | Qué hace |
| --- | --- |
| `portal-frontend` | nginx sirve la app y reenvía `/api/v1` al backend. |
| `portal-backend` | Spring Boot en el puerto 8090. Guarda en Oracle y llama a ms-catalog y ms-workorders. |

`PORTAL_DATOS_DEMO=true` crea cuentas de prueba para cada rol y el cupón `BIENVENIDA10`. Viene apagado porque la base es la de producción. Si los microservicios no responden, la tienda y "Mis órdenes" muestran un aviso, pero el login y la cuenta funcionan.

## En desarrollo

- **Backend:** `cd backend`, copia `.env.example` a `.env` y la wallet a `backend/wallet/`, y luego `./mvnw spring-boot:run`.
- **Frontend:** `cd frontend`, luego `npm install` y `npm run dev`. Abre <http://localhost:5173>; Vite reenvía `/api/v1` al backend en el puerto 8090.
- **Pruebas:** `cd backend && ./mvnw test`. Usan H2 en modo Oracle con las mismas migraciones de Flyway; no tocan la base real.

El despliegue a producción está en [DEPLOY.md](DEPLOY.md).
