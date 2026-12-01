export type ProductCategory = 'ELECTRONICS' | 'APPAREL' | 'HOME';
export type ProductStatus = 'ACTIVE' | 'OUT_OF_STOCK';
export type SearchMode = 'SEMANTIC' | 'HYBRID' | 'KEYWORD_FALLBACK';
export type RelatedItemType = 'SIMILAR' | 'COMPLEMENT';

export type Product = {
  id: string;
  sku: string;
  name: string;
  shortDescription: string;
  description: string;
  category: ProductCategory;
  price: number;
  stockLevel: number;
  status: ProductStatus;
  tags: string[];
};

export type ProductPage = {
  content: Product[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
};

export type SemanticSearchRequest = {
  query: string;
  limit?: number;
};

export type SemanticSearchResult = {
  product: Product;
  score: number;
  rank: number;
};

export type SemanticSearchResponse = {
  query: string;
  searchMode: SearchMode;
  results: SemanticSearchResult[];
};

export type RelatedProduct = {
  productId: string;
  name: string;
  price: number;
  reason: string;
};

export type CreateOrderPayload = {
  customerEmail: string;
  lines: Array<{ productId: string; quantity: number }>;
};

export type OrderLine = {
  productId: string;
  productName: string;
  quantity: number;
  unitPriceSnapshot: number;
  lineTotal: number;
};

export type Order = {
  orderNumber: string;
  customerEmail: string;
  status: string;
  subtotal: number;
  createdAt: string;
  lines: OrderLine[];
};

export type ChatMessage = {
  role: 'user' | 'assistant';
  content: string;
};

export type AssistantChatRequest = {
  message: string;
  sessionId?: string;
  history?: ChatMessage[];
  confirmed?: boolean;
  pendingOrder?: CreateOrderPayload;
};

export type AssistantToolCall = {
  name: string;
  arguments: Record<string, unknown>;
};

export type AssistantChatResponse = {
  reply: string;
  toolCalls: AssistantToolCall[];
  referencedProducts: Product[];
  pendingConfirmation: boolean;
  order: Order | null;
};

export type ApiErrorResponse = {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
};
