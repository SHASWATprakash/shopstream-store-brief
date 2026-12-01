import { HttpError } from '../api/httpClient';
import type { ApiErrorResponse } from '../types/storefront';

export function getErrorMessage(error: unknown): string {
  if (error instanceof HttpError) {
    return error.message;
  }
  if (error instanceof Error) {
    return error.message;
  }
  return 'Something went wrong. Please try again.';
}

export function getApiError(value: unknown): ApiErrorResponse | undefined {
  return value instanceof HttpError ? value.body : undefined;
}
