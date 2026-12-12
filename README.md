# 🧠 sa-backend — Sentiment Analysis Microservice


![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)
![Flyway](https://img.shields.io/badge/Flyway-migrations-red)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-3-ff6600)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED)

---

## 1. Overview

**sa-backend** is a backend microservice that lets a customer submit a text feedback **in one single request**. In that same call, the customer is registered and the text is classified as **POSITIF** or **NEGATIF**.

Analysis strategy:

1. **Primary**: an external sentiment-analysis API.
2. **Fallback**: if the external API is unavailable (timeout, error, circuit open), the service uses its **own word-based analyzer** — the user never sees a failure.

## 2. Key Features

- **One-click submission**: register the customer + store the feedback + analyze, in a single `POST`.
- **Resilient analysis**: external API with timeout, retry and circuit breaker, then automatic internal fallback.
- **Own analyzer**: lexicon-based scoring with negation handling (e.g. *"not good"* → negative).
- **Event-driven**: a `feedback.analyzed` event is published to RabbitMQ after each analysis.
- **Versioned database** via Flyway; **one-command startup** via Docker Compose.

## 3. Architecture

```mermaid
flowchart LR
    C[Client] -->|POST /api/sentiment| API[sa-backend REST API]
    API --> S[FeedbackService]
    S -->|1. upsert| DB[(PostgreSQL)]
    S -->|2. analyze| F{SentimentAnalyzer}
    F -->|primary| EXT[External Sentiment API]
    F -.->|fallback| INT[Internal Lexicon Analyzer]
    S -->|3. save result| DB
    S -->|4. publish event| MQ[[RabbitMQ]]
    MQ --> L[Event Listener / Stats]
```

**Request flow**

1. Client sends name, email and text.
2. Customer is created (or reused if the email already exists).
3. Text is analyzed (external API → internal fallback).
4. Feedback + sentiment are persisted.
5. Event is published to RabbitMQ; response is returned to the client.

## 4. Tech Stack

| Layer | Technology                                               |
|---|----------------------------------------------------------|
| Language / Framework | Java 21, Spring Boot 3 (Web, Data JPA, Validation, AMQP) |
| Database | PostgreSQL 16                                            |
| Migrations | Flyway                                                   |
| Messaging | RabbitMQ                                                 |
| Resilience | Resilience4j (timeout, retry, circuit breaker)           |
| Docs | springdoc-openapi (Swagger UI)(TBA)                      |
| Tests | JUnit 5, Mockito, Testcontainers (TBA)                        |
| Packaging | Maven, Docker, Docker Compose                            |

## 5. API

Base path: `/api`

| Method | Endpoint                                  | Description                                               |
|---|-------------------------------------------|-----------------------------------------------------------|
| `POST` | `/sentiment`                              | Register customer + submit and analyze sentiment          |
| `GET` | `/sentiment`                              | Get List of sentiments                                    |
| `GET` | `/api/client`                        | Get List of clients|


## 6. Getting Started

**Prerequisites**: Docker + Docker Compose (Java 21 & Maven only for local development).

```bash
git clone <repository-url> && cd sa-backend
cp .env.example .env
docker compose up --build
```

| Service | URL                                        |
|---|--------------------------------------------|
| API | http://localhost:8080                      |
| Swagger UI | http://localhost:8080/swagger-ui.html N/A  |
| RabbitMQ console | http://localhost:15672 (`guest` / `guest`) |
| PostgreSQL | `localhost:5432`                           |

**Configuration (`.env`)**

## 9. Project Structure

```
sa-backend/
├── docker-compose.yml
├── pom.xml
└── src/
    ├── main/java/.../sa
    │   ├── config/
    │   ├── controller/          # controllers, DTOs, exception handler
    │   ├── dto/ 
    │   ├── entities/       # entities, 
    │   ├── enums/ 
    │   └── repository/
    │   ├── security/
    │   ├── service/      # business logic  ExternalAnalyzer, InternalAnalyzer, strategy, RabbitMQ publisher / listener
    ├── main/resources/   # application.yml or application.properties, db/migration, lexicon
    └── test/             # unit + integration tests
```


## 12. Author

**Omar Sene** — Junior Developer — <omar90.sene@gmail.com>

---