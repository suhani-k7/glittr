import { Link } from 'react-router-dom';
import { api } from '../api';
import { formatPaise, formatTime, itemSummary, statusLabels } from '../format';
import { useLoad } from '../useLoad';

export default function OrdersPage() {
  const { data: orders, error } = useLoad(api.myOrders);

  return (
    <>
      <h1>My orders</h1>
      {error && <p className="error" role="alert">{error}</p>}
      {!orders && !error && <p>Loading…</p>}
      {orders?.length === 0 && <p>No orders yet. <Link to="/">Browse products</Link></p>}
      {orders && orders.length > 0 && (
        <table>
          <thead>
            <tr><th>Order</th><th>Placed</th><th>Items</th><th>Total</th><th>Status</th></tr>
          </thead>
          <tbody>
            {orders.map((order) => (
              <tr key={order.id}>
                <td><Link to={`/orders/${order.id}`}>#{order.id}</Link></td>
                <td>{formatTime(order.createdAt)}</td>
                <td>{itemSummary(order)}</td>
                <td>{formatPaise(order.totalPaise)}</td>
                <td>{statusLabels[order.status]}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  );
}
