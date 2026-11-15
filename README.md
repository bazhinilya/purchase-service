# purchase-service

Downstream microservice that consumes commands from Kafka and performs domain actions on purchases.

[![Kotlin](https://img.shields.io/badge/Kotlin-2.3.10-purple.svg)](https://kotlinlang.org)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)

## Tech Stack

- **JVM:** Kotlin 2.3.10 / Java 25
- **Framework:** Spring Boot 4.1.2
- **Database:** PostgreSQL (R2DBC)
- **Event streaming:** Spring Kafka
- **Build:** Gradle 8.14.3

## Features

### Kafka Command Consumption

- Subscribes to `purchases.commands` topic (consumer group: `purchases-service`)
- Supports two command types:
  - `purchase.create.requested` — create a purchase
  - `purchase.delete.requested` — delete a purchase
- Manual offset acknowledgment (`ack-mode = MANUAL`)
- On processing error, offset is not acknowledged → Kafka automatic retry

### Idempotency

- **Create:** checks for existing purchase by ID → skips and logs a warning if already exists
- **Delete:** checks for existing purchase → skips if not found

### Error Handling

- Logs `correlationId`, `commandId`, `aggregateId` on errors
- Unacknowledged offset triggers automatic Kafka retry

### Domain Model (DDD)

- Aggregate root `Purchase` with fields: `id`, `title`, `price`, `category`, `priority`, `purchased`, `createdAt`, `purchasedAt`
- Domain events: `PurchaseCreated`, `PurchaseDeleted` — serialized via Jackson (`@JsonTypeInfo` + `@JsonSubTypes`)
- Separation: JPA entity `Purchase` (persistence) and `PurchaseAggregate` (domain logic)
- `toEnvelope()` method on each event converts domain events into `EventEnvelope` for Kafka

### Event Publishing (Outbox Pattern)

- **Outbox table:** `outbox_events` with statuses `PENDING` / `SENT`
- **OutboxService** — called from command handlers within the same transaction as the aggregate change. Writes events to outbox with `PENDING` status.
- **EventPublisher** — `@Scheduled` poller (every 2s), reads `PENDING` events from outbox, publishes to `purchases.events`, marks as `SENT` on success. On error — stays `PENDING` (retry).
- **Delivery guarantee:** at-least-once. Duplicates are acceptable (BFF consumer is idempotent by `id`).
- **Message format:** `EventEnvelope` with `@JsonTypeInfo` — Jackson automatically resolves the type (`purchase.created` / `purchase.deleted`) from the `type` field.
- **Message key:** `aggregateId` (String).
- **Topics:** `purchases.commands` (input), `purchases.events` (output).

### Health

- Actuator endpoint: `/actuator/health`

## Running

```bash
./gradlew bootRun
```

## Configuration

| Variable | Default | Description |
|---|---|---|
| `SERVER_PORT` | `8082` | Server port |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Kafka address |
| `DB_HOST` | `localhost` | PostgreSQL host |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_NAME` | `purchase_service` | Database name |
| `DB_USERNAME` | `postgres` | Database username |
| `DB_PASSWORD` | `postgres` | Database password |
| `OUTBOX_POLL_INTERVAL` | `2000` | Outbox poll interval (ms) |

## Project Structure

```
src/main/kotlin/ru/wood/purchase_service/
├── command/
│   ├── model/         # Command DTOs (envelope + create/delete)
│   └── handler/       # CommandHandler (switch by type)
├── domain/
│   └── model/
│       ├── events/    # Domain events (PurchaseDomainEvent, PurchaseCreated, PurchaseDeleted)
│       └── purchase/  # PurchaseAggregate, PurchaseMapper, value objects
├── infrastructure/
│   ├── events/        # EventEnvelope (Kafka events)
│   ├── kafka/         # CommandConsumer, EventPublisher
│   ├── outbox/        # OutboxService
│   └── persistence/
│       ├── entity/    # JPA entities (Purchase, OutboxEvent, OutboxStatus)
│       └── repository/  # Spring Data R2DBC repositories
└── PurchaseServiceApplication.kt
```

## Build

```bash
./gradlew build
```

## Contributing

We welcome contributions! Please take a moment to review our guidelines:

- [Contributing Guide](CONTRIBUTING.md) — how to contribute
- [Code of Conduct](CODE_OF_CONDUCT.md) — behavior expectations
- [Security Policy](SECURITY.md) — reporting vulnerabilities

## License

This project is licensed under the [GPL-3.0 License](LICENSE) — see the LICENSE file for details.
