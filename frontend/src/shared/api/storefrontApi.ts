import { request } from './httpClient';
import type { Product, SemanticSearchRequest, SemanticSearchResponse } from '../types/storefront';

export const storefrontApi = {
  getProducts: () => request<Product[]>('/products'),
  getProduct: (productId: string) => request<Product>(`/products/${encodeURIComponent(productId)}`),
  search: (payload: SemanticSearchRequest) =>
    request<SemanticSearchResponse>('/search', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
};
