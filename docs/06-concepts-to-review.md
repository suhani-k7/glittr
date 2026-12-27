# QuickDrop: Concepts to review

Concepts used in the code and where to find them.

## Architecture
| Concept | Where |
|---|---|
| Modular monolith | `docs/02-architecture.md`<br>`backend/src/main/java/com/quickdrop/quickdrop/` |
| Controller, service and repository layers | `backend/src/main/java/com/quickdrop/quickdrop/order/OrderController.java`<br>`backend/src/main/java/com/quickdrop/quickdrop/order/OrderService.java`<br>`backend/src/main/java/com/quickdrop/quickdrop/order/OrderRepository.java` |
| Modules talking only through services | `backend/src/main/java/com/quickdrop/quickdrop/delivery/DeliveryService.java`<br>`backend/src/main/java/com/quickdrop/quickdrop/order/CheckoutService.java` |
| One-way module dependencies | `backend/src/main/java/com/quickdrop/quickdrop/inventory/StoreProductController.java` |
| Dependency injection | `backend/src/main/java/com/quickdrop/quickdrop/order/CheckoutService.java` |
| REST endpoints and HTTP status codes | `docs/04-api.md`<br>`backend/src/main/java/com/quickdrop/quickdrop/order/OrderController.java` |
| DTOs (Java records) | `backend/src/main/java/com/quickdrop/quickdrop/order/PlaceOrderRequest.java`<br>`backend/src/main/java/com/quickdrop/quickdrop/order/OrderResponse.java` |
| Spring profiles | `backend/src/main/resources/application.yml`<br>`backend/src/main/resources/application-dev.yml`<br>`backend/pom.xml` |
| Secrets from environment variables | `backend/src/main/resources/application.yml`<br>`backend/src/main/java/com/quickdrop/quickdrop/auth/JwtProperties.java` |

## Database
| Concept | Where |
|---|---|
| Schema migrations (Flyway) | `backend/src/main/resources/db/migration/V1__create_tables.sql`<br>`backend/src/main/resources/db/migration/V2__seed_catalog.sql`<br>`backend/src/main/resources/db/dev/V3__seed_demo_users.sql` |
| Primary keys, foreign keys, unique and check constraints | `backend/src/main/resources/db/migration/V1__create_tables.sql` |
| Indexes | `backend/src/main/resources/db/migration/V1__create_tables.sql` |
| JPA entities | `backend/src/main/java/com/quickdrop/quickdrop/order/Order.java`<br>`backend/src/main/java/com/quickdrop/quickdrop/catalog/Product.java` |
| Spring Data repositories | `backend/src/main/java/com/quickdrop/quickdrop/catalog/ProductRepository.java` |
| N+1 queries and entity graphs | `backend/src/main/java/com/quickdrop/quickdrop/order/OrderRepository.java` |
| Dirty checking | `backend/src/main/java/com/quickdrop/quickdrop/catalog/ProductService.java` |
| Money as integer paise | `backend/src/main/resources/db/migration/V1__create_tables.sql`<br>`frontend/src/format.ts` |
| Price snapshot on order items | `backend/src/main/java/com/quickdrop/quickdrop/order/OrderItem.java` |
| Soft delete (active flag) | `backend/src/main/java/com/quickdrop/quickdrop/catalog/Product.java` |

## Correctness under concurrency
| Concept | Where |
|---|---|
| Transactions and rollback | `backend/src/main/java/com/quickdrop/quickdrop/order/CheckoutService.java`<br>`backend/src/main/java/com/quickdrop/quickdrop/order/OrderService.java` |
| Transaction propagation (MANDATORY) | `backend/src/main/java/com/quickdrop/quickdrop/inventory/InventoryService.java` |
| Atomic conditional UPDATE | `backend/src/main/java/com/quickdrop/quickdrop/inventory/InventoryRepository.java`<br>`backend/src/main/java/com/quickdrop/quickdrop/order/OrderRepository.java` |
| Race conditions | `backend/src/test/java/com/quickdrop/quickdrop/order/CheckoutTests.java`<br>`backend/src/test/java/com/quickdrop/quickdrop/order/OrderLifecycleTests.java` |
| Row locks and deadlock avoidance (lock ordering) | `backend/src/main/java/com/quickdrop/quickdrop/order/CheckoutService.java` |
| Idempotency keys | `backend/src/main/java/com/quickdrop/quickdrop/order/CheckoutService.java`<br>`frontend/src/cart.tsx` |
| State machine | `backend/src/main/java/com/quickdrop/quickdrop/order/OrderStatus.java` |
| Changes instead of absolute values (stock updates) | `backend/src/main/java/com/quickdrop/quickdrop/inventory/ChangeStockRequest.java` |
| Insert if missing (ON CONFLICT DO NOTHING) | `backend/src/main/java/com/quickdrop/quickdrop/inventory/InventoryRepository.java` |

## Security
| Concept | Where |
|---|---|
| Password hashing (BCrypt) | `backend/src/main/java/com/quickdrop/quickdrop/auth/SecurityConfig.java`<br>`backend/src/main/java/com/quickdrop/quickdrop/auth/AuthService.java` |
| JWT: creating tokens | `backend/src/main/java/com/quickdrop/quickdrop/auth/TokenService.java` |
| JWT: checking tokens | `backend/src/main/java/com/quickdrop/quickdrop/auth/SecurityConfig.java` |
| Reading the user from the token | `backend/src/main/java/com/quickdrop/quickdrop/common/CurrentUser.java` |
| Stateless sessions and CSRF | `backend/src/main/java/com/quickdrop/quickdrop/auth/SecurityConfig.java` |
| Role-based access control | `backend/src/main/java/com/quickdrop/quickdrop/auth/SecurityConfig.java` |
| Ownership checks | `backend/src/main/java/com/quickdrop/quickdrop/order/OrderService.java` |
| 401 vs 403 vs 404 | `backend/src/main/java/com/quickdrop/quickdrop/common/GlobalExceptionHandler.java`<br>`backend/src/main/java/com/quickdrop/quickdrop/order/OrderService.java` |
| Preventing account enumeration at login | `backend/src/main/java/com/quickdrop/quickdrop/auth/AuthService.java` |
| Never trusting prices from the client | `backend/src/main/java/com/quickdrop/quickdrop/order/PlaceOrderRequest.java`<br>`backend/src/main/java/com/quickdrop/quickdrop/order/CheckoutService.java` |

## Validation and errors
| Concept | Where |
|---|---|
| Bean validation | `backend/src/main/java/com/quickdrop/quickdrop/auth/RegisterRequest.java` |
| Custom validation annotation | `backend/src/main/java/com/quickdrop/quickdrop/catalog/ValidPincode.java` |
| Central exception handling | `backend/src/main/java/com/quickdrop/quickdrop/common/GlobalExceptionHandler.java`<br>`backend/src/main/java/com/quickdrop/quickdrop/common/ApiException.java` |
| Consistent error format | `backend/src/main/java/com/quickdrop/quickdrop/common/ApiError.java` |

## Testing
| Concept | Where |
|---|---|
| Integration tests on a real database | `backend/src/test/java/com/quickdrop/quickdrop/support/IntegrationTest.java`<br>`backend/src/test/java/com/quickdrop/quickdrop/support/CleanDatabaseConfig.java` |
| Concurrency tests and virtual threads | `backend/src/test/java/com/quickdrop/quickdrop/support/OrderTestBase.java`<br>`backend/src/test/java/com/quickdrop/quickdrop/order/CheckoutTests.java` |
| Unit test | `backend/src/test/java/com/quickdrop/quickdrop/order/OrderStatusTests.java` |

## Frontend
| Concept | Where |
|---|---|
| Components and routing | `frontend/src/App.tsx` |
| Protected routes | `frontend/src/App.tsx` |
| Context for shared state | `frontend/src/auth.tsx`<br>`frontend/src/cart.tsx` |
| Custom hooks | `frontend/src/useLoad.ts`<br>`frontend/src/useAction.ts` |
| Typed API client | `frontend/src/api.ts` |
| Polling | `frontend/src/useLoad.ts`<br>`frontend/src/pages/OrderPage.tsx` |
| Ignoring out-of-date responses | `frontend/src/useLoad.ts` |
| localStorage | `frontend/src/storage.ts`<br>`frontend/src/auth.tsx` |
| Dev proxy and CORS | `frontend/vite.config.ts` |
