# QuickDrop: API

Base URL: `http://localhost:8080`. Bodies are JSON. Money is integer paise.
Send the login token as `Authorization: Bearer <token>`. Tokens last 24 hours.

## Endpoints
### Public
| Method and path | What it does |
|---|---|
| POST `/api/auth/register` | Create a customer: `email`, `password` (8 to 72 characters), `fullName`. Returns `token` and `user` |
| POST `/api/auth/login` | `email`, `password`. Returns `token` and `user` |
| GET `/api/stores?pincode=122001` | The store that serves a pincode |
| GET `/api/stores/{storeId}/products` | Active products with this store's `stock` |
| GET `/actuator/health` | Is the app running? |

### Customer
| Method and path | What it does |
|---|---|
| POST `/api/orders` | Place an order (see below) |
| GET `/api/orders` | My orders, newest first |

### Shared order endpoints
| Method and path | Who |
|---|---|
| GET `/api/orders/{id}` | The customer, staff of that store, the assigned rider, or an admin |
| POST `/api/orders/{id}/cancel` | Customer while PLACED; staff of that store or an admin while PLACED or PACKED. Restores stock |

### Store staff (own store only)
| Method and path | What it does |
|---|---|
| GET `/api/staff/orders` | The store's orders, newest first |
| POST `/api/staff/orders/{id}/pack` | PLACED -> PACKED |
| GET `/api/staff/inventory` | Every product with this store's stock |
| PATCH `/api/staff/inventory/{productId}` | Change stock by an amount: `{"change": 5}` or `{"change": -2}` |

### Rider
| Method and path | What it does |
|---|---|
| GET `/api/rider/deliveries/available` | Packed orders nobody has claimed, oldest first |
| GET `/api/rider/deliveries` | My deliveries, newest first |
| POST `/api/rider/deliveries/{orderId}/claim` | Take the order. It stays PACKED |
| POST `/api/rider/deliveries/{orderId}/pickup` | PACKED -> OUT_FOR_DELIVERY |
| POST `/api/rider/deliveries/{orderId}/deliver` | OUT_FOR_DELIVERY -> DELIVERED |

### Admin
| Method and path | What it does |
|---|---|
| GET, POST `/api/admin/users` | List users, or create one with any role. `storeId` is required for STORE_STAFF only |
| GET, POST `/api/admin/products` | List all products, or add one: `name`, `description`, `category`, `pricePaise`, optional `active` |
| PUT `/api/admin/products/{id}` | Replace a product's details. Leaving out `active` makes it active |
| GET, POST `/api/admin/stores` | List stores with their pincodes, or add one: `name`, `address` |
| PUT `/api/admin/stores/{storeId}/pincodes/{pincode}` | Serve a pincode from this store, moving it from any other |
| DELETE `/api/admin/stores/{storeId}/pincodes/{pincode}` | Stop serving a pincode |

## Placing an order
`POST /api/orders` with the header `Idempotency-Key: <any unique text, up to 100 characters>`.
```json
{
  "storeId": 1,
  "pincode": "122001",
  "deliveryAddress": "Flat 1, Sector 14",
  "expectedTotalPaise": 29800,
  "items": [{ "productId": 1, "quantity": 2 }]
}
```
- **201**: a new order was created.
- **200**: this key was already used, so the earlier order is returned. The new body is ignored.
- **409**: not enough stock (the message names the item), the total has changed, a product was
  hidden, or the store doesn't serve the pincode. Nothing is saved.

Response:
```json
{
  "id": 1, "status": "PLACED", "storeId": 1, "riderId": null, "totalPaise": 29800,
  "pincode": "122001", "deliveryAddress": "Flat 1, Sector 14",
  "createdAt": "2026-12-27T09:00:00Z", "updatedAt": "2026-12-27T09:00:00Z",
  "items": [{ "productId": 1, "productName": "Silver Star Clips", "unitPricePaise": 14900, "quantity": 2 }]
}
```

## Errors
Every error has the same shape. `fields` is filled in only when the body fails validation.
```json
{ "status": 400, "message": "Some fields are invalid", "fields": { "email": "must not be blank" } }
```
| Status | Meaning |
|---|---|
| 400 | Invalid input |
| 401 | Not logged in, expired token, or wrong login details |
| 403 | Your role can't do this |
| 404 | It doesn't exist, or it isn't yours |
| 409 | It conflicts with the current state: stock, status, a duplicate, or changed prices |
