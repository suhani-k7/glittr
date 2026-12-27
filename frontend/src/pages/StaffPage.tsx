import { useState } from 'react';
import { api, type Product } from '../api';
import { formatPaise, formatTime, itemSummary, statusLabels } from '../format';
import { useAction } from '../useAction';
import { useLoad } from '../useLoad';

export default function StaffPage() {
  const orders = useLoad(api.staffOrders, '', 5000);
  const inventory = useLoad(api.staffInventory, '', 5000);
  const { busy, error, run } = useAction();

  // Refresh even after an error: it usually means someone else changed the order first.
  const act = (action: () => Promise<unknown>) =>
    void run(() => action().finally(() => Promise.all([orders.reload(), inventory.reload()])));

  const message = error || orders.error || inventory.error;

  return (
    <>
      {message && <p className="error" role="alert">{message}</p>}
      <h1>Orders</h1>
      <table>
        <thead>
          <tr><th>Order</th><th>Placed</th><th>Items</th><th>Total</th><th>Status</th><th>Actions</th></tr>
        </thead>
        <tbody>
          {orders.data?.map((order) => (
            <tr key={order.id}>
              <td>#{order.id}</td>
              <td>{formatTime(order.createdAt)}</td>
              <td>{itemSummary(order)}</td>
              <td>{formatPaise(order.totalPaise)}</td>
              <td>{statusLabels[order.status]}</td>
              <td className="actions">
                {order.status === 'PLACED' && (
                  <button className="primary" disabled={busy} onClick={() => act(() => api.packOrder(order.id))}>Mark packed</button>
                )}
                {(order.status === 'PLACED' || order.status === 'PACKED') && (
                  <button disabled={busy} onClick={() => act(() => api.cancelOrder(order.id))}>Cancel</button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {orders.data?.length === 0 && <p>No orders yet.</p>}

      <h1>Stock</h1>
      <table>
        <thead>
          <tr><th>Product</th><th>In stock</th><th>Change by</th></tr>
        </thead>
        <tbody>
          {inventory.data?.map((product) => (
            <StockRow key={product.id} product={product} busy={busy} onChange={(change) => act(() => api.changeStock(product.id, change))} />
          ))}
        </tbody>
      </table>
    </>
  );
}

function StockRow({ product, busy, onChange }: { product: Product; busy: boolean; onChange: (change: number) => void }) {
  const [amount, setAmount] = useState('1');
  const parsed = Number(amount);
  const valid = Number.isInteger(parsed) && parsed > 0 && parsed <= 10_000;

  return (
    <tr>
      <td>{product.name}{!product.active && <span className="muted"> (hidden)</span>}</td>
      <td>{product.stock}</td>
      <td className="actions">
        <input type="number" min="1" max="10000" value={amount} onChange={(e) => setAmount(e.target.value)} aria-label={`Amount for ${product.name}`} />
        <button disabled={busy || !valid} onClick={() => onChange(parsed)}>Add</button>
        <button disabled={busy || !valid} onClick={() => onChange(-parsed)}>Remove</button>
      </td>
    </tr>
  );
}
