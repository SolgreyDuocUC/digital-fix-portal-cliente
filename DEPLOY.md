# Despliegue · Portal de clientes DigitalFix

Producción corre en un VPS de Contabo. Cada push a `main` ejecuta `.github/workflows/deploy-contabo.yml`, que:

1. Sincroniza el repositorio en el servidor (sin `.env` ni `backend/wallet`).
2. Escribe el `.env` de producción desde los secretos de GitHub.
3. Instala la wallet de Oracle si el secreto `ORACLE_WALLET_TGZ_B64` existe.
4. Reconstruye `portal-backend` y `portal-frontend` y los levanta con `docker compose up -d`.

El backend crea o actualiza sus tablas `PORTAL_*` en Oracle al arrancar (Flyway, historial en `flyway_schema_history_portal`).

## Secretos de GitHub (Settings → Secrets → Actions)

| Secreto | Qué es |
| --- | --- |
| `CONTABO_HOST`, `CONTABO_USER`, `CONTABO_SSH_KEY`, `CONTABO_DEPLOY_PATH` | Acceso SSH al VPS y carpeta del portal |
| `ORACLE_DB_PASSWORD` | Contraseña del usuario `ADMIN` de la Oracle Autonomous compartida |
| `ORACLE_WALLET_TGZ_B64` | Wallet de Oracle empaquetada: `tar -czf - -C <carpeta-wallet> . \| base64 -w0` |
| `PORTAL_JWT_SECRET` | Secreto del JWT del portal (`openssl rand -hex 32`) |
| `PORTAL_API_KEY` | Igual a `PORTAL_API_KEY` de ms-workorders |
| `MS_CATALOG_URL`, `MS_WORKORDERS_URL` | URLs públicas de los microservicios del panel de gestión |

La wallet solo hace falta subirla una vez: si el secreto no existe, el workflow conserva la que ya está en `backend/wallet` del servidor.

## Verificar

```bash
docker compose ps
docker compose logs -f portal-backend    # "Successfully applied ... migration" la primera vez
curl http://localhost:8091/actuator/health
curl http://localhost:3000
```

## Arquitectura

```text
Internet ──:3000──► portal-frontend (nginx) ──/api/v1──► portal-backend (Spring Boot)
                                                             │        │
                                          Oracle Autonomous ◄┘        └──► ms-catalog / ms-workorders
                                          (OCI, tablas PORTAL_*)           (panel de gestión)
```

HTTPS: un reverse proxy (Nginx Proxy Manager o Traefik) delante del puerto 3000 con Let's Encrypt.
