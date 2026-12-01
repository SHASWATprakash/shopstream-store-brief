import { setupServer } from 'msw/node';
import { storefrontHandlers } from './handlers/mswHandlers';

export const server = setupServer(...storefrontHandlers);
