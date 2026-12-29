# Loan Simulator API

REST API built with Java 17 and Spring Boot that simulates fixed-payment loans and manages loan applications through their approval flow.

## Features

- Loan simulation with a full amortization schedule (fixed monthly payment, French method), using `BigDecimal` for money
- Loan applications with CRUD-style endpoints and filtering by status
- Business rule: only `PENDING` applications can be approved or rejected
- Input validation with Jakarta Bean Validation
- Centralized error handling with `@RestControllerAdvice` (400, 404, 409 as JSON)
- Layered design: controller, service, repository, DTOs
- Unit tests (JUnit 5) and integration tests (MockMvc)

## Tech stack

Java 17 · Spring Boot 3 · Spring Web · Spring Data JPA · H2 · Jakarta Validation · JUnit 5 · Maven

## Run it

```bash
mvn spring-boot:run
```

The API starts at `http://localhost:8080`. The H2 console is at `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:loansdb`, user `sa`, no password).

Run the tests:

```bash
mvn test
```

## Endpoints

| Method | Path | Description |
|---|---|---|
| POST | `/api/loans/simulate` | Returns monthly payment, total interest and the amortization schedule |
| POST | `/api/loans` | Creates a loan application (status `PENDING`) |
| GET | `/api/loans?status=PENDING` | Lists applications, optionally filtered by status |
| GET | `/api/loans/{id}` | Gets one application |
| PATCH | `/api/loans/{id}/status` | Approves or rejects a pending application |

## Examples

Simulate a loan:

```bash
curl -X POST http://localhost:8080/api/loans/simulate \
  -H "Content-Type: application/json" \
  -d '{"amount": 10000, "annualRate": 12, "termMonths": 12}'
```

Create an application:

```bash
curl -X POST http://localhost:8080/api/loans \
  -H "Content-Type: application/json" \
  -d '{"customerName": "Ana Torres", "loan": {"amount": 10000, "annualRate": 12, "termMonths": 12}}'
```

Approve it:

```bash
curl -X PATCH http://localhost:8080/api/loans/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "APPROVED"}'
```

Validation error example (`400 Bad Request`):

```json
{
  "timestamp": "2026-12-29T14:30:00",
  "status": 400,
  "error": "Validation failed",
  "fields": {
    "amount": "amount must be at least 1000",
    "termMonths": "termMonths must be at least 1"
  }
}
```

## Project structure

```
src/main/java/com/omarlopgem/loansimulator
├── controller   REST endpoints
├── service      business rules and amortization math
├── repository   Spring Data JPA repository
├── model        JPA entity and status enum
├── dto          request and response records
└── exception    custom exceptions and global handler
```
