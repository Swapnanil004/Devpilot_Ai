# Phase 1: backend foundation

**Status:** written against Spring Boot 4.1.4, but not yet compiled or run. Your `mvn verify` is the first real check.

## Run it
Needs JDK 21, Maven 3.9+ and Docker (running). From the `devpilot-ai` folder:

    java -version && mvn -version && docker version
    cp .env.example .env            # PowerShell: Copy-Item .env.example .env
    # edit .env and set DB_PASSWORD
    docker compose --env-file .env -f infrastructure/docker-compose.yml up -d
    cd devpilot-backend
    mvn verify                      # tests start their own PostgreSQL container
    mvn spring-boot:run

## Postman tests (base URL http://localhost:8080)

| Request | Expected |
|---|---|
| GET `/actuator/health` | 200, `status` is `UP` |
| GET `/api/v1/system/info` | 200, `data.name` = `devpilot-backend`, `data.javaVersion` = `21` or newer |
| POST `/api/v1/system/echo` body `{"message":"hello"}` | 200, `data.message` = `hello` |
| Same, body `{"message":""}` | 400, `VALIDATION_FAILED` |
| Same, body `{` | 400, `BAD_REQUEST` |
| GET `/api/v1/system/echo` | 405, `METHOD_NOT_ALLOWED` |
| GET `/api/v1/nope` | 404, `NOT_FOUND` |

Envelope:

    {"success":false,"data":null,
     "error":{"code":"VALIDATION_FAILED","message":"Request validation failed",
              "fields":{"message":"message is required"}},
     "requestId":"...","timestamp":"..."}

Actuator keeps its own standard format so that monitoring tools can read it.

## What each file does (paths under devpilot-backend)

| File | Purpose and key annotations |
|---|---|
| `pom.xml` | The Boot parent manages versions. Boot 4 uses `starter-webmvc` and needs `starter-flyway`. |
| `DevPilotApplication` | `@SpringBootApplication`: configuration, auto-configuration and component scan. |
| `config/AppProperties` | `@ConfigurationProperties` + `@Validated`: typed settings checked at startup. |
| `config/WebConfig` | CORS for the future React app, from an explicit origin list. |
| `config/JpaConfig` | `@EnableJpaAuditing` fills the timestamps. |
| `common/entity/BaseEntity` | `@MappedSuperclass`: UUID and audit columns for Phase 2. |
| `common/logging/RequestIdFilter` | Puts a request ID in the MDC; `OncePerRequestFilter` avoids double runs. |
| `common/response/ApiResponse` | Generic record used as the response envelope. |
| `common/error/ApiException` | Expected business errors with a status and code. |
| `common/error/GlobalExceptionHandler` | `@RestControllerAdvice`: one error format, no leaked stack traces. |
| `common/system/*` | Controller to service to DTO; `@Valid` triggers Bean Validation. |
| `*/package-info.java` | Reserves module packages without fake classes. |
| `application.yml`, `application-prod.yml` | Environment-driven config; JSON logs in `prod`. |
| `db/migration/V1__enable_pgvector.sql` | First versioned migration. Never edit it once applied. |
| `DevPilotIntegrationTest` | `@ServiceConnection` wires a real PostgreSQL container into Spring. |
| `SystemControllerTest` | `@WebMvcTest` loads only the web layer; `@MockitoBean` replaces the service. |
| `RequestIdFilterTest` | Plain unit test for log-injection protection. |

## Common errors

| Symptom | Fix |
|---|---|
| `release version 21 not supported` | Point `JAVA_HOME` to JDK 21. |
| `Could not find a valid Docker environment` | Start Docker, then rerun. |
| `password authentication failed` | The volume keeps the first password. For disposable local data only: run compose `down -v`, then `up -d`. |
| Port 5432 in use | Stop the local PostgreSQL, or change the compose port and `DB_URL`. |
| `set DB_PASSWORD in .env` | Pass `--env-file .env` from the repo root and fill in the value. |
| `.env` ignored by the app | Run Maven from inside `devpilot-backend`. |

## Interview points
- Why Flyway with `ddl-auto: validate`? Schema changes are reviewed and repeatable; Hibernate only checks them.
- Why `open-in-view: false`? It stops hidden queries during JSON serialization.
- Why DTOs? The API stays independent of the database, and private fields do not leak.

## Not in this phase
No authentication yet, so run it only on your own machine. Entities are Phase 2.
