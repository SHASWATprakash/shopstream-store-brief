import type { Product } from '../../shared/types/storefront';
import { formatCurrency } from '../../shared/utils/formatters';
import { StatusBadge } from '../../shared/components/StatusBadge';

type ProductGridProps = {
  products: Product[];
  onSelect: (product: Product) => void;
  onAddToCart: (product: Product) => void;
};

export function ProductGrid({ products, onSelect, onAddToCart }: ProductGridProps) {
  if (products.length === 0) {
    return <p className="empty-state">No products match this search. Try another phrase or category.</p>;
  }

  return (
    <div className="product-grid">
      {products.map((product) => (
        <article className="product-card" key={product.id}>
          <button className="product-card-main" type="button" onClick={() => onSelect(product)}>
            <div className="product-art" aria-hidden="true">
              <span>{product.category.slice(0, 1)}</span>
            </div>
            <div className="product-meta">
              <span>{product.category}</span>
              <StatusBadge status={product.status} />
            </div>
            <h3>{product.name}</h3>
            <p>{product.shortDescription || product.description}</p>
            <strong>{formatCurrency(product.price)}</strong>
          </button>
          <button
            type="button"
            className="product-add"
            disabled={product.stockLevel <= 0 || product.status === 'OUT_OF_STOCK'}
            onClick={() => onAddToCart(product)}
          >
            Add to bag
          </button>
        </article>
      ))}
    </div>
  );
}
