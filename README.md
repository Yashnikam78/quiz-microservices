# Quiz Microservices

A quiz application built as a set of independent Spring Boot microservices, using **Netflix Eureka** for service discovery and **OpenFeign** for inter-service communication.

## Architecture

```
                     ┌────────────────────┐
                     │  service-registry   │
                     │   (Eureka Server)   │
                     │     port 8761       │
                     └─────────▲──────────┘
                               │ registers
              ┌────────────────┴────────────────┐
              │                                  │
   ┌──────────▼──────────┐          ┌────────────▼───────────┐
   │  question-service     │◄────────│    quiz-service          │
   │     port 8081         │  Feign  │     port 8090            │
   │  (question bank,       │  call  │  (quiz creation,          │
   │   scoring)             │        │   scoring orchestration)  │
   └──────────┬─────────────┘        └────────────┬──────────────┘
              │                                    │
     ┌────────▼────────┐                  ┌────────▼────────┐
     │   PostgreSQL      │                  │   PostgreSQL      │
     │   (db)             │                  │   (quizdb)         │
     └────────────────────┘                  └────────────────────┘
```

- **service-registry** — a Eureka server that all other services register themselves with, so they can discover and call each other by name instead of hardcoded URLs.
- **question-service** — owns the question bank. Exposes endpoints to add questions, fetch by category, and generate a random set of question IDs for a quiz.
- **quiz-service** — owns quiz creation and scoring. When a quiz is created, it calls `question-service` (via a Feign client, resolved dynamically through Eureka) to pull question IDs and build the quiz.

Each service has its **own PostgreSQL database** — this is intentional and reflects a core microservices principle: services own their data and don't share a database directly.

## Tech Stack

- **JAVA 21**, **Spring Boot 4**
- **Spring Cloud Netflix Eureka** (service discovery)
- **Spring Cloud OpenFeign** (declarative REST client for service-to-service calls)
- **Spring Data JPA** + **Hibernate** (PostgreSQL)
- **Maven**

## API Overview

### question-service (`/question`)

| Method | Endpoint | Description |
|---|---|---|
| GET | `/question/allQuestions` | List all questions |
| GET | `/question/category/{category}` | Get questions by category |
| POST | `/question/add` | Add a new question |
| POST | `/question/generate` | Generate random question IDs for a quiz (used internally by quiz-service) |
| POST | `/question/getQuestions` | Fetch full question details by a list of IDs |
| POST | `/question/getscore` | Score a submitted set of answers |

### quiz-service (`/quiz`)

| Method | Endpoint | Description |
|---|---|---|
| POST | `/quiz/create` | Create a new quiz (calls question-service to select questions) |
| GET | `/quiz/get/{id}` | Get the questions for a quiz |
| POST | `/quiz/submit/{id}` | Submit answers and get the score |

## Running Locally

### Prerequisites

- JAVA 21
- PostgreSQL running locally, with two databases created: `db` (for question-service) and `quizdb` (for quiz-service)
- Maven (or use each service's included `mvnw` wrapper)

### Environment Variables

Each service that connects to PostgreSQL needs:

| Variable | Description |
|---|---|
| `DB_PASSWORD` | Your PostgreSQL password |

Set this in your IDE's Run Configuration (or `export DB_PASSWORD=...` in your terminal) for both `question-service` and `quiz-service` before running.

### Startup Order

Services must be started in this order, since question-service and quiz-service both need the registry available to register themselves on boot:

1. **service-registry** — start first, confirm it's up at [http://localhost:8761](http://localhost:8761)
2. **question-service** — start second
3. **quiz-service** — start third

Once all three are running, refresh `http://localhost:8761` — you should see `QUESTIONSERVICE` and `QUIZSERVICE` both listed under "Instances currently registered with Eureka."

## Notes

This project is under active development. Planned improvements include a shared API Gateway, JWT-based authentication, and a React frontend.
