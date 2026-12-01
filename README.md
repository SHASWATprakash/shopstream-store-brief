# ShopStream Store — Semantic Storefront & Orders

ShopStream Store is a monorepo for a semantic product storefront, related-item
discovery, transactional orders, and a grounded shopping assistant.

## Repository layout

- `backend/` — Java 17+ and Spring Boot 3 API
- `frontend/` — React 18, TypeScript, and Vite application
- `.env.example` — local environment-variable template; values are examples or
  empty placeholders
- `ADR.md` — accepted architecture decisions and tradeoffs

## Prerequisites

- Java 17 or newer and Maven 3.9+
- Node.js 20+ and npm
- PostgreSQL is optional; the backend defaults to H2 in-memory
- No external embedding or LLM credentials are required for the local demo

## Setup and run

From the repository root, copy the example configuration:

```sh
cp .env.example .env
```

The Vite config reads the root `.env` automatically. Spring Boot reads process
environment variables, not `.env` files directly. On macOS/Linux, load the
values into the backend shell before starting it:

```sh
cd backend
set -a
. ../.env
set +a
mvn spring-boot:run
```

In another terminal, start the frontend:

```sh
cd frontend
npm ci
npm run dev
```

Open `http://localhost:5173`; the API listens on `http://localhost:8080` and
uses the `/api` base path. To use PostgreSQL or an embedding provider, set the
corresponding variables documented in `.env.example` in the process environment.
Never commit real credentials. The current assistant is deterministic and
rule-based; `LLM_*` values are reserved for a future provider integration.

## Verification

Run from the repository root:

```sh
cd backend && mvn test
cd ../frontend && npm run build
npm test
npm run test:e2e
```

`npm test` runs Vitest with React Testing Library and MSW. The Playwright shopper
journey mocks API responses for a deterministic UI run; backend behavior is
covered separately by the Spring Boot tests.

## Five-minute shopper walkthrough

1. **Start both apps** using the commands above. The default configuration seeds
   the six demo products into an in-memory H2 database.
2. **Search the catalog:** enter `wireless listening for commuting`. The results
   show the search mode; without embedding configuration, expect the
   deterministic `KEYWORD_FALLBACK` badge. Open a product to see its price,
   availability, tags, and similar/complement recommendations with reasons.
3. **Place an order:** add a product to the bag, adjust quantity if needed,
   enter a customer email, and choose **Place order**. The confirmation shows
   the order number, product names, frozen unit prices, and subtotal.
4. **Find the order:** use the order number in **Order lookup**, or submit the
   same customer email to display order history.
5. **Try the assistant:** open **Ask the assistant** and ask for help or say
   that you want to order. Review the catalog-backed product, enter an email,
   select a product and quantity, and explicitly choose **Confirm and place
   order**. The assistant does not submit an order from purchase intent alone.

### Optional stock-conflict demo

To see the checkout's `409 Conflict` banner, keep a storefront page open after
adding one Earbuds unit to the bag. In another terminal, consume the catalog's
45 Earbuds units:

```sh
curl -i -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"customerEmail":"stock-demo@example.com","lines":[{"productId":"PRD-001","quantity":45}]}'
```

Submit the already-open checkout. Its catalog view is stale, so the backend
rejects the request and the UI displays the stock conflict. Restarting the
default H2-backed backend resets this demo catalog.

## API outline

The frontend centralizes typed HTTP access in
`frontend/src/shared/api/storefrontApi.ts`. Backend routes include:

- `GET /api/products` and `GET /api/products/{id}`
- `GET /api/products/{id}/related?type=SIMILAR|COMPLEMENT`
- `POST /api/search/semantic`
- `POST /api/orders`, `GET /api/orders/{id}`,
  `GET /api/orders?customerEmail=...`
- `POST /api/assistant/chat`

Repeated product IDs in an order request are merged by summing quantities.
`Idempotency-Key` replays with the same normalized payload return the original
order; reusing a key with a different payload returns `409 Conflict`.

## Architecture and configuration

See [ADR.md](./ADR.md) for backend layering, transaction and idempotency
decisions, semantic indexing and fallback, assistant tool delegation, and
frontend boundaries. Database, CORS, embedding, and reserved LLM settings are
externalized through environment variables in `backend/src/main/resources/application.yml`.
