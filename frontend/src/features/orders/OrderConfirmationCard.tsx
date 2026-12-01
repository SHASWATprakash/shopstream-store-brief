import type { Order } from '../../shared/types/storefront';
import { formatCurrency, formatDate } from '../../shared/utils/formatters';

type OrderConfirmationCardProps = {
  order: Order;
};

export function OrderConfirmationCard({ order }: OrderConfirmationCardProps) {
  return (
    <article className="order-confirmation" aria-label="Order confirmation">
      <p className="eyebrow">ORDER CONFIRMED</p>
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
