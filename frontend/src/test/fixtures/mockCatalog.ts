import type { Product } from '../../shared/types/storefront';

export const mockCatalog: Product[] = [
  {
    id: 'prd-001',
    sku: 'PRD-001',
    name: 'Cloud Knit Throw',
    description: 'A soft, breathable layer for slow mornings and cool evenings.',
    category: 'Home',
    price: 68,
    stock: 12,
    status: 'ACTIVE',
    tags: ['cozy', 'organic cotton'],
  },
  {
    id: 'prd-002',
    sku: 'PRD-002',
    name: 'Everyday Canvas Tote',
    description: 'A sturdy carryall made for errands, books, and market finds.',
    category: 'Accessories',
    price: 32,
    stock: 24,
    status: 'ACTIVE',
    tags: ['everyday', 'canvas'],
  },
];
