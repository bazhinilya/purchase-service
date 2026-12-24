# purchase-service

Downstream microservice that exposes a gRPC API for purchase management and publishes domain events to Kafka.

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-purple.svg)](https://kotlinlang.org)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)

## Tech Stack

- **JVM:** Kotlin 2.4.21 / Java 25
- **Framework:** Spring Boot 4.2.0 (WebFlux / Reactive)
- **Database:** PostgreSQL (R2DBC + Flyway)
- **Event streaming:** Spring Kafka
- **gRPC:** Spring gRPC Server (Kotlin coroutines)
- **Build:** Gradle 8.14.3

## Features

### gRPC API

- Full CRUD for purchases via gRPC (protobuf-defined service `PurchaseService`)
- RPC methods:
  - `CreatePurchase` — create a new purchase
  - `GetPurchase` — retrieve a purchase by ID
  - `UpdatePurchase` — partial update (optional fields)
  - `DeletePurchase` — delete a purchase by ID
  - `ListPurchases` — paginated list with sorting
- Proto definition: `src/main/proto/purchase.proto`
- gRPC server port: `9090` (configurable via `GRPC_PORT`)

### Domain Model (DDD)

- Aggregate root `PurchaseAggregate` with fields: `id`, `title`, `money` (amount + currency), `category`, `priority`, `receiptUrl`, `tags`, `createdBy`, `status`, `createdAt`, `updatedAt`, `purchasedAt`
- Value objects: `Title`, `Money`, `Category`, `Priority`, `ReceiptUrl`, `Tags`, `Tag`, `Currency`, `PurchaseStatus`
- Domain events: `PurchaseCreated`, `PurchaseDeleted`, `PurchaseUpdated` — serialized via Jackson (`@JsonTypeInfo` + `@JsonSubTypes`)
- Separation: JPA entity `Purchase` (persistence) and `PurchaseAggregate` (domain logic)
- `toEnvelope()` method on each event converts domain events into `EventEnvelope` for Kafka

### Event Publishing (Outbox Pattern)

- **Outbox table:** `outbox_events` with statuses `PENDING` / `SENT`
- **OutboxService** — called from use cases within the same transaction as the aggregate change. Writes events to outbox with `PENDING` status.
- **EventPublisher** — `@Scheduled` poller (every 2s), reads `PENDING` events from outbox, publishes to `purchases.events`, marks as `SENT` on success. On error — stays `PENDING` (retry).
- **Delivery guarantee:** at-least-once. Duplicates are acceptable (BFF consumer is idempotent by `id`).
- **Message format:** `EventEnvelope` with `@JsonTypeInfo` — Jackson automatically resolves the type (`purchase.created` / `purchase.deleted` / `purchase.updated`) from the `type` field.
- **Message key:** `aggregateId` (String).
- **Topics:** `purchases.events` (output).

### Health

- Actuator endpoint: `/actuator/health`

## Running

### Locally

```bash
./gradlew bootRun
```

### With Docker Compose

```bash
docker compose up --build
```

This starts:
- PostgreSQL on `localhost:5432`
- Kafka on `localhost:29092`
- Kafka UI on `localhost:8080`
- purchase-service on `localhost:8082` (HTTP) / `localhost:9090` (gRPC)

## Configuration

| Variable | Default | Description |
|---|---|---|
| `SERVER_PORT` | `8082` | HTTP server port |
| `GRPC_PORT` | `9090` | gRPC server port |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | `localhost:29092` | Kafka address |

| `DB_HOST` | `localhost` | PostgreSQL host |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_NAME` | `purchase_service` | Database name |
| `DB_USERNAME` | `postgres` | Database username |
| `DB_PASSWORD` | `postgres` | Database password |
| `OUTBOX_POLL_INTERVAL` | `2000` | Outbox poll interval (ms) |

## Project Structure

```
src/main/kotlin/ru/wood/purchase_service/
├── application/
│   ├── command/       # Commands (Create/Get/Update/Delete/List)
│   └── usecase/       # Use cases (Create/Get/Update/Delete/List)
├── domain/
│   ├── entity/        # PurchaseAggregate (domain entity)
│   ├── events/        # Domain events (PurchaseCreated, PurchaseDeleted, PurchaseUpdated)
│   ├── repository/    # PurchaseRepository (interface)
│   └── valueobject/   # Value objects (Title, Money, Category, Priority, etc.)
├── infrastructure/
│   ├── config/        # FlywayConfig, Kafka/gRPC config
│   ├── grpc/          # GrpcService, ProtoMapper, response DTOs
│   ├── outbox/        # OutboxService, OutboxEvent, OutboxRelay
│   └── persistence/   # JPA entity, R2DBC repository, mapper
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
