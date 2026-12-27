import type { Product } from './api';
import { useCart } from './cart';

const MAX_PER_ITEM = 50; // same limit as the backend

export default function QuantityPicker({ product }: { product: Product }) {
  const { quantities, setQuantity } = useCart();
  const quantity = quantities[product.id] ?? 0;

  if (quantity === 0) {
    return (
      <button disabled={product.stock === 0} onClick={() => setQuantity(product.id, 1)}>
        {product.stock === 0 ? 'Sold out' : 'Add to cart'}
      </button>
    );
  }
  return (
    <span className="picker">
      <button aria-label={`Remove one ${product.name}`} onClick={() => setQuantity(product.id, quantity - 1)}>−</button>
      {quantity}
      <button
        aria-label={`Add one ${product.name}`}
        disabled={quantity >= Math.min(product.stock, MAX_PER_ITEM)}
        onClick={() => setQuantity(product.id, quantity + 1)}
      >
        +
      </button>
    </span>
  );
}
