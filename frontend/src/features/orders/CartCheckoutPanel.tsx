import type { Product } from '../../shared/types/storefront';
import { formatCurrency } from '../../shared/utils/formatters';

type CartCheckoutPanelProps = {
  items: Array<{ product: Product; quantity: number }>;
  onCheckout: () => void;
};

export function CartCheckoutPanel({ items, onCheckout }: CartCheckoutPanelProps) {
  const total = items.reduce((sum, item) => sum + item.product.price * item.quantity, 0);
  return (
    <section className="checkout-panel" aria-label="Cart checkout">
      <h2>Your bag <span>{items.length}</span></h2>
      <p>{items.length ? `${items.length} item(s)` : 'Your bag is ready for something good.'}</p>
      <strong>{formatCurrency(total)}</strong>
      <button type="button" disabled={!items.length} onClick={onCheckout}>Continue to checkout</button>
    </section>
  );
}
