# QuickDrop: Build plan

## Done
- [x] 1. Database: Flyway migrations, constraints, entities, seed data
- [x] 2. Auth: register, login, JWT, role-based access
- [x] 3. Catalog: store by pincode, per-store stock, admin endpoints
- [x] 4. Checkout: atomic stock deduction, idempotency keys
- [x] 5. Order lifecycle: status state machine, cancellation, staff and rider endpoints
- [x] 6. Frontend: customer, store staff and rider pages

## Next, in priority order
- [ ] 1. Docker Compose: start PostgreSQL (and later Redis) with one command
- [ ] 2. Testcontainers: tests start their own throwaway PostgreSQL instead of using `quickdrop_test`
- [ ] 3. Redis caching for the catalog: cache products and store lookups, but always check stock in PostgreSQL at checkout
- [ ] 4. Rate limiting on login: slow down password guessing
- [ ] 5. Async rider assignment through a queue: offer packed orders to riders in the background
- [ ] 6. AWS deployment: run without the `dev` profile, with secrets set outside the code
- [ ] 7. k6 load test: measure checkout and catalog under heavy traffic
