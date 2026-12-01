import { useState } from 'react';
import { ProductGrid } from './features/catalog/ProductGrid';
import { SemanticSearchBar } from './features/search/SemanticSearchBar';
import { ErrorBanner } from './shared/components/ErrorBanner';
import { LoadingSkeleton } from './shared/components/LoadingSkeleton';
import { storefrontApi } from './shared/api/storefrontApi';
import { getErrorMessage } from './shared/utils/errorUtils';
import type { Product } from './shared/types/storefront';

function App() {
  const [products, setProducts] = useState<Product[]>([]);
  const [error, setError] = useState<string>();
  const [loading, setLoading] = useState(false);

  async function search(query: string) {
    setLoading(true);
    setError(undefined);
    try {
      const response = await storefrontApi.search({ query, limit: 12 });
      setProducts(response.results);
    } catch (cause) {
      setError(getErrorMessage(cause));
    } finally {
      setLoading(false);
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
      </header>
      <section className="hero" aria-labelledby="hero-title">
        <p className="eyebrow">THE EVERYDAY EDIT</p>
        <h1 id="hero-title">Find your next<br />favorite thing.</h1>
        <p className="hero-copy">Describe what you’re looking for. We’ll find the products that fit.</p>
        <SemanticSearchBar onSearch={search} />
      </section>
      <section className="catalog" aria-label="Product results">
        <div className="section-heading">
          <div>
            <p className="eyebrow">CURATED FOR YOU</p>
            <h2>{products.length ? 'Search results' : 'A little inspiration'}</h2>
          </div>
          <span className="result-count">{products.length} items</span>
        </div>
        {error && <ErrorBanner message={error} />}
        {loading ? <LoadingSkeleton /> : <ProductGrid products={products} />}
      </section>
      <footer>SHOPSTREAM STORE <span>·</span> DISCOVER WITH INTENTION</footer>
    </main>
  );
}

export default App;
