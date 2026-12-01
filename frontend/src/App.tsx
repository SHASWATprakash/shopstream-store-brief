import { useEffect, useRef, useState } from 'react';
import { AssistantDrawer } from './features/assistant/AssistantDrawer';
import { ProductDetailView } from './features/catalog/ProductDetailView';
import { ProductGrid } from './features/catalog/ProductGrid';
import { CartCheckoutPanel } from './features/orders/CartCheckoutPanel';
import { OrderConfirmationCard } from './features/orders/OrderConfirmationCard';
import { OrderLookupAndHistory } from './features/orders/OrderLookupAndHistory';
import { SemanticSearchBar } from './features/search/SemanticSearchBar';
import { ErrorBanner } from './shared/components/ErrorBanner';
import { LoadingSkeleton } from './shared/components/LoadingSkeleton';
import { storefrontApi } from './shared/api/storefrontApi';
import { HttpError } from './shared/api/httpClient';
import { getErrorMessage } from './shared/utils/errorUtils';
import type { Order, Product, ProductCategory, SearchMode } from './shared/types/storefront';

type CartLine = { product: Product; quantity: number };
const categories: Array<{ label: string; value?: ProductCategory }> = [
  { label: 'All', value: undefined },
  { label: 'Electronics', value: 'ELECTRONICS' },
  { label: 'Apparel', value: 'APPAREL' },
  { label: 'Home', value: 'HOME' },
];

function App() {
  const [products, setProducts] = useState<Product[]>([]);
  const [cart, setCart] = useState<CartLine[]>([]);
  const [selectedProduct, setSelectedProduct] = useState<Product>();
  const [searchMode, setSearchMode] = useState<SearchMode>();
  const [activeCategory, setActiveCategory] = useState<ProductCategory>();
  const [error, setError] = useState<string>();
  const [lookupError, setLookupError] = useState<string>();
  const [orderError, setOrderError] = useState<string>();
  const [loading, setLoading] = useState(false);
  const [placingOrder, setPlacingOrder] = useState(false);
  const [assistantOpen, setAssistantOpen] = useState(false);
  const [order, setOrder] = useState<Order>();
  const [lookupOrder, setLookupOrder] = useState<Order>();
  const [orderHistory, setOrderHistory] = useState<Order[]>([]);
  const orderLookupRequest = useRef(0);
  const catalogRequestSequence = useRef(0);

  function resetCatalog() {
    const requestId = ++catalogRequestSequence.current;
    setLoading(true);
    setError(undefined);
    setSearchMode(undefined);
    setActiveCategory(undefined);
    setSelectedProduct(undefined);
    storefrontApi.getProducts({ page: 0, size: 100 })
      .then((page) => {
        if (requestId === catalogRequestSequence.current) setProducts(page.content);
      })
      .catch((cause: unknown) => {
        if (requestId === catalogRequestSequence.current) setError(getErrorMessage(cause));
      })
      .finally(() => {
        if (requestId === catalogRequestSequence.current) setLoading(false);
      });
  }

  useEffect(() => {
    void resetCatalog();
    return () => {
      catalogRequestSequence.current += 1;
    };
  }, []);

  async function search(query: string) {
    const requestId = ++catalogRequestSequence.current;
    setLoading(true);
    setError(undefined);
    setActiveCategory(undefined);
    setSelectedProduct(undefined);
    try {
      const response = await storefrontApi.searchSemantic(query, 12);
      if (requestId === catalogRequestSequence.current) {
        setProducts(response.results.map((result) => result.product));
        setSearchMode(response.searchMode);
      }
    } catch (cause) {
      if (requestId === catalogRequestSequence.current) setError(getErrorMessage(cause));
    } finally {
      if (requestId === catalogRequestSequence.current) setLoading(false);
    }
  }

  async function filterCategory(category?: ProductCategory) {
    const requestId = ++catalogRequestSequence.current;
    setLoading(true);
    setError(undefined);
    setActiveCategory(category);
    setSearchMode(undefined);
    try {
      const page = await storefrontApi.getProducts({ category, page: 0, size: 100 });
      if (requestId === catalogRequestSequence.current) setProducts(page.content);
    } catch (cause) {
      if (requestId === catalogRequestSequence.current) setError(getErrorMessage(cause));
    } finally {
      if (requestId === catalogRequestSequence.current) setLoading(false);
    }
  }

  function addToCart(product: Product) {
    setCart((current) => {
      const existing = current.find((line) => line.product.id === product.id);
      if (existing) {
        return current.map((line) => line.product.id === product.id
          ? { ...line, quantity: Math.min(line.quantity + 1, product.stockLevel) }
          : line);
      }
      return [...current, { product, quantity: 1 }];
    });
    setOrderError(undefined);
  }

  function setQuantity(productId: string, quantity: number) {
    setCart((current) => quantity <= 0
      ? current.filter((line) => line.product.id !== productId)
      : current.map((line) => line.product.id === productId
        ? { ...line, quantity: Math.min(quantity, line.product.stockLevel) }
        : line));
  }

  async function placeOrder(customerEmail: string) {
    setPlacingOrder(true);
    setOrderError(undefined);
    try {
      const placed = await storefrontApi.placeOrder({
        customerEmail,
        lines: cart.map(({ product, quantity }) => ({ productId: product.id, quantity })),
      }, crypto.randomUUID());
      setOrder(placed);
      setCart([]);
    } catch (cause) {
      setOrderError(cause instanceof HttpError && cause.status === 409
        ? `Stock changed before checkout. ${cause.message} Please update your bag and try again.`
        : getErrorMessage(cause));
    } finally {
      setPlacingOrder(false);
    }
  }

  async function findOrder(id: string) {
    const requestId = ++orderLookupRequest.current;
    setLookupError(undefined);
    setLookupOrder(undefined);
    setOrderHistory([]);
    try {
      const foundOrder = await storefrontApi.getOrder(id);
      if (requestId === orderLookupRequest.current) setLookupOrder(foundOrder);
    } catch (cause) {
      if (requestId === orderLookupRequest.current) setLookupError(getErrorMessage(cause));
    }
  }

  async function findOrderHistory(email: string) {
    const requestId = ++orderLookupRequest.current;
    setLookupError(undefined);
    setLookupOrder(undefined);
    setOrderHistory([]);
    try {
      const history = await storefrontApi.getOrdersByEmail(email);
      if (requestId === orderLookupRequest.current) setOrderHistory(history);
    } catch (cause) {
      if (requestId === orderLookupRequest.current) setLookupError(getErrorMessage(cause));
    }
  }

  function clearOrderLookup() {
    orderLookupRequest.current += 1;
    setLookupError(undefined);
    setLookupOrder(undefined);
    setOrderHistory([]);
  }

  async function showRelatedProduct(productId: string) {
    try {
      setSelectedProduct(await storefrontApi.getProduct(productId));
      setError(undefined);
    } catch (cause) {
      setError(getErrorMessage(cause));
    }
  }

  return (
    <main className="storefront">
      <header className="masthead">
        <a className="brand" href="/" aria-label="ShopStream Store home">
          <span className="brand-mark">S</span>
          <span>shopstream</span>
        </a>
        <span className="header-note">Thoughtful finds, found faster.</span>
        <button type="button" className="assistant-toggle" onClick={() => setAssistantOpen(true)}>
          Ask the assistant
        </button>
      </header>
      <section className="hero" aria-labelledby="hero-title">
        <p className="eyebrow">THE EVERYDAY EDIT</p>
        <h1 id="hero-title">Find your next<br />favorite thing.</h1>
        <p className="hero-copy">Describe what you’re looking for. We’ll find the products that fit.</p>
        <SemanticSearchBar onSearch={search} onClear={resetCatalog} />
      </section>
      <section className="catalog" aria-label="Product results">
        <div className="section-heading">
          <div>
            <p className="eyebrow">CURATED FOR YOU</p>
            <h2>{searchMode ? 'Search results' : 'A little inspiration'}</h2>
          </div>
          <div className="catalog-meta">
            {searchMode && <span className={`search-mode mode-${searchMode.toLowerCase()}`} role="status">{searchMode.replaceAll('_', ' ')}</span>}
            <span className="result-count">{products.length} items</span>
          </div>
        </div>
        <nav className="category-pills" aria-label="Filter by category">
          {categories.map((category) => (
            <button
              type="button"
              key={category.label}
              className={(activeCategory ?? undefined) === category.value ? 'active' : ''}
              aria-pressed={(activeCategory ?? undefined) === category.value}
              onClick={() => void filterCategory(category.value)}
            >
              {category.label}
            </button>
          ))}
        </nav>
        {error && <ErrorBanner message={error} />}
        {loading ? <LoadingSkeleton /> : (
          <ProductGrid products={products} onSelect={setSelectedProduct} onAddToCart={addToCart} />
        )}
      </section>
      <div className="store-panels">
        <div className="store-main-panels">
          {selectedProduct && (
            <ProductDetailView
              product={selectedProduct}
              onClose={() => setSelectedProduct(undefined)}
              onAddToCart={addToCart}
              onSelectRelated={(id) => void showRelatedProduct(id)}
            />
          )}
          {orderError && <ErrorBanner message={orderError} />}
          {order && <OrderConfirmationCard order={order} onDismiss={() => setOrder(undefined)} />}
          <OrderLookupAndHistory
            onLookup={findOrder}
            onHistory={findOrderHistory}
            onClear={clearOrderLookup}
            orders={lookupOrder ? [lookupOrder] : orderHistory}
            error={lookupError}
          />
        </div>
        <CartCheckoutPanel
          items={cart}
          onQuantityChange={setQuantity}
          onCheckout={placeOrder}
          busy={placingOrder}
        />
      </div>
      <footer>SHOPSTREAM STORE <span>·</span> DISCOVER WITH INTENTION</footer>
      <AssistantDrawer open={assistantOpen} onClose={() => setAssistantOpen(false)} />
    </main>
  );
}

export default App;
