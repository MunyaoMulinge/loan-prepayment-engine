# Loan Prepayment Engine

A production-quality Spring Boot API that calculates loan amortization schedules and processes partial prepayments using three distinct business strategies.

## Tech Stack

- Java 17+
- Spring Boot 3.x
- MySQL 8
- Spring Data JPA
- Maven
- JUnit 5 + Mockito

## Prerequisites

1. Java 17 or later installed
2. Maven 3.8+ installed
3. MySQL 8 server running

## Database Setup

1. Create the database manually or let Spring Boot create it:
   ```sql
   CREATE DATABASE IF NOT EXISTS presta_loan_engine
     CHARACTER SET utf8mb4
     COLLATE utf8mb4_unicode_ci;
   ```
2. Update `src/main/resources/application.properties` with your MySQL credentials, or pass them as environment variables:
   ```bash
   export MYSQL_USER=root
   export MYSQL_PASSWORD=yourpassword
   ```
3. The schema is defined in `src/main/resources/schema.sql` and can be run manually or by enabling `spring.sql.init.mode=always`.

## How to Run

### With MySQL (production/default profile)

Ensure MySQL is running and the database/user exist, then:

```bash
mvn clean install
export MYSQL_USER=root
export MYSQL_PASSWORD=yourpassword
mvn spring-boot:run
```

The application starts on port `8080` by default.

### With H2 in-memory (dev profile, no MySQL required)

For quick local testing without MySQL:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

This uses the H2 configuration in `src/main/resources/application-dev.properties`.

## API Documentation (Swagger / OpenAPI)

Once the application is running, the interactive API documentation is available at:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

You can explore and execute all endpoints directly from the browser.

## API Endpoints

### Create a loan

```bash
curl -X POST http://localhost:8080/api/loans \
  -H "Content-Type: application/json" \
  -d '{
    "principalAmount": 1000000,
    "annualInterestRate": 12,
    "tenorMonths": 60,
    "startDate": "2024-01-01"
  }'
```

### Get loan schedule

```bash
curl http://localhost:8080/api/loans/1/schedule
```

### Process prepayment - Reduce EMI

```bash
curl -X POST http://localhost:8080/api/loans/1/prepay \
  -H "Content-Type: application/json" \
  -d '{
    "installmentNumber": 24,
    "prepaymentAmount": 200000,
    "strategy": "REDUCE_EMI"
  }'
```

### Process prepayment - Reduce Tenor

```bash
curl -X POST http://localhost:8080/api/loans/1/prepay \
  -H "Content-Type: application/json" \
  -d '{
    "installmentNumber": 24,
    "prepaymentAmount": 200000,
    "strategy": "REDUCE_TENOR"
  }'
```

### Process prepayment - Advance Installments

```bash
curl -X POST http://localhost:8080/api/loans/1/prepay \
  -H "Content-Type: application/json" \
  -d '{
    "installmentNumber": 24,
    "prepaymentAmount": 200000,
    "strategy": "ADVANCE_INSTALLMENTS"
  }'
```

### Get transaction history

```bash
curl http://localhost:8080/api/loans/1/transactions
```

## How to Run Tests

```bash
mvn test
```

Integration tests use an H2 in-memory database with the `test` profile.

## Architecture Overview

The application follows a clean layered architecture:

- **Controller layer** (`com.presta.loanengine.controller`) exposes REST endpoints.
- **Service layer** (`com.presta.loanengine.service`) orchestrates business operations.
- **Domain layer** (`com.presta.loanengine.domain`) contains JPA entities.
- **Repository layer** (`com.presta.loanengine.repository`) uses Spring Data JPA.
- **Strategy layer** (`com.presta.loanengine.service.strategy`) implements the Strategy design pattern.

### Why the Strategy Pattern?

Each prepayment option (Reduce EMI, Reduce Tenor, Advance Installments) has a different effect on the amortization schedule. The Strategy pattern encapsulates each algorithm in its own class, selected at runtime via `PrepaymentStrategyFactory`. This keeps the service layer free of large `if-else` blocks and makes it easy to add new strategies later.

## Financial Precision

All monetary calculations use `java.math.BigDecimal` with `RoundingMode.HALF_EVEN`. No `double` or `float` is used for money. Intermediate calculations use a scale of 10, and final monetary values are scaled to 2 decimal places.

## License

This project is provided as a technical assessment submission.
