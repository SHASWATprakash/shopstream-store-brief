export type Product = {
  id: string;
  sku: string;
  name: string;
  description: string;
  category: string;
  price: number;
  stock: number;
  status: string;
  tags: string[];
};

export type SemanticSearchRequest = {
  query: string;
  limit?: number;
};

export type SemanticSearchResponse = {
  query: string;
  results: Product[];
};

export type ApiErrorResponse = {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
};

export type Order = {
  id: string;
  customerId: string;
  status: string;
  total: number;
  createdAt: string;
};
