# DeskMate

A multi-tenant AI helpdesk built with Spring Boot 4.2 and Spring AI 2.1. This is a learning project: each lesson adds one feature.

## Prerequisites

- JDK 25
- Docker (Docker Desktop or Docker Engine with Compose v2)
- Maven 3.9+ (or IntelliJ's bundled Maven)
- An Anthropic API key

## First-time setup

```bash
git clone https://github.com/Ashjha75/DeskMate.git
cd DeskMate
git checkout dev_v1

cp .env.example .env          # then put your key in .env
mvn -N wrapper:wrapper        # once: adds ./mvnw so everyone builds with the same Maven version
```

Commit the generated `mvnw`, `mvnw.cmd` and `.mvn/` folder.

## Run locally

```bash
./mvnw spring-boot:run
```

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

Tests use Testcontainers, not `compose.yaml`, and need no API key.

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
