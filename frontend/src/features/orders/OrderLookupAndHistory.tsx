import { useState, type FormEvent } from 'react';
import type { Order } from '../../shared/types/storefront';
import { formatCurrency } from '../../shared/utils/formatters';

type OrderLookupAndHistoryProps = {
  onLookup: (orderId: string) => void | Promise<void>;
  onHistory: (email: string) => void | Promise<void>;
  orders: Order[];
};

export function OrderLookupAndHistory({ onLookup, onHistory, orders }: OrderLookupAndHistoryProps) {
  const [orderId, setOrderId] = useState('');
  const [email, setEmail] = useState('');

  function lookup(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (orderId.trim()) void onLookup(orderId.trim());
  }
  function history(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (email.trim()) void onHistory(email.trim());
  }

  return (
    <section className="order-lookup" aria-label="Order lookup and history">
      <h2>Order lookup &amp; history</h2>
      <form onSubmit={lookup}>
        <label htmlFor="order-id">Find an order by ID or order number</label>
        <div className="lookup-row">
          <input id="order-id" value={orderId} onChange={(event) => setOrderId(event.target.value)} />
          <button type="submit">Look up</button>
        </div>
      </form>
      <form onSubmit={history}>
        <label htmlFor="history-email">View orders by customer email</label>
        <div className="lookup-row">
          <input id="history-email" type="email" required value={email} onChange={(event) => setEmail(event.target.value)} />
          <button type="submit">Find history</button>
        </div>
      </form>
      {orders.length > 0 && (
        <ul className="history-list">
          {orders.map((order) => (
            <li key={order.orderNumber}>
              <strong>{order.orderNumber}</strong>
              <span>{order.lines.map((line) => `${line.quantity} × ${line.productName} (${formatCurrency(line.unitPriceSnapshot)})`).join(', ')}</span>
              <b>Subtotal {formatCurrency(order.subtotal)}</b>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
