import { useEffect, useState } from 'react';
import { storefrontApi } from '../../shared/api/storefrontApi';
import type { Product, RelatedItemType, RelatedProduct } from '../../shared/types/storefront';
import { formatCurrency } from '../../shared/utils/formatters';
import { isProductOutOfStock } from '../../shared/utils/productUtils';
import { RelatedItemsStrip } from './RelatedItemsStrip';
import { StatusBadge } from '../../shared/components/StatusBadge';

type ProductDetailViewProps = {
  product: Product;
  onClose: () => void;
  onAddToCart: (product: Product) => void;
  onSelectRelated: (productId: string) => void;
};

export function ProductDetailView({
  product,
  onClose,
  onAddToCart,
  onSelectRelated,
}: ProductDetailViewProps) {
  const [type, setType] = useState<RelatedItemType>('SIMILAR');
  const [related, setRelated] = useState<RelatedProduct[]>([]);
  const [relatedError, setRelatedError] = useState<string>();
  const outOfStock = isProductOutOfStock(product);

  useEffect(() => {
    let active = true;
    setRelated([]);
    setRelatedError(undefined);
    storefrontApi.getRelatedProducts(product.id, type)
      .then((items) => {
        if (active) setRelated(items);
      })
      .catch((error: unknown) => {
        if (active) setRelatedError(error instanceof Error ? error.message : 'Related items are unavailable.');
      });
    return () => {
      active = false;
    };
  }, [product.id, type]);

  return (
    <article className="product-detail" aria-label="Product details">
      <div className="detail-heading">
        <p className="eyebrow">{product.category}</p>
        <button type="button" className="quiet-button" onClick={onClose}>Close</button>
      </div>
      <h2>{product.name}</h2>
      <p>{product.description}</p>
      <div className="detail-facts">
        <strong>{formatCurrency(product.price)}</strong>
        <StatusBadge status={product.status} />
        <span>{product.stockLevel} in stock</span>
      </div>
      <p className="product-tags">Tags: {product.tags.join(', ')}</p>
      <button
        type="button"
        className="primary-button"
        disabled={outOfStock}
        onClick={() => onAddToCart(product)}
      >
        {outOfStock ? 'Out of stock' : 'Add to bag'}
      </button>
      <div className="related-tabs" role="tablist" aria-label="Related product type">
        {(['SIMILAR', 'COMPLEMENT'] as const).map((itemType) => (
          <button
            type="button"
            role="tab"
            aria-selected={type === itemType}
            key={itemType}
            onClick={() => setType(itemType)}
          >
            {itemType === 'SIMILAR' ? 'Similar' : 'Complements'}
          </button>
        ))}
      </div>
      {relatedError && <p className="inline-error" role="alert">{relatedError}</p>}
      <RelatedItemsStrip products={related} onSelect={onSelectRelated} />
    </article>
  );
}
