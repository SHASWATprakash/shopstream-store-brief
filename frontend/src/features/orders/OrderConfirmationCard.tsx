import type { Order } from '../../shared/types/storefront';
import { formatCurrency, formatDate } from '../../shared/utils/formatters';

type OrderConfirmationCardProps = {
  order: Order;
};

export function OrderConfirmationCard({ order }: OrderConfirmationCardProps) {
  return (
    <article className="order-confirmation">
      <p className="eyebrow">ORDER CONFIRMED</p>
      <h2>Thank you for your order.</h2>
      <p>Order {order.id} · {formatDate(order.createdAt)}</p>
      <strong>{formatCurrency(order.total)}</strong>
    </article>
  );
}
