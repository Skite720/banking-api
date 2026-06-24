# Banking Transaction Simulator API

A backend REST API built with **Java** and **Spring Boot** that simulates core banking operations including account management, deposits, withdrawals, transfers, and transaction history. Secured with HTTP Basic Authentication and validated with a full **JUnit 5** test suite.

## Features

- Create and manage bank accounts
- Deposit and withdraw funds with validation
- Transfer funds between accounts (atomic operation)
- View full transaction history per account
- HTTP Basic Auth protecting all endpoints
- Clean error responses with meaningful status codes
- In-memory data store (no database required)

## Tech Stack

- Java 17
- Spring Boot 3.2
- Spring Security (Basic Auth)
- JUnit 5
- Maven

## Getting Started

### Prerequisites
- Java 17+
- Maven (or use the included `mvnw` wrapper)

### Run the application

```bash
git clone https://github.com/ritviksethi/banking-api.git
cd banking-api
./mvnw spring-boot:run
```

The server starts at `http://localhost:8080`

### Run the tests

```bash
./mvnw test
```

## API Reference

All endpoints require Basic Auth: **username:** `admin` **password:** `password`

---

### Create Account
```
POST /api/accounts
```
```json
{ "ownerName": "John Doe", "initialBalance": 500.00 }
```

---

### Get All Accounts
```
GET /api/accounts
```

---

### Get Account by ID
```
GET /api/accounts/{id}
```

---

### Deposit
```
POST /api/accounts/{id}/deposit
```
```json
{ "amount": 200.00 }
```

---

### Withdraw
```
POST /api/accounts/{id}/withdraw
```
```json
{ "amount": 100.00 }
```

---

### Transfer Between Accounts
```
POST /api/accounts/transfer
```
```json
{ "fromId": "account-id-1", "toId": "account-id-2", "amount": 150.00 }
```

---

### Transaction History
```
GET /api/accounts/{id}/transactions
```

## Error Handling

| Scenario | HTTP Status |
|---|---|
| Account not found | 404 Not Found |
| Invalid input (negative amount, blank name) | 400 Bad Request |
| Insufficient funds | 422 Unprocessable Entity |
| Unexpected server error | 500 Internal Server Error |

## Project Structure

```
src/
├── main/java/com/ritvik/banking/
│   ├── BankingApiApplication.java   # Entry point
│   ├── config/SecurityConfig.java   # Basic auth setup
│   ├── controller/AccountController.java  # REST endpoints
│   ├── service/AccountService.java  # Business logic
│   ├── repository/AccountRepository.java  # In-memory store
│   ├── model/
│   │   ├── Account.java
│   │   ├── Transaction.java
│   │   └── TransactionType.java
│   └── exception/
│       ├── AccountNotFoundException.java
│       └── GlobalExceptionHandler.java
└── test/java/com/ritvik/banking/
    └── service/AccountServiceTest.java  # 14 JUnit tests
```
