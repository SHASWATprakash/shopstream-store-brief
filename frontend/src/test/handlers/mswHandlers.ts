import { http, HttpResponse } from 'msw';
import { mockCatalog, mockOrder, mockRelated } from '../fixtures/mockCatalog';

const api = 'http://localhost:8080/api';

export const storefrontHandlers = [
  http.get(`${api}/products`, ({ request }) => {
    const url = new URL(request.url);
    const category = url.searchParams.get('category');
    const query = url.searchParams.get('q')?.toLowerCase();
    const filtered = mockCatalog.filter((product) =>
      (!category || product.category === category)
      && (!query || `${product.name} ${product.tags.join(' ')}`.toLowerCase().includes(query)));
    const size = Number(url.searchParams.get('size') ?? 100);
    return HttpResponse.json({
      content: filtered.slice(0, size),
      page: 0,
      size,
      totalElements: filtered.length,
      totalPages: filtered.length ? 1 : 0,
    });
  }),
  http.get(`${api}/products/:id`, ({ params }) => {
    const product = mockCatalog.find((item) => item.id === params.id);
    return product ? HttpResponse.json(product) : HttpResponse.json({ message: 'Product not found' }, { status: 404 });
  }),
  http.get(`${api}/products/:id/related`, () => HttpResponse.json(mockRelated)),
  http.post(`${api}/search/semantic`, async ({ request }) => {
    const body = await request.json() as { query: string };
    const results = body.query.toLowerCase().includes('coffee')
      ? [mockCatalog.find((product) => product.id === 'PRD-005')!]
      : [mockCatalog[0]];
    return HttpResponse.json({
      query: body.query,
      searchMode: 'KEYWORD_FALLBACK',
      results: results.map((product, index) => ({ product, score: 1 - index * 0.1, rank: index + 1 })),
    });
  }),
  http.post(`${api}/orders`, () => HttpResponse.json(mockOrder, { status: 201 })),
  http.get(`${api}/orders/:id`, ({ params }) =>
    params.id === mockOrder.orderNumber
      ? HttpResponse.json(mockOrder)
      : HttpResponse.json({ message: 'Order not found' }, { status: 404 })),
  http.get(`${api}/orders`, () => HttpResponse.json([mockOrder])),
  http.post(`${api}/assistant/chat`, async ({ request }) => {
    const body = await request.json() as { message: string; confirmed?: boolean };
    return HttpResponse.json({
      reply: body.confirmed ? `Order placed successfully. Your order number is ${mockOrder.orderNumber}.` : 'I found Wireless Earbuds Pro in the catalog.',
      toolCalls: [],
      referencedProducts: [],
      pendingConfirmation: !body.confirmed,
      order: body.confirmed ? mockOrder : null,
    });
  }),
];
