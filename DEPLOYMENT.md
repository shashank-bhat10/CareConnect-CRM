# Deployment and operations

## Current status

The public GitHub repository was created and the application, documentation and CI configuration were pushed. Local backend/frontend execution and PostgreSQL migration were verified. Docker is not installed on the local command PATH, but the full Docker image successfully built on GitHub Actions. Render deployment is prepared as a Blueprint, with structural JSON Schema validation. The selected **Primary** Render connection returned “requires reauthentication” during workspace discovery, so no live cloud deployment URL is asserted.

## Docker / Compose

The root multi-stage Dockerfile builds React with Node 22, compiles Java with Maven/Temurin 21, and runs the combined application as a non-root account on a Java 21 JRE. Compose adds PostgreSQL 17 and waits for its health check. Copy `.env.example` to `.env` and choose local secrets before `docker compose up --build`. The frontend is then served at http://localhost:8080; Vite is only needed for development.

Required secrets are `DB_PASSWORD`, `JWT_SECRET` (at least 32 bytes) and `SEED_PASSWORD` (12–72 characters during initial demo seeding). Secrets are never committed. Root `.env` is consumed by Compose; standalone Java requires exported environment variables. Existing populated demo databases are not reseeded or reset on restart.

## Render Blueprint

[Deploy this repository through Render](https://dashboard.render.com/blueprint/new?repo=https://github.com/shashank-bhat10/CareConnect-CRM).

1. Reconnect the selected Primary Render account and confirm the intended workspace.
2. Ensure `render.yaml` and Dockerfile are present on GitHub main.
3. Open the Blueprint link; connect GitHub if prompted.
4. Review the free-plan web service and PostgreSQL database in Singapore. Check current free-tier restrictions and eligibility; no paid upgrade is authorized by this configuration.
5. Supply SEED_PASSWORD in Render's secret prompt. JWT_SECRET uses Render generation; database secrets use `fromDatabase` references.
6. Validate using `render blueprints validate render.yaml` when the Render CLI is available. Local verification used the public JSON Schema; that does not replace platform-aware validation.
7. Apply and monitor the specific deployment until live. Initial builds may take time; a queued deploy is not a successful release.
8. Verify `/api/health`, login, dashboard and the enquiry → appointment → follow-up path. Check denied manager writes and saved mock notification failure. Record the actual URL and deploy commit only after success.

The combined frontend/API uses one origin. DB host/port/name/user/password are wired separately to Spring's JDBC URL. Do not pass a raw `postgres://` URL as DB_URL. Frontend CORS configuration is only needed for a separate frontend origin. The application respects Render's PORT.

## Operations and recovery

Flyway runs before JPA validation on startup. Back up the database before schema upgrades; introduce a new migration rather than editing an applied migration. Application rollback does not roll back database changes. `/api/health` is a process-health endpoint, not a deep database-readiness guarantee. Inspect startup and database errors without logging credentials.

JWT signing-key rotation invalidates existing sessions; users must sign in again. Disabling an account or changing its role takes effect on the next API request, since JWT subjects are reloaded. There is no background queue or scheduled reminder runner. Use a separately designed production environment, access policies, backup/restore tests and security review before extending beyond synthetic demonstrations.

## References used for configuration

[Render Blueprint reference](https://render.com/docs/blueprint-spec), [environment variables](https://render.com/docs/configure-environment-variables), [compute plans](https://render.com/docs/compute-plans), and [private network](https://render.com/docs/private-network). Plan availability and free-tier behavior can change; inspect the deployment review before applying.
