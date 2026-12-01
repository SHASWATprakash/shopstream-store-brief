import type { Product } from '../../shared/types/storefront';
import { formatCurrency } from '../../shared/utils/formatters';

type RelatedItemsStripProps = {
  products: Product[];
};

export function RelatedItemsStrip({ products }: RelatedItemsStripProps) {
  if (products.length === 0) {
    return null;
  }
  return (
    <section className="related-items" aria-label="Related items">
      <h3>You may also like</h3>
      <ul>
        {products.map((product) => (
          <li key={product.id}>{product.name} <span>{formatCurrency(product.price)}</span></li>
        ))}
      </ul>
    </section>
  );
}
