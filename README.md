Microservice platform for segmented email marketing campaigns, built with Spring Boot 4 as a Maven multi-module monorepo. *Work in progress.*

## Modules

| Module | Type | Purpose |
|---|---|---|
| `xmail-migrations` | library | Flyway migrations for PostgreSQL, shared by all services |
| `xmail-model` | library | Shared model classes |
| `customer-service` | service | Customers: lookup by UUID, filtered search (JPA + MyBatis) |
| `campaign-service` | service | Marketing campaigns: creation with validation and idempotency |

## Key decisions

- **Versioned schema**: every database change is a Flyway migration, applied by the services at startup.
- **Internal ID, public UUID**: integer primary keys stay in the database; APIs expose only UUIDs.
- **Idempotent creation**: `POST /campaign/create` requires an `Idempotency-Key` header. Redis (`SET NX` + TTL) makes retries return the original response instead of creating duplicates.
- **Consistent errors**: every error response has the same JSON format (status, title, detail), based on the standard `ProblemDetail` format.
- **Real infrastructure in integration tests**: PostgreSQL and Redis run in Testcontainers; unit tests use Mockito.

## Requirements

Java 17, Docker running.

## Build and test

```bash
./mvnw clean verify
```

## Run

```bash
./mvnw clean install -DskipTests
./mvnw -pl campaign-service spring-boot:run
```

PostgreSQL and Redis start automatically through Docker Compose (`compose.yaml` in the root).

## CI

GitHub Actions runs build, tests, JaCoCo coverage and SonarQube Cloud analysis on every push and pull request. `main` accepts changes only through pull requests with a passing build.