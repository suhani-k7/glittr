# QuickDrop: Requirements

## Goal
A quick-commerce app for concert and rave accessories (star clips, ear cuffs,
face gems, glitter). Customers enter a pincode, see what the nearest store has
in stock, and order for fast delivery.
This is a learning project, so correctness and clean design matter more than scale.

## Users and roles
| Role | Can do |
|---|---|
| CUSTOMER | Browse, add to cart, place and track orders |
| STORE_STAFF | See incoming orders for their store, update stock, mark orders packed |
| RIDER | See assigned deliveries, mark picked up and delivered |
| ADMIN | Manage products, stores, pincodes and users |

## MVP features (functional)
1. Sign up and log in with email and password.
2. Enter a pincode and find the store that serves it.
3. Browse products and see per-store stock.
4. Add items to a cart and check out.
5. Place an order. Payment is simulated ("Pay now" always succeeds).
6. Track order status: PLACED, PACKED, OUT_FOR_DELIVERY, DELIVERED, plus CANCELLED.
7. Store staff dashboard: view orders and update stock.
8. Rider view: see and update assigned deliveries.
9. Admin: add products and stores, and set which pincodes a store serves.

## Non-functional requirements
- Stock must never go below zero. Two people cannot buy the last item.
- Placing the same order twice (double click, retry) creates only one order.
- Actions are limited by role. A customer cannot reach admin features.
- Money is stored as integer paise.
- Prices and stock shown to a customer must be consistent with what checkout uses.

## Out of scope for now
Real payments, live rider GPS tracking, push notifications, recommendations,
reviews, coupons, multi-city expansion, mobile apps.

## Later (stretch goals)
Caching with Redis, async events (SQS), a MongoDB product-details store,
AWS deployment, load testing with k6.