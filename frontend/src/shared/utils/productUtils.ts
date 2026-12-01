import type { Product } from '../types/storefront';

export function isProductOutOfStock(product: Pick<Product, 'status' | 'stockLevel'>): boolean {
  return product.status === 'OUT_OF_STOCK' || product.stockLevel <= 0;
}
