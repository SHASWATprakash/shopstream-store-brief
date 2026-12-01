import type { RelatedProduct } from '../../shared/types/storefront';
import { formatCurrency } from '../../shared/utils/formatters';

type RelatedItemsStripProps = {
  products: RelatedProduct[];
  onSelect: (productId: string) => void;
};

export function RelatedItemsStrip({ products, onSelect }: RelatedItemsStripProps) {
  if (products.length === 0) {
    return <p className="empty-related">No related products are available.</p>;
  }
  return (
    <section className="related-items" aria-label="Related items">
      <ul>
        {products.map((product) => (
          <li key={product.productId}>
            <button type="button" onClick={() => onSelect(product.productId)}>
              <strong>{product.name}</strong>
              <span>{formatCurrency(product.price)}</span>
              <small>{product.reason}</small>
            </button>
          </li>
        ))}
      </ul>
    </section>
  );
}
