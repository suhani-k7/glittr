# Glittr: Database

PostgreSQL. The schema lives in Flyway migrations and Hibernate only validates it.

| Migration | Location | Loaded |
|---|---|---|
| V1: tables | `backend/src/main/resources/db/migration` | Always |
| V2: stores, pincodes, products, stock | `backend/src/main/resources/db/migration` | Always |
| V3: demo logins | `backend/src/main/resources/db/dev` | Only with the `dev` profile |
| V4: demo logins move to `@glittr.test` | `backend/src/main/resources/db/dev` | Only with the `dev` profile |
| V5: stores renamed to Glittr | `backend/src/main/resources/db/migration` | Always |

The next migration must be **V6** or higher, in `db/migration`.

## Tables
```mermaid
erDiagram
    store ||--o{ store_pincode : serves
    store ||--o{ inventory : stocks
    product ||--o{ inventory : "stocked as"
    store |o--o{ users : employs
    users ||--o{ orders : places
    users |o--o{ orders : delivers
    store ||--o{ orders : fulfils
    orders ||--|{ order_item : contains
    product ||--o{ order_item : "sold as"
```

| Table | Columns |
|---|---|
| store | id, name, address, created_at |
| store_pincode | pincode (primary key), store_id |
| users | id, email, password_hash, full_name, role, store_id, created_at |
| product | id, name, description, category, price_paise, active, created_at |
| inventory | id, store_id, product_id, quantity |
| orders | id, customer_id, store_id, rider_id, status, total_paise, pincode, delivery_address, idempotency_key, created_at, updated_at |
| order_item | id, order_id, product_id, product_name, unit_price_paise, quantity |

## Rules the database enforces
- `inventory.quantity >= 0`, with one row per store and product.
- `orders (customer_id, idempotency_key)` is unique.
- A pincode belongs to one store, because it is the primary key.
- Emails are unique and lowercase.
- Store staff must have a `store_id`. No other role may have one.
- An order that is out for delivery or delivered must have a rider.
- Prices and totals are above zero, in integer paise (`BIGINT`).
- `role` and `status` only accept the known values.

## Design notes
- `order_item` copies the product's name and price, so later edits don't change old orders.
- Products are hidden with `active = false`, not deleted, because old orders refer to them.
- Stock, order status and rider claims change only through conditional `UPDATE` statements.
  The number of rows changed (1 or 0) says whether it worked.
