import { useEffect, useState, type FormEvent } from 'react';
import { storefrontApi } from '../../shared/api/storefrontApi';
import type { AssistantChatRequest, ChatMessage, CreateOrderPayload, Product } from '../../shared/types/storefront';
import { getErrorMessage } from '../../shared/utils/errorUtils';
import { isProductOutOfStock } from '../../shared/utils/productUtils';
import { OrderConfirmationCard } from '../orders/OrderConfirmationCard';

type AssistantDrawerProps = {
  open: boolean;
  onClose: () => void;
};

export function AssistantDrawer({ open, onClose }: AssistantDrawerProps) {
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [pendingConfirmation, setPendingConfirmation] = useState(false);
  const [pendingProducts, setPendingProducts] = useState<Product[]>([]);
  const [catalogProducts, setCatalogProducts] = useState<Product[]>([]);
  const [email, setEmail] = useState('');
  const [productId, setProductId] = useState('');
  const [quantity, setQuantity] = useState(1);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string>();
  const [order, setOrder] = useState<Awaited<ReturnType<typeof storefrontApi.sendAssistantMessage>>['order']>(null);

  useEffect(() => {
    if (!open) return;
    let active = true;
    storefrontApi.getProducts({ page: 0, size: 100 })
      .then((page) => {
        if (active) setCatalogProducts(page.content);
      })
      .catch((cause: unknown) => {
        if (active) setError(getErrorMessage(cause));
      });
    return () => {
      active = false;
    };
  }, [open]);

  if (!open) return null;
  const assistantProducts = catalogProducts.length ? catalogProducts : pendingProducts;
  const selectedProduct = assistantProducts.find((product) => product.id === productId);
  const canConfirmOrder = Boolean(
    email.trim()
    && selectedProduct
    && !isProductOutOfStock(selectedProduct)
    && quantity > 0
    && quantity <= selectedProduct.stockLevel,
  );

  async function send(payload: AssistantChatRequest, userText?: string) {
    setBusy(true);
    setError(undefined);
    if (userText) setMessages((current) => [...current, { role: 'user', content: userText }]);
    try {
      const response = await storefrontApi.sendAssistantMessage({
        ...payload,
        sessionId: 'storefront-session',
        history: messages,
      });
      setMessages((current) => [...current, { role: 'assistant', content: response.reply }]);
      setPendingConfirmation(response.pendingConfirmation);
      setPendingProducts(response.referencedProducts);
      if (response.referencedProducts[0] && !productId) {
        setProductId(response.referencedProducts[0].id);
      }
      if (response.order) setOrder(response.order);
    } catch (cause) {
      setError(getErrorMessage(cause));
    } finally {
      setBusy(false);
    }
  }

  function submitMessage(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = event.currentTarget;
    const data = new FormData(form);
    const message = String(data.get('message') ?? '').trim();
    if (!message) return;
    void send({ message }, message);
    form.reset();
  }

  function confirmOrder() {
    const pendingOrder: CreateOrderPayload = {
      customerEmail: email.trim(),
      lines: [{ productId: productId.trim(), quantity }],
    };
    void send({
      message: 'Yes, I confirm this order.',
      confirmed: true,
      pendingOrder,
    }, `Confirm order: ${quantity} × ${productId}`);
  }

  return (
    <aside className="assistant-drawer" aria-label="Store assistant">
      <div className="assistant-heading">
        <div><p className="eyebrow">SHOPSTREAM ASSISTANT</p><h2>How can I help?</h2></div>
        <button type="button" onClick={onClose} aria-label="Close assistant">×</button>
      </div>
      <p className="assistant-intro">Ask about products, gifts, or your order. Product details come from the live catalog.</p>
      <div className="assistant-messages" aria-live="polite">
        {messages.length === 0 && <p className="assistant-hint">Try “wireless earbuds for commuting” or ask about a product ID.</p>}
        {messages.map((message, index) => (
          <p className={`chat-message ${message.role}`} key={`${message.role}-${index}`}>{message.content}</p>
        ))}
      </div>
      {pendingConfirmation && (
        <section className="assistant-confirmation" aria-label="Confirm your order">
          <h3>Review and confirm your order</h3>
          <label htmlFor="assistant-email">Customer email</label>
          <input id="assistant-email" type="email" required value={email} onChange={(event) => setEmail(event.target.value)} />
          <label htmlFor="assistant-product">Product</label>
          {assistantProducts.length > 0 ? (
            <select id="assistant-product" value={productId} onChange={(event) => setProductId(event.target.value)} required>
              <option value="">Choose a product</option>
              {assistantProducts.map((product) => (
                <option key={product.id} value={product.id} disabled={isProductOutOfStock(product)}>
                  {isProductOutOfStock(product)
                    ? `${product.name} — Out of stock`
                    : `${product.name} — $${product.price.toFixed(2)} (${product.stockLevel} available)`}
                </option>
              ))}
            </select>
          ) : (
            <input id="assistant-product" value={productId} onChange={(event) => setProductId(event.target.value)} required />
          )}
          <label htmlFor="assistant-quantity">Quantity</label>
          <input id="assistant-quantity" type="number" min="1" value={quantity}
            onChange={(event) => setQuantity(Math.max(1, Number(event.target.value)))} />
          {selectedProduct && (
            <p className="assistant-order-summary">
              {quantity} × {selectedProduct.name} at ${selectedProduct.price.toFixed(2)} each
            </p>
          )}
          <button type="button" disabled={busy || !canConfirmOrder} onClick={confirmOrder}>
            {busy ? 'Submitting…' : 'Confirm and place order'}
          </button>
        </section>
      )}
      {error && <p className="inline-error" role="alert">{error}</p>}
      {order && <OrderConfirmationCard order={order} onDismiss={() => setOrder(null)} />}
      <form className="assistant-compose" onSubmit={submitMessage}>
        <label className="sr-only" htmlFor="assistant-message">Message the store assistant</label>
        <input id="assistant-message" name="message" placeholder="Ask the assistant…" maxLength={1000} />
        <button type="submit" disabled={busy}>Send</button>
      </form>
    </aside>
  );
}
