<div align="center">

# Reactive WebFlux + R2DBC + Kafka

[![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![WebFlux](https://img.shields.io/badge/WebFlux-Reactive-6DB33F?logo=spring&logoColor=white)](https://docs.spring.io/spring-framework/reference/web/reactive.html)
[![R2DBC](https://img.shields.io/badge/R2DBC-PostgreSQL-4169E1?logo=postgresql&logoColor=white)](https://r2dbc.io/)
[![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-3.7-231F20?logo=apachekafka&logoColor=white)](https://kafka.apache.org/)
[![Reactor Kafka](https://img.shields.io/badge/Reactor%20Kafka-Reactive-231F20?logo=apachekafka&logoColor=white)](https://projectreactor.io/)
[![Gradle](https://img.shields.io/badge/Gradle-8.x-02303A?logo=gradle&logoColor=white)](https://gradle.org/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)](https://www.docker.com/)
[![JUnit 5](https://img.shields.io/badge/JUnit%205-Tests-25A162?logo=junit5&logoColor=white)](https://junit.org/junit5/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**A fully reactive Spring Boot microservice** — non-blocking REST API, reactive persistence with R2DBC, and event streaming with Reactor Kafka. One-command run with Docker Compose.

**[Features](#-features)** • **[Architecture](#-architecture)** • **[Quick Start](#-quick-start)** • **[API](#-api)** • **[Tech Stack](#-tech-stack)**

</div>

---

## ✨ Features

| Feature | Description |
|--------|-------------|
| **Non-blocking REST** | All endpoints return `Mono`/`Flux`; no thread-per-request blocking. |
| **Reactive persistence** | R2DBC with PostgreSQL — async driver, backpressure-friendly. |
| **Reactive Kafka** | Produce order-created events via Reactor Kafka; consume in the same app with `KafkaReceiver`. |
| **Event-driven** | On order create: persist to DB, then publish to `order-events` topic; consumer logs and acknowledges. |
| **Docker Compose** | Single command runs Postgres, Kafka (KRaft), and the app with health-based startup order. |
| **Tests** | `@WebFluxTest` for controller, unit tests for service with mocked repository and Kafka sender. |
| **Actuator** | Health and info endpoints for monitoring. |

---

## 🏗 Architecture

```mermaid
flowchart LR
    subgraph Clients
        C[HTTP Client]
    end
    subgraph "Spring Boot :8080"
        REST[REST API]
        REST --> OrderService
        OrderService --> OrderRepository
        OrderService --> KafkaSender
        OrderRepository --> R2DBC[(PostgreSQL)]
        OrderEventConsumer --> KafkaReceiver
    end
    subgraph "Kafka"
        T[order-events]
    end
    C --> REST
    KafkaSender --> T
    T --> KafkaReceiver
```

**Flow:** Client creates an order via `POST /api/orders`. The service persists it with R2DBC and publishes an event to Kafka. A reactive consumer in the same process subscribes to the topic and processes events (e.g. logging). All I/O is non-blocking.

---

## 🚀 Quick Start

### With Docker Compose (recommended)

```bash
git clone https://github.com/NullPoint3rDev/reactive-webflux-r2dbc-kafka.git
cd reactive-webflux-r2dbc-kafka
docker compose up -d --build
```

Wait for all services to be healthy (~30–60 s). API: **http://localhost:8080**

```bash
# Create an order
curl -s -X POST http://localhost:8080/api/orders -H "Content-Type: application/json" -d '{"amount": 100}'

# List orders
curl -s http://localhost:8080/api/orders
```

### Local (JDK 21 + Gradle)

1. Start Postgres and Kafka (e.g. `docker compose up -d postgres kafka`).
2. Ensure DB `reactive_db` exists and table `orders` is created (see `init/01-schema.sql`).
3. Run: `./gradlew bootRun`.

---

## 📡 API

| Method | Path | Description |
|--------|------|-------------|
| **POST** | `/api/orders` | Create an order. Body: `{"amount": number}`. Returns 201 and the created order. |
| **GET** | `/api/orders` | List all orders. |
| **GET** | `/api/orders/{orderId}` | Get order by ID. Returns 404 if not found. |

**Health:** `GET /actuator/health` • `GET /actuator/info`

---

## 📦 Tech Stack

| Layer | Technology |
|-------|------------|
| **Language** | Java 21 |
| **Framework** | Spring Boot 3.2 (WebFlux, Data R2DBC, Actuator) |
| **Database** | PostgreSQL 16, R2DBC driver |
| **Messaging** | Apache Kafka 3.7 (KRaft), Reactor Kafka |
| **Build** | Gradle 8 (Kotlin DSL) |
| **Tests** | JUnit 5, Mockito, WebTestClient, Reactor Test |
| **Run** | Docker, Docker Compose |

---

## 📁 Project Structure

```
src/main/java/io/github/stanislavkrasilnikov/reactive/
├── config/         # Kafka Sender/Receiver options, R2DBC
├── controller/     # REST endpoints (Mono/Flux)
├── model/          # Order entity (R2DBC, Persistable)
├── repository/     # OrderRepository (ReactiveCrudRepository)
└── service/        # OrderService, OrderEventConsumer
```

---

## 🧪 Tests

```bash
./gradlew test
```

- **OrderControllerTest** — WebFlux slice; mocks `OrderService`; checks create (201), getById (200/404), getAll.
- **OrderServiceTest** — Unit tests; mocks repository and Kafka sender; checks create (id/timestamps/save), findById, findAll.

---

## 📄 License

[MIT](LICENSE) — see [LICENSE](LICENSE) for details.

---

<div align="center">

**Star the repo if you find it useful.**

</div>
