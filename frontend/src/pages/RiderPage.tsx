import type { ReactNode } from 'react';
import { api, type Order } from '../api';
import { itemSummary, statusLabels } from '../format';
import { useAction } from '../useAction';
import { useLoad } from '../useLoad';

export default function RiderPage() {
  const available = useLoad(api.availableDeliveries, '', 5000);
  const mine = useLoad(api.myDeliveries, '', 5000);
  const { busy, error, run } = useAction();

  // Refresh even after an error: another rider may have claimed the order first.
  const act = (order: Order, action: 'claim' | 'pickup' | 'deliver') =>
    void run(() => api.delivery(order.id, action).finally(() => Promise.all([available.reload(), mine.reload()])));

  const message = error || available.error || mine.error;

  return (
    <>
      {message && <p className="error" role="alert">{message}</p>}
      <h1>Ready to claim</h1>
      <DeliveryTable
        orders={available.data}
        empty="Nothing to deliver right now."
        action={(order) => <button className="primary" disabled={busy} onClick={() => act(order, 'claim')}>Claim</button>}
      />
      <h1>My deliveries</h1>
      <DeliveryTable
        orders={mine.data}
        empty="You haven't claimed any orders yet."
        action={(order) => (
          <>
            {order.status === 'PACKED' && <button className="primary" disabled={busy} onClick={() => act(order, 'pickup')}>Picked up</button>}
            {order.status === 'OUT_FOR_DELIVERY' && <button className="primary" disabled={busy} onClick={() => act(order, 'deliver')}>Delivered</button>}
          </>
        )}
      />
    </>
  );
}

interface TableProps {
  orders: Order[] | null;
  empty: string;
  action: (order: Order) => ReactNode;
}

function DeliveryTable({ orders, empty, action }: TableProps) {
  if (!orders) return <p>Loading…</p>;
  if (orders.length === 0) return <p>{empty}</p>;
  return (
    <table>
      <thead>
        <tr><th>Order</th><th>Items</th><th>Address</th><th>Status</th><th>Action</th></tr>
      </thead>
      <tbody>
        {orders.map((order) => (
          <tr key={order.id}>
            <td>#{order.id}</td>
            <td>{itemSummary(order)}</td>
            <td>{order.deliveryAddress}, {order.pincode}</td>
            <td>{statusLabels[order.status]}</td>
            <td>{action(order)}</td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}
