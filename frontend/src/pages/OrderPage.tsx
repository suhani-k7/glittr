import { useParams } from 'react-router-dom';
import { api, type OrderStatus } from '../api';
import { formatPaise, formatTime, statusLabels } from '../format';
import { useAction } from '../useAction';
import { useLoad } from '../useLoad';

const STEPS: OrderStatus[] = ['PLACED', 'PACKED', 'OUT_FOR_DELIVERY', 'DELIVERED'];

export default function OrderPage() {
  const id = Number(useParams().id);
  const { data: order, error, reload } = useLoad(() => api.order(id), id, 5000);
  const cancel = useAction();

  if (!order) return error ? <p className="error" role="alert">{error}</p> : <p>Loading…</p>;

  const currentStep = STEPS.indexOf(order.status);

  return (
    <>
      <h1>Order #{order.id}</h1>
      <p className="muted">Placed {formatTime(order.createdAt)}. This page updates by itself.</p>
      {order.status === 'CANCELLED' ? (
        <p className="error">This order was cancelled.</p>
      ) : (
        <ol className="steps">
          {STEPS.map((step, index) => (
            <li key={step} className={index <= currentStep ? 'done' : ''} aria-current={index === currentStep ? 'step' : undefined}>
              {statusLabels[step]}
            </li>
          ))}
        </ol>
      )}
      <ul>
        {order.items.map((item) => (
          <li key={item.productId}>
            {item.quantity} × {item.productName}: {formatPaise(item.unitPricePaise * item.quantity)}
          </li>
        ))}
      </ul>
      <p><strong>Total: {formatPaise(order.totalPaise)}</strong></p>
      <p>Delivering to: {order.deliveryAddress}, {order.pincode}</p>
      {(cancel.error || error) && <p className="error" role="alert">{cancel.error || error}</p>}
      {order.status === 'PLACED' && (
        <button
          disabled={cancel.busy}
          onClick={() => void cancel.run(() => api.cancelOrder(order.id).finally(reload))}
        >
          Cancel order
        </button>
      )}
    </>
  );
}
