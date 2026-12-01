# ShopStream Store — Semantic Storefront & Orders

## Overview

ShopStream Store is an enterprise-style monorepo for a semantic product storefront,
order workflows, related-item discovery, and a storefront assistant.

## Repository layout

- `backend/` — Java 17+ and Spring Boot 3 REST API
- `frontend/` — React 18, TypeScript, and Vite application
- `.env.example` — local, non-secret configuration template
- `ADR.md` — architecture decision records

## Prerequisites

- Java 17 or newer
- Maven 3.9+
- Node.js 20+ and npm

## Local setup

1. Copy `.env.example` to `.env` and set only the provider values you use.
2. Start the backend from `backend/` with `mvn spring-boot:run`.
3. Install frontend dependencies from `frontend/` with `npm install`.
4. Start Vite from `frontend/` with `npm run dev`.

The Vite development origin is `http://localhost:5173`; the API listens on
`http://localhost:8080`.

## Verification

- Backend tests: `cd backend && mvn test`
- Frontend production build: `cd frontend && npm run build`

## API outline

The API base path is `/api`. Product catalog, semantic search, related items,
orders, and assistant routes are organized under `/api/products`, `/api/search`,
`/api/orders`, and `/api/assistant`.

Order placement merges repeated product IDs by summing their quantities before
stock validation and reservation. An `Idempotency-Key` replay with the same
normalized customer email and merged line items returns the original order;
reusing that key for a different payload returns `409 Conflict`.

The assistant endpoint (`POST /api/assistant/chat`) uses catalog and order
services for live, grounded answers and works without an external LLM provider.
Order placement requires a structured `pendingOrder` and explicit confirmation
(`confirmed: true` or a confirmation turn); initial purchase intent never submits
an order.

## Configuration and security

Never commit `.env` or provider credentials. Embedding and LLM endpoints, models,
and optional API keys are read from environment variables. Configure any
production origins and secrets through the deployment environment.

## Architecture

See [ADR.md](./ADR.md) for the decision log and proposed decisions.
