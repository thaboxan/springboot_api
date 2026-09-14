# Enviro365 Investments Withdrawal Notice Management System

This is a full-stack solution for automating withdrawal notices at Enviro365 Investments.
Investors can view their portfolio, submit withdrawal notices against a product's balance,
view their withdrawal history, and download a CSV statement. The application enforces the
business rules described in the assessment brief.

## Tech Stack

| Layer     | Technology                                              |
|-----------|----------------------------------------------------------|
| Backend   | Java 25, Spring Boot 3.5 (Web, Data JPA, Validation), H2 |
| Frontend  | React 19 (Vite), Axios                                    |
| Testing   | JUnit 5, Mockito, AssertJ                                 |
| Package   | `com.enviro.assessment.junior.thabo`                       |

## Project Structure

```
SPRING/
├── backend/    Spring Boot REST API (Maven project)
└── frontend/   React (Vite) single-page application
```

## Getting Started

### Prerequisites

- JDK 25
- Maven 3.9+ (or use the included wrapper if present)
- Node.js 18+ and npm

### 1. Run the backend

```powershell
cd backend
mvn spring-boot:run
```

The API starts on `http://localhost:8080`. An in-memory H2 database is created on
startup and pre-populated with 3 investors and 5 products (see
[data.sql](backend/src/main/resources/data.sql)). The H2 console is available at
`http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:enviro365db`, user `sa`,
no password).

### 2. Run the frontend

```powershell
cd frontend
npm install
npm run dev
```

The app starts on `http://localhost:5173` and talks to the backend at
`http://localhost:8080/api` (see [src/api/api.js](frontend/src/api/api.js)).

### 3. Run backend tests

```powershell
cd backend
mvn test
```

## Business Rules Implemented

All rules are enforced **server-side** in `WithdrawalService` (single source of truth)
and mirrored client-side in `WithdrawalForm` for instant user feedback:

1. **Retirement age rule:** Withdrawals from a retirement product (Retirement Annuity,
   Preservation Fund) are only allowed if the investor's age is greater than 65.
2. **Balance rule:** A withdrawal may not exceed the product's current balance.
3. **90% cap rule:** A withdrawal may not exceed 90% of the product's current balance.
4. **Error handling:** Every rule violation raises a typed exception
   (`BusinessRuleViolationException` / `ResourceNotFoundException`) that is converted
   into a structured JSON error response by a global exception handler, and surfaced to
   the user in the UI.

## API Documentation

Base URL: `http://localhost:8080/api`

| Method | Path                                | Description                                          |
|--------|-------------------------------------|-------------------------------------------------------|
| GET    | `/api`                              | List the available API endpoints                     |
| GET    | `/investors`                        | List all investors                                    |
| GET    | `/investors/{id}/portfolio`         | Get an investor's details + product portfolio         |
| POST   | `/withdrawals`                      | Create a withdrawal notice (validates business rules) |
| GET    | `/withdrawals`                      | List withdrawals, filterable (see below)               |
| GET    | `/reports/withdrawals/csv`          | Download withdrawal statement as CSV, filterable        |

### `GET /withdrawals` and `GET /reports/withdrawals/csv` query filters

All filters are optional and can be combined:

- `investorId` (long)
- `productId` (long)
- `status` (`APPROVED` / `REJECTED`)
- `from` (ISO date-time, e.g. `2026-01-01T00:00:00`)
- `to` (ISO date-time)

### `POST /withdrawals` request body

```json
{
  "productId": 1,
  "amount": 50000.00,
  "notes": "optional note"
}
```

### Example success response (201 Created)

```json
{
  "id": 1,
  "investorId": 1,
   "investorName": "Jomo Sono",
  "productId": 1,
  "productName": "Retirement Annuity Fund",
  "amount": 50000.00,
  "balanceBefore": 750000.00,
  "balanceAfter": 700000.00,
  "status": "APPROVED",
  "requestDate": "2026-09-07T19:58:14.462868",
  "notes": "test withdrawal"
}
```

### Example error response (400 Bad Request)

```json
{
  "timestamp": "2026-09-07T19:59:05.838970",
  "status": 400,
  "error": "Bad Request",
  "message": "Retirement withdrawals are only allowed for investors older than 65. Investor age is 34.",
  "path": "/api/withdrawals",
  "fieldErrors": null,
  "details": null
}
```

## Advanced Requirements Implemented

The assessment required at least three advanced requirements. This solution implements:

1. **Input validation:** `WithdrawalRequestDto` uses Jakarta Bean Validation
   (`@NotNull`, `@DecimalMin`) enforced via `@Valid` in the controller.
2. **Unit tests:** `WithdrawalServiceTest` and `PortfolioServiceTest` cover all
   business rules (success path, age rule, balance rule, 90% rule, not-found) using
   JUnit 5 + Mockito.
3. **UI validation:** `WithdrawalForm` validates product selection, amount, the
   retirement age rule, the balance rule, and the 90% rule client-side before calling
   the API, and displays both client and server validation errors.

## Seed Data

| Investor       | Age | Product                    | Type                | Balance     |
|----------------|-----|----------------------------|---------------------|-------------|
| Jomo Sono      | 71  | Retirement Annuity Fund    | RETIREMENT_ANNUITY  | 750,000.00  |
| Jomo Sono      | 71  | Flexible Unit Trust        | UNIT_TRUST          | 250,000.00  |
| Percy Tau      | 34  | Preservation Fund          | PRESERVATION_FUND   | 180,000.00  |
| Percy Tau      | 34  | Tax Free Savings Account   | TAX_FREE_SAVINGS    | 36,000.00   |
| Pitso Mosimane | 62  | Retirement Annuity Fund    | RETIREMENT_ANNUITY  | 920,000.00  |

This data covers each business rule. Jomo Sono can withdraw from retirement products
because he is older than 65. Percy Tau and Pitso Mosimane are blocked from retirement
products because they do not meet the age requirement. All three investors can still
withdraw from eligible non-retirement products within the balance and 90% limits.

## Screenshots

Run both the backend and frontend as described above, open `http://localhost:5173`,
and select an investor to see:

![Percy Tau selected in the investor selector](PercyT.png)
![Product portfolio dashboard](products.png)
![Withdrawal notice form](SubmitWithdrawal.png)

- **Portfolio dashboard:** Investor details and a table of their products and balances.
- **Withdrawal form:** Product, amount, and notes inputs with inline validation errors.
- **Withdrawal history:** A table of past withdrawals with a "Download CSV" button.
