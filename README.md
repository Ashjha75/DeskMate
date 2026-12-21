# DeskMate

A multi-tenant AI helpdesk built with Spring Boot 4.2 and Spring AI 2.1. This is a learning project: each lesson adds one feature.

## Prerequisites

- JDK 25
- Docker Desktop or Docker Engine with Compose v2, running
- An OpenAI API key (needed to run the AI features)

## First-time setup

```bash
git clone https://github.com/Ashjha75/DeskMate.git
cd DeskMate
git checkout dev_v1

cp .env.example .env          # then add your OpenAI key to .env
```

In PowerShell, use `Copy-Item .env.example .env` instead of `cp`. Put your key in `OPENAI_API_KEY`; `OPENAI_MODEL` defaults to `gpt-4o-mini`. The Maven wrapper is included, so a separate Maven installation is not needed.

## Run locally

```bash
./mvnw spring-boot:run
```

On Windows PowerShell, run `.\mvnw.cmd spring-boot:run`.

Spring Boot starts `compose.yaml` for you: Postgres with pgvector, Redis, and Keycloak on http://localhost:8180. The containers keep running between app restarts. Stop them with `docker compose down`.

Check that everything is up:

```bash
curl -s localhost:8080/actuator/health
```

Expect `"status":"UP"`, with `db` and `redis` listed as components.

## Test

```bash
./mvnw test
```

On Windows PowerShell, run `.\mvnw.cmd test`.

Tests use Testcontainers, not `compose.yaml`, and need no API key.

## Docs

Course syllabus and project docs live in [`docs/`](docs/README.md).

## Layout

| Package | Responsibility |
| --- | --- |
| `assistant` | The AI boundary: ChatClient, prompts and advisors |
| `conversation` | Customer-facing REST API |
| `knowledge` | Help-doc ingestion and retrieval |
| `ticket` | Tickets, model tools, MCP server |
| `tenant` | Tenants, users, tenant context |
| `platform` | Security, error handling, shared config |

Rule: no controller imports `org.springframework.ai`. Controllers talk to `assistant.Assistant` only.
