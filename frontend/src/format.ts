import type { Order, OrderStatus } from './api';

const rupees = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' });

/** Money stays in integer paise everywhere. It becomes rupees only here, for display. */
export function formatPaise(paise: number) {
  return rupees.format(paise / 100);
}

export function formatTime(iso: string) {
  return new Date(iso).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' });
}

export const statusLabels: Record<OrderStatus, string> = {
  PLACED: 'Placed',
  PACKED: 'Packed',
  OUT_FOR_DELIVERY: 'Out for delivery',
  DELIVERED: 'Delivered',
  CANCELLED: 'Cancelled',
};

export function itemSummary(order: Order) {
  return order.items.map((item) => `${item.quantity} × ${item.productName}`).join(', ');
}
