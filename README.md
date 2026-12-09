# ProcureFlow — Procurement & Vendor Management Platform

ProcureFlow is a full-stack procurement workflow application built with React, Java 21, Spring Boot, Spring Security/JWT, Spring Data JPA and MySQL. It includes vendor administration, purchase requests and approvals, departmental budgets, quotation comparison, purchase orders, dashboard metrics and an audit trail.

> This repository is a development/portfolio project. Before production use, configure production secrets, HTTPS, database migrations, backups, monitoring, rate limiting and a formal approval policy.

## Features

- JWT login and employee registration; seeded demo roles (Admin, Manager, Finance, Procurement, Employee).
- Role-protected vendor, budget, approval, quotation, purchase-order and audit operations.
- Vendor directory with create, edit, delete, search and category/status filters.
- Purchase requests with department, priority, quantity, estimated value and review decisions.
- Annual department budgets with allocated, committed and available amounts. Approvals reserve available budget transactionally with a database row lock.
- Vendor quotations ranked by amount, with delivery terms and purchase-order creation from an approved request.
- Purchase-order lifecycle tracking: Issued, Acknowledged, Partially Received, Received, Cancelled.
- Dashboard metrics, budget utilization and recent purchase orders.
- Audit events for budget updates, request decisions, quotation submissions and purchase-order changes.
- Swagger UI at `/swagger-ui/index.html`.

## Requirements

- Java 21
- Node.js 20 or later and npm
- Docker Desktop (for MySQL) OR a local MySQL 8 database
- IntelliJ IDEA (recommended)

## Run locally (recommended for your existing Windows setup)

### 1. Start MySQL

From the project root:

```bash
docker compose up -d db
```

The database is exposed on `127.0.0.1:3307`, database `procureflow`, username `procureflow`, password `procureflow_dev_password`.

If you already have the `procureflow-db` container running on port 3307 from the earlier starter, you do not need to start another database container. Keep using that existing container.

### 2. Start the Spring Boot backend

Open `backend` as a Maven project in IntelliJ and run `com.procureflow.ProcureFlowApplication`.

Or from a terminal in `backend`:

```bash
mvn spring-boot:run
```

Backend: `http://localhost:8080`

Swagger: `http://localhost:8080/swagger-ui/index.html`

### 3. Start the React frontend

Open a second terminal in `frontend`:

```bash
npm install
npm run dev
```

Frontend: `http://localhost:5173`

## Demo accounts

All seeded accounts use the development password `Demo@12345`.

| Role | Email |
|---|---|
| Admin | admin@procureflow.com |
| Manager | manager@procureflow.com |
| Finance | finance@procureflow.com |
| Procurement | procurement@procureflow.com |
| Employee | employee@procureflow.com |

New registrations are assigned the Employee role. Do not use the seeded password or development JWT secret in a deployed environment.

## Suggested end-to-end demo flow

1. Sign in as Admin or Procurement and add active vendors.
2. Create a department budget as Finance or Admin (for example, Engineering, current fiscal year, ₹500,000).
3. Submit a purchase request for Engineering as an employee or Admin.
4. Approve it as Manager, Finance, Procurement or Admin. Approval is blocked if the department has no budget or insufficient available funds.
5. Open Quotations, select the approved request, and add competing vendor quotations.
6. Create a purchase order from a quotation.
7. Update the order lifecycle from Issued through Acknowledged / Partially Received / Received.
8. Review dashboard metrics and the audit trail as Admin or Finance.

## API overview

- `POST /api/auth/register`, `POST /api/auth/login`
- `/api/vendors` — vendor CRUD
- `/api/requests` — request list/create; `PATCH /api/requests/{id}/decision?decision=APPROVED|REJECTED`
- `/api/budgets` — annual department budget allocations
- `/api/requests/{requestId}/quotes` — quote list/create
- `/api/purchase-orders` — list/create; `PATCH /api/purchase-orders/{id}/status`
- `/api/dashboard` — summary metrics
- `/api/audit-logs` — latest audit events (Admin/Finance)

## Configuration

Backend environment variables:

- `DB_URL` (default `jdbc:mysql://localhost:3307/procureflow?...`)
- `DB_USERNAME` (default `procureflow`)
- `DB_PASSWORD` (default `procureflow_dev_password`)
- `JWT_SECRET` (development default only; replace with a long random secret)
- `app.jwt.expiration-ms` (default 24 hours)

Frontend API base URL can be overridden with `VITE_API_URL` (default `http://localhost:8080/api`).

## Notes

- Hibernate uses `ddl-auto=update` for local development. Use Flyway or Liquibase migrations before production.
- Budget reservation is atomic for concurrent approvals in the same department/year. This starter does not yet implement budget release on cancelled requests or final invoice reconciliation.
- Purchase orders are currently one per approved purchase request. Multi-stage approval chains, attachments, supplier onboarding/KYC, notifications and invoice matching are future extensions.
