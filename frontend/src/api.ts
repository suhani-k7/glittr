export type Role = 'CUSTOMER' | 'STORE_STAFF' | 'RIDER' | 'ADMIN';
export type OrderStatus = 'PLACED' | 'PACKED' | 'OUT_FOR_DELIVERY' | 'DELIVERED' | 'CANCELLED';

export interface User {
  id: number;
  email: string;
  fullName: string;
  role: Role;
  storeId: number | null;
}

export interface Session {
  token: string;
  user: User;
}

export interface Store {
  id: number;
  name: string;
  address: string;
}

export interface Product {
  id: number;
  name: string;
  description: string;
  category: string;
  pricePaise: number;
  active: boolean;
  stock: number;
}

export interface Order {
  id: number;
  status: OrderStatus;
  storeId: number;
  riderId: number | null;
  totalPaise: number;
  pincode: string;
  deliveryAddress: string;
  createdAt: string;
  updatedAt: string;
  items: { productId: number; productName: string; unitPricePaise: number; quantity: number }[];
}

export interface PlaceOrder {
  storeId: number;
  pincode: string;
  deliveryAddress: string;
  expectedTotalPaise: number;
  items: { productId: number; quantity: number }[];
}

export class ApiError extends Error {
  constructor(
    readonly status: number,
    message: string,
  ) {
    super(message);
  }
}

// Set by AuthProvider, so api calls don't each need the token passed in.
let token: string | null = null;
let onSessionExpired = () => {};

export function setToken(newToken: string | null) {
  token = newToken;
}

export function setSessionExpiredHandler(handler: () => void) {
  onSessionExpired = handler;
}

async function request<T>(method: string, path: string, body?: unknown, headers: Record<string, string> = {}) {
  const sentToken = token;
  let response: Response;
  try {
    response = await fetch(`/api${path}`, {
      method,
      headers: {
        ...(body === undefined ? {} : { 'Content-Type': 'application/json' }),
        ...(sentToken ? { Authorization: `Bearer ${sentToken}` } : {}),
        ...headers,
      },
      body: body === undefined ? undefined : JSON.stringify(body),
    });
  } catch {
    throw new ApiError(0, "Can't reach the server. Please try again.");
  }
  if (response.ok) {
    return (await response.json()) as T;
  }
  if (response.status === 401 && sentToken) {
    onSessionExpired();
  }
  // The body may not be JSON, for example when the backend is down and Vite answers instead.
  const error = await response.json().catch(() => null);
  const fields = Object.entries((error?.fields ?? {}) as Record<string, string>);
  const details = fields.map(([field, problem]) => `${field} ${problem}`).join(', ');
  throw new ApiError(response.status, details || error?.message || 'Something went wrong. Is the backend running?');
}

export const api = {
  login: (email: string, password: string) => request<Session>('POST', '/auth/login', { email, password }),
  register: (email: string, password: string, fullName: string) =>
    request<Session>('POST', '/auth/register', { email, password, fullName }),

  findStore: (pincode: string) => request<Store>('GET', `/stores?pincode=${encodeURIComponent(pincode)}`),
  storeProducts: (storeId: number) => request<Product[]>('GET', `/stores/${storeId}/products`),

  placeOrder: (order: PlaceOrder, idempotencyKey: string) =>
    request<Order>('POST', '/orders', order, { 'Idempotency-Key': idempotencyKey }),
  myOrders: () => request<Order[]>('GET', '/orders'),
  order: (id: number) => request<Order>('GET', `/orders/${id}`),
  cancelOrder: (id: number) => request<Order>('POST', `/orders/${id}/cancel`),

  staffOrders: () => request<Order[]>('GET', '/staff/orders'),
  packOrder: (id: number) => request<Order>('POST', `/staff/orders/${id}/pack`),
  staffInventory: () => request<Product[]>('GET', '/staff/inventory'),
  changeStock: (productId: number, change: number) =>
    request<Product>('PATCH', `/staff/inventory/${productId}`, { change }),

  availableDeliveries: () => request<Order[]>('GET', '/rider/deliveries/available'),
  myDeliveries: () => request<Order[]>('GET', '/rider/deliveries'),
  delivery: (id: number, action: 'claim' | 'pickup' | 'deliver') =>
    request<Order>('POST', `/rider/deliveries/${id}/${action}`),
};
