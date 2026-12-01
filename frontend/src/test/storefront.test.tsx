import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { ProductGrid } from '../features/catalog/ProductGrid';
import { mockCatalog } from './fixtures/mockCatalog';

describe('ProductGrid', () => {
  it('renders product details from the shared catalog fixture', () => {
    render(<ProductGrid products={mockCatalog} />);

    expect(screen.getByRole('heading', { name: 'Cloud Knit Throw' })).toBeInTheDocument();
    expect(screen.getByText('$68.00')).toBeInTheDocument();
  });
});
