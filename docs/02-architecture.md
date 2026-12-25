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
| PostgreSQL | Orders and stock are relational and need transactions and constraints |
| Flyway | Database changes are versioned SQL files, same on every machine |
| JWT | Stateless login: the token proves who the user is on each request |
|