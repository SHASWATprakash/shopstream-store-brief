import { useState, type FormEvent } from 'react';

type OrderLookupAndHistoryProps = {
  onLookup: (orderId: string) => void | Promise<void>;
};

export function OrderLookupAndHistory({ onLookup }: OrderLookupAndHistoryProps) {
  const [orderId, setOrderId] = useState('');

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (orderId.trim()) {
      void onLookup(orderId.trim());
    }
  }

  return (
    <form className="order-lookup" onSubmit={submit}>
      <label htmlFor="order-id">Track an order</label>
      <input id="order-id" value={orderId} onChange={(event) => setOrderId(event.target.value)} />
      <button type="submit">Look up</button>
    </form>
  );
}
