import { fireEvent, render, screen, waitFor, within } from '@testing-library/react';
import { http, HttpResponse } from 'msw';
import { describe, expect, it } from 'vitest';
import App from '../App';
import { mockCatalog, mockOrder } from './fixtures/mockCatalog';
import { server } from './server';

const api = 'http://localhost:8080/api';

describe('ShopStream storefront', () => {
  it('searches semantically and displays the deterministic keyword fallback badge', async () => {
    render(<App />);
    await within(screen.getByRole('region', { name: 'Product results' }))
      .findByRole('heading', { name: 'Wireless Earbuds Pro' });
    fireEvent.change(screen.getByRole('textbox', { name: /describe what you’re looking for/i }), {
      target: { value: 'wireless listening for commuting' },
    });
    fireEvent.click(screen.getByRole('button', { name: /explore/i }));

    expect(await screen.findByRole('status')).toHaveTextContent('KEYWORD FALLBACK');
    expect(screen.getByRole('heading', { name: 'Wireless Earbuds Pro' })).toBeInTheDocument();

    fireEvent.change(screen.getByRole('textbox', { name: /describe what you’re looking for/i }), {
      target: { value: '' },
    });
    expect(await screen.findByRole('heading', { name: 'USB-C Hub 7-Port' })).toBeInTheDocument();
    expect(screen.queryByRole('status')).not.toBeInTheDocument();
  });

  it('debounces typed searches and avoids a duplicate request on explicit submit', async () => {
    let searchRequests = 0;
    server.use(http.post(`${api}/search/semantic`, async ({ request }) => {
      searchRequests += 1;
      const body = await request.json() as { query: string };
      return HttpResponse.json({
        query: body.query,
        searchMode: 'KEYWORD_FALLBACK',
        results: [{ product: mockCatalog[3], score: 1, rank: 1 }],
      });
    }));
    render(<App />);
    await within(screen.getByRole('region', { name: 'Product results' }))
      .findByRole('heading', { name: 'Wireless Earbuds Pro' });
    const searchInput = screen.getByRole('textbox', { name: /describe what you’re looking for/i });
    fireEvent.change(searchInput, { target: { value: 'morning coffee ritual' } });

    expect(await screen.findByRole('status')).toHaveTextContent('KEYWORD FALLBACK');
    expect(searchRequests).toBe(1);
    fireEvent.click(screen.getByRole('button', { name: /explore/i }));
    expect(searchRequests).toBe(1);
    expect(screen.getByRole('heading', { name: 'Ceramic Pour-Over Set' })).toBeInTheDocument();
  });

  it('filters catalog categories and opens product details with related items', async () => {
    render(<App />);
    const catalog = screen.getByRole('region', { name: 'Product results' });
    await within(catalog).findByRole('heading', { name: 'Wireless Earbuds Pro' });
    fireEvent.click(within(screen.getByRole('navigation', { name: 'Filter by category' }))
      .getByRole('button', { name: 'Home' }));

    expect(await within(catalog).findByRole('heading', { name: 'Ceramic Pour-Over Set' })).toBeInTheDocument();
    fireEvent.click(within(catalog).getByRole('button', { name: /ceramic pour-over set/i }));
    const details = await screen.findByRole('article', { name: 'Product details' });
    expect(within(details).getByRole('heading', { name: 'Ceramic Pour-Over Set' })).toBeInTheDocument();
  });

  it('loads complement recommendations and supports click-through to the related product', async () => {
    render(<App />);
    const catalog = screen.getByRole('region', { name: 'Product results' });
    await within(catalog).findByRole('heading', { name: 'Wireless Earbuds Pro' });
    fireEvent.click(screen.getByRole('button', { name: /wireless earbuds pro/i }));
    const details = await screen.findByRole('article', { name: 'Product details' });
    const complements = within(details).getByRole('tab', { name: 'Complements' });
    fireEvent.click(complements);

    const related = await within(details).findByRole('region', { name: 'Related items' });
    const item = within(related).getByRole('button', { name: /portable charger 20k/i });
    expect(within(item).getByText(/power companion/i)).toBeInTheDocument();
    fireEvent.click(item);
    expect(await screen.findByRole('heading', { name: 'Portable Charger 20K' })).toBeInTheDocument();
  });

  it('places an order and renders the returned number and frozen unit price', async () => {
    render(<App />);
    await within(screen.getByRole('region', { name: 'Product results' }))
      .findByRole('heading', { name: 'Wireless Earbuds Pro' });
    fireEvent.click(screen.getAllByRole('button', { name: 'Add to bag' })[0]);
    fireEvent.click(screen.getByRole('button', { name: 'Increase Wireless Earbuds Pro' }));
    expect(screen.getByRole('status', { name: 'Quantity: 2' })).toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: 'Decrease Wireless Earbuds Pro' }));
    fireEvent.change(screen.getByRole('textbox', { name: /email for your order/i }), {
      target: { value: 'shopper@example.com' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Place order' }));

    const confirmation = await screen.findByRole('article', { name: 'Order confirmation' });
    expect(within(confirmation).getByText(mockOrder.orderNumber)).toBeInTheDocument();
    expect(within(confirmation).getByText(/Wireless Earbuds Pro/)).toBeInTheDocument();
    expect(within(confirmation).getByText('$79.99 each')).toBeInTheDocument();
    fireEvent.click(within(confirmation).getByRole('button', { name: 'Dismiss order confirmation' }));
    expect(screen.queryByRole('article', { name: 'Order confirmation' })).not.toBeInTheDocument();
  });

  it('disables add-to-bag for out-of-stock products and related product details', async () => {
    const unavailableProducts = mockCatalog.map((product) => {
      if (product.id === 'PRD-007') return { ...product, stockLevel: 0 };
      if (product.id === 'PRD-008') return { ...product, status: 'OUT_OF_STOCK' as const };
      return product;
    });
    const portableCharger = unavailableProducts.find((product) => product.id === 'PRD-007')!;
    server.use(
      http.get(`${api}/products`, () => HttpResponse.json({
        content: unavailableProducts,
        page: 0,
        size: 100,
        totalElements: unavailableProducts.length,
        totalPages: 1,
      })),
      http.get(`${api}/products/PRD-007`, () => HttpResponse.json(portableCharger)),
    );
    render(<App />);
    const catalog = screen.getByRole('region', { name: 'Product results' });
    await within(catalog).findByRole('heading', { name: 'Wireless Earbuds Pro' });
    const unavailableButtons = within(catalog).getAllByRole('button', { name: 'Out of stock' });
    expect(unavailableButtons).toHaveLength(2);
    unavailableButtons.forEach((button) => expect(button).toBeDisabled());

    fireEvent.click(within(catalog).getByRole('button', { name: /wireless earbuds pro/i }));
    const earbudsDetails = await screen.findByRole('article', { name: 'Product details' });
    fireEvent.click(within(earbudsDetails).getByRole('tab', { name: 'Complements' }));
    const related = await within(earbudsDetails).findByRole('region', { name: 'Related items' });
    fireEvent.click(within(related).getByRole('button', { name: /portable charger 20k/i }));

    const chargerDetails = await screen.findByRole('article', { name: 'Product details' });
    expect(within(chargerDetails).getByRole('button', { name: 'Out of stock' })).toBeDisabled();
    expect(within(chargerDetails).getByRole('region', { name: 'Related items' })).toBeInTheDocument();
  });

  it('shows a clear stock conflict banner when order placement returns 409', async () => {
    server.use(http.post(`${api}/orders`, () => HttpResponse.json({
      timestamp: '2026-01-01T00:00:00Z',
      status: 409,
      error: 'Conflict',
      message: 'Insufficient stock for product PRD-001',
      path: '/api/orders',
    }, { status: 409 })));
    render(<App />);
    await within(screen.getByRole('region', { name: 'Product results' }))
      .findByRole('heading', { name: 'Wireless Earbuds Pro' });
    fireEvent.click(screen.getAllByRole('button', { name: 'Add to bag' })[0]);
    fireEvent.change(screen.getByRole('textbox', { name: /email for your order/i }), {
      target: { value: 'shopper@example.com' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Place order' }));

    expect(await screen.findByRole('alert')).toHaveTextContent(/stock changed before checkout/i);
    expect(screen.getByRole('alert')).toHaveTextContent(/Insufficient stock/);
  });

  it('looks up an order by number and loads order history by email', async () => {
    render(<App />);
    await within(screen.getByRole('region', { name: 'Product results' }))
      .findByRole('heading', { name: 'Wireless Earbuds Pro' });
    fireEvent.change(screen.getByRole('textbox', { name: /find an order by id or order number/i }), {
      target: { value: mockOrder.orderNumber },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Look up' }));
    expect(await screen.findByText(/Subtotal \$79.99/)).toBeInTheDocument();

    fireEvent.change(screen.getByRole('textbox', { name: /view orders by customer email/i }), {
      target: { value: 'shopper@example.com' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Find history' }));
    await waitFor(() => {
      expect(screen.getAllByText(mockOrder.orderNumber).length).toBeGreaterThan(0);
    });
    expect(screen.getByText(/Wireless Earbuds Pro \(\$79.99\)/)).toBeInTheDocument();
  });

  it('clears lookup inputs, displayed results, errors, and empty states', async () => {
    server.use(http.get(`${api}/orders`, () => HttpResponse.json([])));
    render(<App />);
    await within(screen.getByRole('region', { name: 'Product results' }))
      .findByRole('heading', { name: 'Wireless Earbuds Pro' });
    const orderIdInput = screen.getByRole('textbox', { name: /find an order by id or order number/i });
    const emailInput = screen.getByRole('textbox', { name: /view orders by customer email/i });

    fireEvent.change(orderIdInput, { target: { value: mockOrder.orderNumber } });
    fireEvent.click(screen.getByRole('button', { name: 'Look up' }));
    expect(await screen.findByText(mockOrder.orderNumber)).toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: 'Clear' }));
    expect(screen.queryByText(mockOrder.orderNumber)).not.toBeInTheDocument();

    fireEvent.change(orderIdInput, { target: { value: 'SS-MISSING' } });
    fireEvent.click(screen.getByRole('button', { name: 'Look up' }));
    expect(await screen.findByRole('alert')).toHaveTextContent(/order not found/i);

    fireEvent.click(screen.getByRole('button', { name: 'Clear' }));
    expect(orderIdInput).toHaveValue('');
    expect(emailInput).toHaveValue('');
    expect(screen.queryByRole('alert')).not.toBeInTheDocument();
    expect(screen.queryByText('No matching orders found.')).not.toBeInTheDocument();

    fireEvent.change(emailInput, { target: { value: 'shopper@example.com' } });
    fireEvent.click(screen.getByRole('button', { name: 'Find history' }));
    expect(await screen.findByRole('status')).toHaveTextContent('No matching orders found.');
    fireEvent.click(screen.getByRole('button', { name: 'Clear' }));
    expect(screen.queryByRole('status')).not.toBeInTheDocument();
    expect(emailInput).toHaveValue('');
  });

  it('requires an explicit assistant confirmation before placing an order', async () => {
    render(<App />);
    await within(screen.getByRole('region', { name: 'Product results' }))
      .findByRole('heading', { name: 'Wireless Earbuds Pro' });
    fireEvent.click(screen.getByRole('button', { name: 'Ask the assistant' }));
    fireEvent.change(screen.getByRole('textbox', { name: 'Message the store assistant' }), {
      target: { value: 'I would like to order this product' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Send' }));

    expect(await screen.findByRole('heading', { name: 'Review and confirm your order' })).toBeInTheDocument();
    fireEvent.change(screen.getByRole('textbox', { name: 'Customer email' }), {
      target: { value: 'shopper@example.com' },
    });
    await screen.findByRole('option', { name: /wireless earbuds pro/i });
    fireEvent.change(screen.getByRole('combobox', { name: 'Product' }), {
      target: { value: 'PRD-001' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Confirm and place order' }));

    expect(await screen.findByText(mockOrder.orderNumber)).toBeInTheDocument();
  });
});
