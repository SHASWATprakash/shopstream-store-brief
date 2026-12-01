import { http, HttpResponse } from 'msw';
import { mockCatalog } from '../fixtures/mockCatalog';

export const storefrontHandlers = [
  http.get('http://localhost:8080/api/products', () => HttpResponse.json(mockCatalog)),
  http.post('http://localhost:8080/api/search', () =>
    HttpResponse.json({ query: 'cozy', results: mockCatalog })),
];
