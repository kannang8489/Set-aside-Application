# Planner-Coder Todo — 11
**Requirement:** Containerize the application and database for consistent deployment across environments.

Acceptance Criteria:
- Docker Compose file builds and links PostgreSQL and Spring Boot containers
- Frontend built and served or proxied correctly

Technical Hints: Use multi-stage Docker builds to keep the final image size small.

Dependencies: Task Multi-Module Project Initialization

---

## Wiring Manifest

### Existing (preserve every line when modifying these files)
- `web/src/main/resources/application.properties`: DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD, SERVER_PORT env vars already used
- `client/.env`: VITE_API_URL=http://localhost:8080
- `.env`: SERVER_PORT, DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD

### Planned (add exactly these in STEP 3 — decided now, not during coding)
- `Dockerfile` (project root): multi-stage Maven build → slim JRE runtime image for Spring Boot
- `client/Dockerfile`: multi-stage Node build → Nginx serving static files and proxying /api to backend
- `docker-compose.yml`: postgres service, backend service (Dockerfile), frontend service (client/Dockerfile)
- `client/nginx.conf`: Nginx config — serve built React files, proxy /api/* → backend:8080
- `.env.docker`: Docker-specific environment overrides (DB_HOST=postgres, etc.)

---

## All Tasks

| ID | Task | Files | Status | Depends On |
|---|---|---|---|---|
| T-001 | Spring Boot multi-stage Dockerfile + client multi-stage Dockerfile + Nginx config | `Dockerfile`, `client/Dockerfile`, `client/nginx.conf` | completed | — |
| T-002 | Docker Compose orchestration file + Docker env file | `docker-compose.yml`, `.env.docker` | completed | T-001 |
