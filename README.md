# Xmail

Xmail sends email marketing campaigns to customers.
It is built with Spring Boot 4 and split into small services. *Work in progress.*

## How it works

1. You create a campaign.
2. You ask to send it.
3. Xmail gets the list of customers.
4. Xmail puts one message per customer in a queue (Kafka).
5. Another service reads the queue and sends the emails.

If the email service is off, no email is lost: the messages wait in the queue.

## Services

| Name | What it does |
|---|---|
| `customer-service` | Stores the customers |
| `campaign-service` | Creates and sends the campaigns |
| `email-service` | Sends the emails |
| `xmail-migrations` | Creates and updates the database tables |
| `xmail-model` | Classes shared by the services |

## Tools

- **PostgreSQL**: the database
- **Redis**: blocks duplicate campaigns when a request is sent twice
- **Kafka**: the queue between the services
- **Mailpit**: a fake email server for testing
- **Docker Compose**: starts all of the above

## Good to know

- A campaign can be sent **only once**, even if you click "send" twice.
- The API shows **UUIDs**, never the database IDs.
- Every error has the **same JSON format**.
- Tests use a **real database** in Docker, not a fake one.

## Run it

You need Java 17 and Docker.

```bash
./mvnw clean install -DskipTests
./mvnw -pl customer-service spring-boot:run
./mvnw -pl campaign-service spring-boot:run
./mvnw -pl email-service spring-boot:run
```

Open http://localhost:8025 to see the emails.

## Test it

```bash
./mvnw clean verify
```

Every push runs the tests and a code quality check on GitHub.