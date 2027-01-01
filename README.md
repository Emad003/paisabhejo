# PaisaBhejo

**Har Rupaye Ka Poora Hisaab**

A simulated banking system built with Spring Boot microservices, Apache Kafka, Angular and Tailwind CSS.

> This is a learning project, not a licensed bank. It handles no real money. Do not enter real personal or banking details.

## Features

**Customer**
- Register and log in with a self-built image CAPTCHA
- Submit KYC and update the phone number
- View balances and transaction history
- Transfer money and save beneficiaries
- Receive notifications and change the password

**Admin**
- Approve or reject KYC
- Open one savings and one current account per verified customer
- Deposit money
- View the audit of money movements

## Architecture

```mermaid
flowchart LR
    UI[Angular] --> GW[API Gateway]
    GW --> AUTH[auth-service]
    GW --> CUS[customer-service]
    GW --> ACC[account-service]
    GW --> NOT[notification-service]
    GW --> AUD[audit-service]
    ACC -->|KYC check| CUS
    ACC -->|outbox events| K[(Kafka: transfers)]
    K --> NOT
    K --> AUD
```

Services register with Eureka. Each service that stores data has its own MySQL database.

## How a transfer works

1. The gateway checks the JWT and routes the request to `account-service`.
2. The service locks both accounts and checks ownership and balance.
3. In one database transaction, it updates balances, writes a debit and a credit, and saves an outbox event.
4. A scheduled publisher sends the event to the Kafka topic `transfers`.
5. `notification-service` and `audit-service` consume it independently.

## Design decisions

| Problem | Solution |
|---|---|
| A retry could move money twice | Idempotency key on each transfer and deposit |
| Concurrent withdrawals could overdraw | Row locks, taken in a fixed order to avoid deadlocks |
| Kafka could be down after a commit | Transactional outbox |
| An event could arrive twice | Duplicate checks in the consumers |
| Password guessing | BCrypt, CAPTCHA and a 15-minute lock after five wrong passwords |
| Unauthorised access | 15-minute JWTs checked at the gateway and in services, plus role rules |

## Tech stack

- **Backend:** Java 21, Spring Boot 4, Spring Cloud Gateway, Eureka, Spring Security, Spring Data JPA, Flyway
- **Data and messaging:** MySQL 8, Apache Kafka
- **Frontend:** Angular, Tailwind CSS
- **Testing:** JUnit, AssertJ, Spring Boot Test

## Project structure

```
.
├── eureka-server/
├── api-gateway/
├── auth-service/
├── customer-service/
├── account-service/
├── notification-service/
├── audit-service/
└── frontend/
```

## Getting started

### Prerequisites
JDK 21 or later, MySQL 8, Apache Kafka and Node.js 24.15 or later.

### 1. Set environment variables

| Variable | Value |
|---|---|
| `DB_PASSWORD` | Your MySQL `root` password |
| `JWT_SECRET` | A random string of at least 32 characters, the same for all services |

Never commit these values.

### 2. Start MySQL and Kafka
Kafka must listen on `localhost:9092`. The databases are created on first start.

### 3. Start the services
Run this inside each service folder, in the order below. On Windows use `.\mvnw spring-boot:run`.

```bash
./mvnw spring-boot:run
```

| Order | Service | Port |
|---|---|---|
| 1 | eureka-server | 8761 |
| 2 | auth-service | 8081 |
| 3 | customer-service | 8082 |
| 4 | account-service | 8083 |
| 5 | notification-service | 8084 |
| 6 | audit-service | 8085 |
| 7 | api-gateway | 8080 |

### 4. Start the frontend

```bash
cd frontend
npm install
npx ng serve --proxy-config proxy.conf.json
```

Open `http://localhost:4200`.

### 5. Create an admin
Register a user in the app, run this in MySQL, then log in again:

```sql
UPDATE StreamLedger_authDb.users SET role = 'ADMIN' WHERE email = 'your-email@example.com';
```

## API overview

All requests go through `http://localhost:8080`. Endpoints other than register, login and CAPTCHA need a Bearer token.

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/auth/captcha` | Public |
| POST | `/api/auth/register`, `/api/auth/login` | Public |
| PUT | `/api/auth/password` | Logged in |
| GET, POST | `/api/customers/me` | Logged in |
| PUT | `/api/customers/me/phone` | Logged in |
| GET | `/api/customers/admin/pending`, `/admin/verified` | Admin |
| PUT | `/api/customers/admin/{id}/kyc` | Admin |
| GET | `/api/accounts` | Logged in |
| GET | `/api/accounts/{number}/transactions` | Owner |
| POST | `/api/accounts/transfer` | Owner |
| GET, POST | `/api/accounts/beneficiaries` | Logged in |
| DELETE | `/api/accounts/beneficiaries/{id}` | Owner |
| GET, POST | `/api/accounts/admin` | Admin |
| POST | `/api/accounts/deposit` | Admin, Teller |
| GET | `/api/notifications` | Logged in |
| GET | `/api/audit` | Admin |

Transfers and deposits also need an `Idempotency-Key` header containing a UUID.

## Tests

The `account-service` tests use a separate MySQL database:

```bash
cd account-service
./mvnw test
```

## Screenshots

### Landing page
![Landing page](docs/screenshots/landing.png)

### Login
![Login page](docs/screenshots/login.png)

### Customer dashboard
![Customer dashboard](docs/screenshots/dashboard.png)

### Admin
![Admin page](docs/screenshots/admin.png)

## Known limitations

- No refresh tokens, server-side logout or forgot-password flow
- A rejected KYC cannot be resubmitted
- CAPTCHA answers are kept in memory, so only one `auth-service` instance is supported
- No Kafka dead-letter topic
- The audit does not cover logins or KYC decisions

## Roadmap

Refresh tokens, Kafka retries, gateway rate limiting, Docker Compose, CI with GitHub Actions, and later cards, loans and deposits.

## Author

**Md Emad Fazal** · [github.com/emad003](https://github.com/emad003)
