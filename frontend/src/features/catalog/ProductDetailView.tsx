import type { Product } from '../../shared/types/storefront';
import { formatCurrency } from '../../shared/utils/formatters';

type ProductDetailViewProps = {
  product: Product;
};

export function ProductDetailView({ product }: ProductDetailViewProps) {
  return (
    <article className="product-detail">
      <p className="eyebrow">{product.category}</p>
      <h2>{product.name}</h2>
      <p>{product.description}</p>
      <strong>{formatCurrency(product.price)}</strong>
    </article>
  );
}
