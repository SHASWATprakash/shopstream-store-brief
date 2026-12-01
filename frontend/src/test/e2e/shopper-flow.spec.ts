import { expect, test } from '@playwright/test';

test('storefront shows the semantic search entry point', async ({ page }) => {
  await page.goto('/');
  await expect(page.getByRole('heading', { name: /find your next favorite thing/i })).toBeVisible();
  await expect(page.getByRole('button', { name: /explore/i })).toBeVisible();
});
