# AGENTS.md

## Cursor Cloud specific instructions

This repo is a single Spring Boot 4.1 / **Java 25** reactive **API Gateway** (Spring Cloud
Gateway, WebFlux, Spring Data R2DBC) built with Maven via the `./mvnw` wrapper. It exposes a
CRUD REST API for managing dynamic gateway routes, persisted in PostgreSQL.

### Runtime prerequisites (already provisioned in the VM snapshot)
- **JDK 25** (Eclipse Temurin) is installed and set as the default `java`/`javac` via
  `update-alternatives`, so `./mvnw` uses it automatically. Java 21 is also present but is
  not sufficient — the build targets Java 25.
- **PostgreSQL 16** is installed. The app connects (hardcoded in
  `src/main/resources/application.yml`) to `r2dbc:postgresql://localhost:5432/postgres`
  with user `postgres` / password `0508`. That role password is already set.

### Starting PostgreSQL (required before running the app or tests)
PostgreSQL does **not** auto-start. Start it each session with:
```
sudo service postgresql start
```
The app auto-applies `src/main/resources/schema.sql` (creates the `api_route` table) on
startup via `spring.sql.init.mode: always`, so no manual migration is needed.

### Common commands
- Test: `./mvnw test` — the single `contextLoads` test starts the full Spring context and
  therefore **requires a running PostgreSQL**; it fails with a connection error otherwise.
- Run (dev): `./mvnw spring-boot:run` — starts Netty on **port 8181**.
- Build: `./mvnw package` (add `-DskipTests` to skip the DB-dependent test).
- There is no separate lint step; `./mvnw test`/`package` runs the compiler checks.

### Endpoints for a quick smoke test
- CRUD routes under `http://localhost:8181/api/v1/api-routes`
  (`POST /`, `GET /{id}`, `GET /all`, `PUT /{id}`, `DELETE /{id}`).
  The create/update JSON uses `group_code` (snake_case) for the group field.
- Health: `http://localhost:8181/actuator/health`.

### Notes / gotchas
- This is a headless backend (no web UI); verify behavior with `curl` against the endpoints
  above rather than a browser.
- The `./mvnw` wrapper needs the executable bit; the update script sets it defensively with
  `chmod +x mvnw` in case a fresh checkout lacks it.
