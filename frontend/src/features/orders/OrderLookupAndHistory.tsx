import { useRef, useState, type FormEvent } from 'react';
import type { Order } from '../../shared/types/storefront';
import { formatCurrency } from '../../shared/utils/formatters';
import { ErrorBanner } from '../../shared/components/ErrorBanner';

type OrderLookupAndHistoryProps = {
  onLookup: (orderId: string) => void | Promise<void>;
  onHistory: (email: string) => void | Promise<void>;
  onClear: () => void;
  orders: Order[];
  error?: string;
};

export function OrderLookupAndHistory({ onLookup, onHistory, onClear, orders, error }: OrderLookupAndHistoryProps) {
  const [orderId, setOrderId] = useState('');
  const [email, setEmail] = useState('');
  const [hasSearched, setHasSearched] = useState(false);
  const requestSequence = useRef(0);

  async function lookup(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const value = orderId.trim();
    if (!value) return;
    const requestId = ++requestSequence.current;
    try {
      await onLookup(value);
    } finally {
      if (requestSequence.current === requestId) setHasSearched(true);
    }
  }
  async function history(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const value = email.trim();
    if (!value) return;
    const requestId = ++requestSequence.current;
    try {
      await onHistory(value);
    } finally {
      if (requestSequence.current === requestId) setHasSearched(true);
    }
  }

  function clear() {
    requestSequence.current += 1;
    setOrderId('');
    setEmail('');
    setHasSearched(false);
    onClear();
  }

  return (
    <section className="order-lookup" aria-label="Order lookup and history">
      <div className="lookup-heading">
        <h2>Order lookup &amp; history</h2>
        <button type="button" className="clear-button" onClick={clear}>Clear</button>
      </div>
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
      {error && <ErrorBanner message={error} />}
      {hasSearched && !error && orders.length === 0 && (
        <p className="empty-orders" role="status">No matching orders found.</p>
      )}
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
