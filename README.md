# Habesha Restaurant

Native ordering app for an Ethiopian restaurant: pickup, order from the table, and delivery.

| Folder | What it holds |
|---|---|
| `api/` | OpenAPI contract shared by the backend and the apps |
| `backend/` | Spring Boot API with PostgreSQL |
| `skills/` | Guides shared by Claude Code and Codex |

Work is tracked in [TASKS.md](TASKS.md). Rules for coding agents are in [AGENTS.md](AGENTS.md).

The iOS apps will be added in `ios/`.

## Run the backend

Needs Java 21, Maven and Docker.

```sh
docker compose up -d
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=demo
```

The `demo` profile loads placeholder branches and dishes. Try <http://localhost:8080/v1/branches>.

## Test

With the database running: `cd backend && mvn verify`
