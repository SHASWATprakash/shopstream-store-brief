import type { Product } from '../../shared/types/storefront';
import { formatCurrency } from '../../shared/utils/formatters';
import { StatusBadge } from '../../shared/components/StatusBadge';

type ProductGridProps = {
  products: Product[];
};

export function ProductGrid({ products }: ProductGridProps) {
  if (products.length === 0) {
    return <p className="empty-state">Try a search above to discover something new.</p>;
  }

  return (
    <div className="product-grid">
      {products.map((product) => (
        <article className="product-card" key={product.id}>
          <div className="product-art" aria-hidden="true">
            <span>{product.category.slice(0, 1).toUpperCase()}</span>
          </div>
          <div className="product-meta">
            <span>{product.category}</span>
            <StatusBadge status={product.status} />
          </div>
          <h3>{product.name}</h3>
          <p>{product.description}</p>
          <strong>{formatCurrency(product.price)}</strong>
        </article>
      ))}
    </div>
  );
}
