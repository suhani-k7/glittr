# QuickDrop

A quick-commerce app for concert accessories, built to learn system design. Enter a pincode,
see what the nearest store has in stock, order, and follow the order to your door.

Spring Boot 4.2.1, Java 25, PostgreSQL, React, TypeScript and Vite. Design notes are in [docs](docs).

## Before you start
You need Java 25, Node.js, and PostgreSQL running on port 5432 with a user `quickdrop`
(password `quickdrop`) that owns two databases. On a new machine, create them with:
```sh
psql -d postgres -c "CREATE USER quickdrop WITH PASSWORD 'quickdrop'"
psql -d postgres -c "CREATE DATABASE quickdrop OWNER quickdrop"
psql -d postgres -c "CREATE DATABASE quickdrop_test OWNER quickdrop"
```

## Run it
Backend, on http://localhost:8080. It creates the tables and sample data the first time:
```sh
cd backend && ./mvnw spring-boot:run
```
Frontend, in a second terminal, on http://localhost:5173:
```sh
cd frontend && npm install && npm run dev
```

## Demo logins
The password for all of them is `demo1234`.

| Email | Role |
|---|---|
| customer@quickdrop.test | Customer |
| staff@quickdrop.test | Store staff, Sector 14 (122001, 122003) |
| staff2@quickdrop.test | Store staff, Cyber City (122002, 122008, 122010) |
| rider@quickdrop.test | Rider |
| admin@quickdrop.test | Admin (API only, no pages) |

Try it: order as the customer with pincode 122001, pack the order as `staff`, then claim and
deliver it as the rider. Use a private window for the second login, because each browser
remembers one login.

## Demo logins are for development only
- They live in `backend/src/main/resources/db/dev`, which only the `dev` Spring profile loads.
- `./mvnw spring-boot:run` turns `dev` on by itself (a setting in `backend/pom.xml`).
- The packaged jar does **not** turn `dev` on. It has no demo logins and refuses to start unless
  you set `JWT_SECRET` to at least 32 characters.
- If you run `QuickdropApplication` from your IDE, set the active profile to `dev` there.
- Never turn on `dev` on a real server, and don't point a real server at a database that `dev` has used:
  the demo logins are already in it.

To run without `dev` you also need your first admin. Register normally, then run this in the database:
`UPDATE users SET role = 'ADMIN' WHERE email = 'you@example.com';`

## Tests
```sh
cd backend && ./mvnw test
```
This **wipes and refills `quickdrop_test`** every time. Your `quickdrop` database is not touched.
One test class: `./mvnw test -Dtest=CheckoutTests`.

The frontend has no automated tests. `cd frontend && npm run build` checks types and builds it.

## Sample requests
Run these in one terminal, in order. They need only `curl`.
```sh
API=http://localhost:8080/api

# Prints just the token from a login
login() {
  curl -s $API/auth/login -H 'Content-Type: application/json' \
    -d "{\"email\":\"$1@quickdrop.test\",\"password\":\"demo1234\"}" | sed 's/.*"token":"\([^"]*\)".*/\1/'
}
CUSTOMER=$(login customer); STAFF=$(login staff); RIDER=$(login rider); ADMIN=$(login admin)

# Find a store and see its products
curl "$API/stores?pincode=122001"
curl "$API/stores/1/products"

# Place an order: 2 x Silver Star Clips. Run it twice: the second time returns the same order.
curl -i $API/orders -H "Authorization: Bearer $CUSTOMER" -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: try-it-1' \
  -d '{"storeId":1,"pincode":"122001","deliveryAddress":"Flat 1, Sector 14","expectedTotalPaise":29800,"items":[{"productId":1,"quantity":2}]}'

# Move it along. Set ORDER to the id from the response above.
ORDER=1
curl -X POST $API/staff/orders/$ORDER/pack -H "Authorization: Bearer $STAFF"
curl -X POST $API/rider/deliveries/$ORDER/claim -H "Authorization: Bearer $RIDER"
curl -X POST $API/rider/deliveries/$ORDER/pickup -H "Authorization: Bearer $RIDER"
curl -X POST $API/rider/deliveries/$ORDER/deliver -H "Authorization: Bearer $RIDER"

# Add 5 units of product 1 to the staff member's store
curl -X PATCH $API/staff/inventory/1 -H "Authorization: Bearer $STAFF" \
  -H 'Content-Type: application/json' -d '{"change":5}'

# Add a product as an admin, then try to list users as a customer (403)
curl $API/admin/products -H "Authorization: Bearer $ADMIN" -H 'Content-Type: application/json' \
  -d '{"name":"Neon Ear Cuff","description":"Glows under UV light","category":"Ear cuffs","pricePaise":19900}'
curl $API/admin/users -H "Authorization: Bearer $CUSTOMER"
```
The full list is in [docs/04-api.md](docs/04-api.md).
