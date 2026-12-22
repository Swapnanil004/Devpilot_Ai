# Phase 2 and core features

Status: not verified until `mvn clean verify` passes.

## Added
- V2 (schema) and V3 (code search) migrations. V1 is unchanged.
- Workspace, repository and indexing-job APIs, using your `ApiResponse` envelope and `BaseEntity`.
- Public GitHub import, Java indexing, cited search, file review, test drafts, change impact, React screen.

## Changes to Phase 1 files
- `pom.xml`: JavaParser; UTC timezone for tests and `spring-boot:run`.
- `application.yml`: binds to 127.0.0.1 (override with `SERVER_ADDRESS`, needed in a container); LLM settings.
- `ApiException`: one extra constructor. `GlobalExceptionHandler`: integrity errors return 409.
- `.env.example`, `.gitignore`: new entries.

## Run
1. Start the database: `docker compose --env-file .env -f infrastructure/docker-compose.yml up -d`
2. In `devpilot-backend`: `mvn clean verify`, then `mvn spring-boot:run`
3. In `devpilot-frontend`: `npm ci`, then `npm run dev`

IDE and JAR runs need `-Duser.timezone=UTC`. With a Gemini key set, repository code is sent to Google.

## Not built
Login and OAuth, private repositories, embeddings, background jobs, ML bug prediction,
test execution, analytics, CI and deployment.
