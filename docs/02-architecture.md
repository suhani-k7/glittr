# QuickDrop: Architecture

## Style
Modular monolith: one Spring Boot app, split into modules with clear boundaries.
Chosen over microservices because this is a learning project with one developer,
and splitting later is possible if a module needs to scale on its own.

## System overview
```mermaid
flowchart LR
    U[React frontend] -->|HTTPS + JWT| A[Spring Boot API]
    A --> D[(PostgreSQL)]
    A -.later.-> R[(Redis cache)]
    A -.later.-> Q[[SQS queue]]
```

## Modules
| Module | Responsibility |
|---|---|
| auth | Register, login, JWT tokens, roles |
| catalog | Products, categories, stores, pincode serviceability |
| inventory | Per-store stock, atomic deduction |
| order | Checkout, order creation, status changes |
| delivery | Rider assignment and delivery status |
| common | Shared errors, config, utilities |

Rule: a module talks to another module only through its service, never by
reading its tables or repository directly.

## Layers inside each module
Controller (HTTP in/out) -> Service (business rules, transactions) -> Repository (database).

## Tech choices and why
| Choice | Why |
|---|---|
| Spring Boot 4.2.1, Java 25 | Current versions, with web, security and data support built in |
| PostgreSQL | Orders and stock are relational and need transactions and constraints |
| Flyway | Database changes are versioned SQL files, same on every machine |
| JWT | Stateless login: the token proves who the user is on each request |
| Spring Security (RBAC) | Role-based access: customer, store staff, rider, admin |
| React + TypeScript | Frontend I already know, with type safety |
| Redis (later) | Caching and rate limiting |

## Key flow: placing an order
1. Customer sends `POST /api/orders` with items, store and an idempotency key.
2. Order service checks the key. If it was used before, return the existing order.
3. In one database transaction: deduct stock for each item (atomic update that
   fails if stock is too low), create the order and its items.
4. If any item is out of stock, the whole transaction rolls back.
5. Return the order with status PLACED.

## Key design decisions
- Stock deduction is a single conditional UPDATE, so concurrent buyers cannot oversell.
- Idempotency key stored with the order, unique per user, so retries are safe.
- Order status follows a fixed state machine:
  PLACED -> PACKED -> OUT_FOR_DELIVERY -> DELIVERED, or CANCELLED from PLACED/PACKED.
- Money is integer paise.

## Later
Redis caching, async rider assignment through a queue, AWS deployment.
