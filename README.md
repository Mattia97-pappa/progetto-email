# Xmail

Microservice platform for email marketing campaigns, built with Spring Boot 4 as a Maven multi-module monorepo. *Work in progress.*

## How it works

1. `campaign-service` creates a campaign.
2. `POST /campaign/{uuid}/send` gets the recipients from `customer-service` (REST) and publishes one event per customer to Kafka.
3. `email-service` reads the events and sends the emails via SMTP.

If `email-service` is down, the events wait in Kafka and are processed when it restarts.

## Modules

| Module | Type | Purpose |
|---|---|---|
| `xmail-migrations` | library | Flyway migrations for PostgreSQL |
| `xmail-model` | library | Shared model classes |
| `customer-service` | service | Customers: lookup and search (JPA + MyBatis) |
| `campaign-service` | service | Campaigns: creation and sending |
| `email-service` | service | Kafka consumer that sends the emails |

## Key decisions

- **Asynchronous sending**: Kafka decouples who requests the emails from who sends them. The send endpoint answers `202 Accepted` immediately.
- **No double sending**: a campaign moves `DRAFT → SENDING → SENT` with an atomic database update, so two parallel requests cannot both send it.
- **Idempotent creation**: `POST /campaign/create` requires an `Idempotency-Key` header. Redis makes retries return the original response instead of creating duplicates.
- **Versioned schema**: every database change is a new Flyway migration.
- **Internal ID, public UUID**: integer primary keys stay in the database; APIs expose UUIDs.
- **Consistent errors**: every error response has the same JSON format (status, title, detail), based on `ProblemDetail`.
- **Real infrastructure in integration tests**: PostgreSQL and Redis run in Testcontainers; unit tests use Mockito.

## Run

Requires Java 17 and Docker. PostgreSQL, Redis, Kafka and Mailpit start automatically from `compose.yaml`.

```bash
./mvnw clean install -DskipTests
./mvnw -pl customer-service spring-boot:run   # port 8081
./mvnw -pl campaign-service spring-boot:run   # port 8082
./mvnw -pl email-service spring-boot:run
```

Sent emails are visible in Mailpit at http://localhost:8025.

## Build and test

```bash
./mvnw clean verify
```

## CI

GitHub Actions runs build, tests, JaCoCo coverage and SonarQube Cloud analysis on every push and pull request. `main` accepts changes only through pull requests with a passing build.