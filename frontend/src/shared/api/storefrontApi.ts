import { request } from './httpClient';
import type {
  AssistantChatRequest,
  AssistantChatResponse,
  CreateOrderPayload,
  Order,
  Product,
  ProductCategory,
  ProductPage,
  RelatedItemType,
  RelatedProduct,
  SemanticSearchResponse,
} from '../types/storefront';

export type ProductQuery = {
  category?: ProductCategory;
  q?: string;
  page?: number;
  size?: number;
};

function queryString(params: ProductQuery): string {
  const searchParams = new URLSearchParams();
  for (const [key, value] of Object.entries(params)) {
    if (value !== undefined && value !== '') {
      searchParams.set(key, String(value));
    }
  }
  const query = searchParams.toString();
  return query ? `?${query}` : '';
}

export const storefrontApi = {
  searchSemantic: (query: string, limit = 10) =>
    request<SemanticSearchResponse>('/search/semantic', {
      method: 'POST',
      body: JSON.stringify({ query, limit }),
    }),
  getProducts: (params: ProductQuery = {}) =>
    request<ProductPage>(`/products${queryString(params)}`),
  getProduct: (id: string) => request<Product>(`/products/${encodeURIComponent(id)}`),
  getRelatedProducts: (id: string, type: RelatedItemType) =>
    request<RelatedProduct[]>(`/products/${encodeURIComponent(id)}/related?type=${type}`),
  placeOrder: (payload: CreateOrderPayload, idempotencyKey?: string) =>
    request<Order>('/orders', {
      method: 'POST',
      body: JSON.stringify(payload),
      ...(idempotencyKey ? { headers: { 'Idempotency-Key': idempotencyKey } } : {}),
    }),
  getOrder: (idOrNumber: string) => request<Order>(`/orders/${encodeURIComponent(idOrNumber)}`),
  getOrdersByEmail: (email: string) =>
    request<Order[]>(`/orders?customerEmail=${encodeURIComponent(email)}`),
  sendAssistantMessage: (payload: AssistantChatRequest) =>
    request<AssistantChatResponse>('/assistant/chat', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
};
