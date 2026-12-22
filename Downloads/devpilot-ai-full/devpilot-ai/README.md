# DevPilot AI

Java 21, Spring Boot 4.1.4, Spring AI 2.0.4 (BOM only so far), PostgreSQL + pgvector.

Phase 1 (backend foundation) setup, tests and explanations: [docs/PHASE-1.md](docs/PHASE-1.md).

Later phases add `devpilot-ai/` (ML), `devpilot-runner/` (isolated tests) and `devpilot-frontend/`.
They integrate over HTTP, so none of them shares code or a database connection with another.
