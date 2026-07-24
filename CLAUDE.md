# PayGate Demo – Project Context

Spring Boot payment gateway demo used for showcasing Claude Code + context engineering.
---

## Project Overview

PayGate simulates a simplified payment gateway.

Core capabilities:

- Create payment
- Authorize payment
- Capture payment
- Refund captured payment
- Track payment lifecycle

All payment operations must be traceable and deterministic.

---

## Architecture

Strict layered architecture must always be followed:

Controller → Service → Repository → Database

### Controller

Responsibilities:

- REST endpoints
- request validation
- DTO mapping
- HTTP response handling

Controllers must not contain business logic.

---

### Service

Responsibilities:

- business rules
- transaction boundaries
- payment lifecycle handling

Services are the primary business layer.

Use:

- `@Transactional`
- domain exceptions
- explicit validations

Keep services focused and small.

---

### Repository

Responsibilities:

- persistence only

Use Spring Data JPA.

Repositories must not contain business rules.

---

### Database

Environment:

- H2 in-memory database

Used only for development and testing.

---

## Tech Stack

- Java 21
- Spring Boot 3.x
- Spring Data JPA
- Hibernate
- H2
- Maven
- JUnit 5
- Mockito

---

## Business Rules

Payment lifecycle:

CREATED → AUTHORIZED → CAPTURED → REFUNDED

Failure transitions:

CREATED → FAILED
AUTHORIZED → FAILED

Rules:

- payment starts in CREATED state
- payment failure is in FAILED state
- no FAILED payment can be REFUNDED
- only AUTHORIZED payments can be CAPTURED
- only CAPTURED payments can be REFUNDED
---

## Engineering Constraints

Always:
- use constructor injection
- expose DTOs at API boundaries
- use BigDecimal for money
- keep implementations explicit

Avoid:
- field injection
- exposing JPA entities in controllers
- unnecessary abstraction
- over-engineering

---

## AI Context Guidelines

When implementing features:

1. Read this file first
2. Apply rules from `.claude/rules/`
3. Use business context from `docs/context/`
4. Follow existing package structure
5. Keep solutions readable and production-like

If rules conflict:

Priority:

1. `.claude/rules/`
2. `docs/context/`
3. `CLAUDE.md`

---

## Common Commands

### Build

mvn clean install

### Run

mvn spring-boot:run

### Test

mvn test

### Single test

mvn test -Dtest=PaymentServiceTest

### Package

mvn clean package