import type { Order } from '../../shared/types/storefront';
import { formatCurrency, formatDate } from '../../shared/utils/formatters';

type OrderConfirmationCardProps = {
  order: Order;
  onDismiss: () => void;
};

export function OrderConfirmationCard({ order, onDismiss }: OrderConfirmationCardProps) {
  return (
    <article className="order-confirmation" aria-label="Order confirmation">
      <div className="confirmation-heading">
        <p className="eyebrow">ORDER CONFIRMED</p>
        <button type="button" className="dismiss-confirmation" aria-label="Dismiss order confirmation" onClick={onDismiss}>
          Close
        </button>
      </div>
      <h2>Thank you for your order.</h2>
      <p>Order <strong>{order.orderNumber}</strong> · {formatDate(order.createdAt)}</p>
      <ul className="order-lines">
        {order.lines.map((line, index) => (
          <li key={`${line.productId}-${index}`}>
            <span>{line.quantity} × {line.productName}</span>
            <span>{formatCurrency(line.unitPriceSnapshot)} each</span>
          </li>
        ))}
      </ul>
      <div className="cart-total"><span>Subtotal</span><strong>{formatCurrency(order.subtotal)}</strong></div>
    </article>
  );
}
