import { useState, type SyntheticEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api } from '../api';
import { useAuth } from '../auth';
import { useCart } from '../cart';
import { formatPaise } from '../format';
import QuantityPicker from '../QuantityPicker';
import { useAction } from '../useAction';
import { useLoad } from '../useLoad';

export default function CartPage() {
  const cart = useCart();
  const { user } = useAuth();
  const navigate = useNavigate();
  const [address, setAddress] = useState('');
  const { busy, error, run } = useAction();
  // Load current prices and stock, so the total shown is the one checkout will use.
  const products = useLoad(async () => (cart.store ? api.storeProducts(cart.store.id) : []), cart.store?.id);

  if (!cart.store || cart.count === 0) {
    return <p>Your cart is empty. <Link to="/">Browse products</Link></p>;
  }
  if (!products.data) {
    return products.error ? <p className="error" role="alert">{products.error}</p> : <p>Loading…</p>;
  }

  const store = cart.store;
  const lines = products.data
    .filter((product) => cart.quantities[product.id])
    .map((product) => ({ product, quantity: cart.quantities[product.id] }));
  const total = lines.reduce((sum, line) => sum + line.product.pricePaise * line.quantity, 0);
  // Products that an admin has hidden since they were added to the cart.
  const missingIds = Object.keys(cart.quantities)
    .map(Number)
    .filter((id) => !lines.some((line) => line.product.id === id));
  const canPay = missingIds.length === 0 && lines.every((line) => line.quantity <= line.product.stock);

  function checkOut(event: SyntheticEvent) {
    event.preventDefault();
    void run(async () => {
      try {
        const order = await api.placeOrder(
          {
            storeId: store.id,
            pincode: cart.pincode,
            deliveryAddress: address,
            expectedTotalPaise: total,
            items: lines.map((line) => ({ productId: line.product.id, quantity: line.quantity })),
          },
          cart.idempotencyKey,
        );
        navigate(`/orders/${order.id}`);
        cart.clear();
      } catch (e) {
        void products.reload(); // the price or stock may have changed
        throw e;
      }
    });
  }

  return (
    <>
      <h1>Your cart</h1>
      <table>
        <thead>
          <tr><th>Item</th><th>Price</th><th>Quantity</th><th>Total</th></tr>
        </thead>
        <tbody>
          {lines.map(({ product, quantity }) => (
            <tr key={product.id}>
              <td>
                {product.name}
                {quantity > product.stock && <div className="error">Only {product.stock} left</div>}
              </td>
              <td>{formatPaise(product.pricePaise)}</td>
              <td><QuantityPicker product={product} /></td>
              <td>{formatPaise(product.pricePaise * quantity)}</td>
            </tr>
          ))}
        </tbody>
      </table>
      {missingIds.length > 0 && (
        <p className="error">
          Some items are no longer available.{' '}
          <button onClick={() => missingIds.forEach((id) => cart.setQuantity(id, 0))}>Remove them</button>
        </p>
      )}
      <p><strong>Total: {formatPaise(total)}</strong></p>

      {user?.role === 'CUSTOMER' ? (
        <form className="narrow" onSubmit={checkOut}>
          <label>
            Delivery address ({cart.pincode})
            <input value={address} onChange={(e) => setAddress(e.target.value)} maxLength={255} autoComplete="street-address" required />
          </label>
          {error && <p className="error" role="alert">{error}</p>}
          <button className="primary" disabled={busy || !canPay}>{busy ? 'Placing order…' : `Pay now ${formatPaise(total)}`}</button>
          <p className="muted">Payment is simulated. No money is charged.</p>
        </form>
      ) : (
        <Link to="/login" state={{ from: '/cart' }}>Log in to check out</Link>
      )}
    </>
  );
}
