import { expect, test } from '@playwright/test';
import { mockCatalog, mockOrder, mockRelated } from '../src/test/fixtures/mockCatalog';

test('shopper searches, reviews related items, and checks out successfully', async ({ page }) => {
  await page.route('http://localhost:8080/api/**', async (route) => {
    const url = new URL(route.request().url());
    const pathname = url.pathname;
    if (pathname === '/api/products' && route.request().method() === 'GET') {
      await route.fulfill({
        json: { content: mockCatalog, page: 0, size: 100, totalElements: mockCatalog.length, totalPages: 1 },
      });
    } else if (pathname === '/api/search/semantic' && route.request().method() === 'POST') {
      await route.fulfill({
        json: {
          query: 'wireless listening for commuting',
          searchMode: 'KEYWORD_FALLBACK',
          results: [{ product: mockCatalog[0], score: 1, rank: 1 }],
        },
      });
    } else if (pathname === '/api/products/PRD-001/related') {
      await route.fulfill({ json: mockRelated });
    } else if (pathname === '/api/orders' && route.request().method() === 'POST') {
      await route.fulfill({ status: 201, json: mockOrder });
    } else {
      await route.fulfill({ status: 404, json: { message: 'Not found' } });
    }
  });

  await page.goto('/');
  await expect(page.getByRole('heading', { name: /find your next favorite thing/i })).toBeVisible();
  await page.getByRole('textbox', { name: /describe what you’re looking for/i })
    .fill('wireless listening for commuting');
  await page.getByRole('button', { name: /explore/i }).click();

  await expect(page.getByRole('status')).toHaveText('KEYWORD FALLBACK');
  await page.getByRole('button', { name: /wireless earbuds pro/i }).click();
  const detail = page.getByRole('article', { name: 'Product details' });
  await detail.getByRole('tab', { name: 'Complements' }).click();
  await expect(detail.getByRole('button', { name: /portable charger 20k/i })).toBeVisible();
  await detail.getByRole('button', { name: 'Add to bag' }).click();

  await page.getByRole('textbox', { name: /email for your order/i }).fill('shopper@example.com');
  await page.getByRole('button', { name: 'Place order' }).click();
  const confirmation = page.getByRole('article', { name: 'Order confirmation' });
  await expect(confirmation).toContainText(mockOrder.orderNumber);
  await expect(confirmation).toContainText('Wireless Earbuds Pro');
  await expect(confirmation).toContainText('$79.99 each');
});
