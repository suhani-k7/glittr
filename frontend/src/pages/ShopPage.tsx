import { useState, type SyntheticEvent } from 'react';
import { api, type Store } from '../api';
import { useCart } from '../cart';
import { formatPaise } from '../format';
import QuantityPicker from '../QuantityPicker';
import { useAction } from '../useAction';
import { useLoad } from '../useLoad';

export default function ShopPage() {
  const cart = useCart();
  const [pincode, setPincode] = useState(cart.pincode);
  const { busy, error, run } = useAction();

  function submit(event: SyntheticEvent) {
    event.preventDefault();
    void run(async () => {
      const store = await api.findStore(pincode);
      const losesCart = cart.count > 0 && cart.store?.id !== store.id;
      if (losesCart && !window.confirm('A different store serves this pincode. Switching will empty your cart.')) return;
      cart.chooseStore(store, pincode);
    });
  }

  return (
    <>
      <form className="row" onSubmit={submit}>
        <label>
          Delivery pincode
          <input
            value={pincode}
            onChange={(e) => setPincode(e.target.value)}
            inputMode="numeric"
            pattern="[1-9][0-9]{5}"
            title="6 digits"
            placeholder="122001"
            required
          />
        </label>
        <button className="primary" disabled={busy}>Find store</button>
      </form>
      {error && <p className="error" role="alert">{error}</p>}
      {cart.store && <ProductList store={cart.store} pincode={cart.pincode} />}
    </>
  );
}

function ProductList({ store, pincode }: { store: Store; pincode: string }) {
  const { data: products, error } = useLoad(() => api.storeProducts(store.id), store.id);

  return (
    <>
      <h1>{store.name}</h1>
      <p className="muted">Delivering to {pincode}</p>
      {error && <p className="error" role="alert">{error}</p>}
      {!products && !error && <p>Loading…</p>}
      <div className="grid">
        {products?.map((product) => (
          <article key={product.id} className="card">
            <span className="muted">{product.category}</span>
            <h2>{product.name}</h2>
            <p>{product.description}</p>
            <strong>{formatPaise(product.pricePaise)}</strong>
            {product.stock > 0 && product.stock <= 5 && <span className="warning">Only {product.stock} left</span>}
            <QuantityPicker product={product} />
          </article>
        ))}
      </div>
    </>
  );
}
