import { useState, type FormEvent } from 'react';
import type { Product } from '../../shared/types/storefront';
import { formatCurrency } from '../../shared/utils/formatters';

type CartLine = { product: Product; quantity: number };
type CartCheckoutPanelProps = {
  items: CartLine[];
  onQuantityChange: (productId: string, quantity: number) => void;
  onCheckout: (customerEmail: string) => void | Promise<void>;
  busy?: boolean;
};

export function CartCheckoutPanel({
  items,
  onQuantityChange,
  onCheckout,
  busy = false,
}: CartCheckoutPanelProps) {
  const [email, setEmail] = useState('');
  const total = items.reduce((sum, item) => sum + item.product.price * item.quantity, 0);

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (items.length && email.trim()) void onCheckout(email.trim());
  }

  return (
    <section className="checkout-panel" aria-label="Cart checkout">
      <h2>Your bag <span>{items.reduce((count, item) => count + item.quantity, 0)}</span></h2>
      {items.length === 0 ? <p>Your bag is ready for something good.</p> : (
        <ul className="cart-lines">
          {items.map(({ product, quantity }) => (
            <li key={product.id}>
              <div><strong>{product.name}</strong><span>{formatCurrency(product.price)} each</span></div>
              <div className="quantity-control" aria-label={`Quantity for ${product.name}`}>
                <button type="button" aria-label={`Decrease ${product.name}`} onClick={() => onQuantityChange(product.id, quantity - 1)}>−</button>
                <output aria-label={`Quantity: ${quantity}`}>{quantity}</output>
                <button type="button" aria-label={`Increase ${product.name}`} onClick={() => onQuantityChange(product.id, quantity + 1)}>+</button>
              </div>
            </li>
          ))}
        </ul>
      )}
      <div className="cart-total"><span>Estimated subtotal</span><strong>{formatCurrency(total)}</strong></div>
      <form onSubmit={submit}>
        <label htmlFor="checkout-email">Email for your order</label>
        <input
          id="checkout-email"
          type="email"
          autoComplete="email"
          required
          value={email}
          onChange={(event) => setEmail(event.target.value)}
          placeholder="you@example.com"
        />
        <button type="submit" disabled={!items.length || busy}>
          {busy ? 'Placing order…' : 'Place order'}
        </button>
      </form>
    </section>
  );
}
