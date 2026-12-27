import { createContext, useContext, useEffect, useState, type ReactNode } from 'react';
import type { Store } from './api';
import { readStored, writeStored } from './storage';

interface CartState {
  store: Store | null;
  pincode: string;
  /** Product id -> quantity. Prices are not kept here: pages always load the current ones. */
  quantities: Record<number, number>;
  /**
   * Sent with checkout. It stays the same if you press "Pay now" again after a failure, so a
   * retry can't create a second order. Changing the cart makes a new key.
   */
  idempotencyKey: string;
}

interface Cart extends CartState {
  count: number;
  chooseStore: (store: Store, pincode: string) => void;
  setQuantity: (productId: number, quantity: number) => void;
  clear: () => void;
}

const CartContext = createContext<Cart | null>(null);
const STORAGE_KEY = 'quickdrop.cart';

function emptyCart(store: Store | null, pincode: string): CartState {
  return { store, pincode, quantities: {}, idempotencyKey: crypto.randomUUID() };
}

export function CartProvider({ children }: { children: ReactNode }) {
  const [cart, setCart] = useState<CartState>(() => readStored<CartState>(STORAGE_KEY) ?? emptyCart(null, ''));

  useEffect(() => writeStored(STORAGE_KEY, cart), [cart]);

  // Each store has its own stock, so moving to another store empties the cart.
  function chooseStore(store: Store, pincode: string) {
    setCart((current) =>
      current.store?.id === store.id ? { ...current, store, pincode } : emptyCart(store, pincode),
    );
  }

  function setQuantity(productId: number, quantity: number) {
    setCart((current) => {
      const quantities = { ...current.quantities, [productId]: quantity };
      if (quantity <= 0) delete quantities[productId];
      return { ...current, quantities, idempotencyKey: crypto.randomUUID() };
    });
  }

  function clear() {
    setCart((current) => emptyCart(current.store, current.pincode));
  }

  const count = Object.values(cart.quantities).reduce((sum, quantity) => sum + quantity, 0);

  return (
    <CartContext.Provider value={{ ...cart, count, chooseStore, setQuantity, clear }}>{children}</CartContext.Provider>
  );
}

export function useCart() {
  const cart = useContext(CartContext);
  if (!cart) throw new Error('useCart must be used inside CartProvider');
  return cart;
}
