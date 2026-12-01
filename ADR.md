# Architecture Decision Records

This log captures the architecture decisions currently implemented in ShopStream
Store. New decisions should be appended chronologically.

## ADR index

| ID | Decision | Status |
| --- | --- | --- |
| ADR-001 | Monorepo boundaries and backend layering | Accepted |
| ADR-002 | Optional embeddings and in-memory semantic index | Accepted |
| ADR-003 | Transactional ordering and idempotency | Accepted |
| ADR-004 | Grounded assistant tools and order confirmation | Accepted |
| ADR-005 | React client and centralized API access | Accepted |

## ADR-001: Monorepo boundaries and backend layering

- **Status:** Accepted
- **Date:** 2026-12-01
- **Context:** The storefront needs an independently buildable browser client and
  API, with clear boundaries around data access and business rules.
- **Decision:** Keep the Java 17+/Spring Boot 3 API in `/backend` and React 18,
  Vite, and TypeScript in `/frontend`. Backend controllers translate HTTP
  requests and responses, application services coordinate use cases and
  policies, repositories own persistence, and infrastructure implements ports
  such as the embedding gateway and related-item providers. The frontend shares
  API behavior and wire types through `src/shared/api` and `src/shared/types`;
  it does not import backend source.
- **Consequences:** Each application can be built and tested independently.
  Changes crossing the boundary must preserve the `/api` HTTP contract. The
  current backend uses Spring Data JPA and an H2 in-memory database by default,
  with PostgreSQL configurable through environment variables.

## ADR-002: Optional embeddings and in-memory semantic index

- **Status:** Accepted
- **Date:** 2026-12-01
- **Context:** Semantic retrieval should be usable locally without provider
  credentials while allowing a configured embedding service in other
  environments.
- **Decision:** Encapsulate embeddings behind `EmbeddingGateway`. On startup,
  `CatalogVectorIndexer` indexes catalog text into `InMemoryVectorIndex` when
  the configured provider is available. `SemanticSearchService` uses the
  vector index for semantic ranking and deterministically falls back to
  `KEYWORD_FALLBACK` when embeddings are absent or unavailable. Provider URL,
  model, dimensions, timeout, and optional key are read from environment-backed
  Spring configuration.
- **Consequences:** Local search works without external credentials. The
  current index is process-local and rebuilt at startup; it is not a durable or
  distributed vector store. A managed vector database or background indexing
  pipeline can be considered if catalog size or deployment scale requires it.
  `LLM_*` settings are reserved configuration; the current assistant does not
  call an external language model.

## ADR-003: Transactional ordering and idempotency

- **Status:** Accepted
- **Date:** 2026-12-01
- **Context:** Concurrent checkouts and client retries must not oversell stock
  or leave partial orders behind.
- **Decision:** `OrderService.placeOrder` runs inside one `@Transactional`
  boundary. It merges duplicate product IDs, locks product rows in sorted order
  with pessimistic write locks, validates all products and quantities before
  decrementing stock, snapshots price and product name, and persists the order
  and optional `Idempotency-Key` record in the same database transaction.
  Runtime stock/conflict errors roll back the transaction and map to
  `409 Conflict`. Replaying a key with the same normalized payload returns the
  stored order; reusing it for a different payload conflicts.
- **Consequences:** The relational database is the source of truth for stock,
  orders, and idempotency records. This is straightforward for a single
  application/database deployment but does not provide a cross-region
  idempotency service or asynchronous event delivery. Redis or a message broker
  such as RabbitMQ can be evaluated if distributed coordination or downstream
  order events become requirements; neither is needed by the current flow.

## ADR-004: Grounded assistant tools and order confirmation

- **Status:** Accepted
- **Date:** 2026-12-01
- **Context:** Assistant answers must reflect current catalog and order data,
  and purchase intent alone must not create an order.
- **Decision:** `AssistantService` delegates product search/detail, related
  items, and order operations through `AssistantToolExecutor`, implemented by
  `StorefrontApiToolExecutor` using the existing application services. Replies
  use tool results for catalog and order facts. A structured pending order
  must be explicitly confirmed before `OrderService.placeOrder` is called. The
  current assistant uses deterministic local rules and requires no LLM key.
- **Consequences:** The assistant reuses business validation and persistence
  rather than maintaining a second implementation. Its local conversation
  behavior is intentionally bounded; a future LLM adapter must retain
  tool-result grounding and the confirmation gate.

## ADR-005: React client and centralized API access

- **Status:** Accepted
- **Date:** 2026-12-01
- **Context:** Catalog, checkout, order history, and assistant screens need a
  consistent HTTP contract and reusable error handling.
- **Decision:** Use React 18 with Vite and TypeScript. `src/shared/api/httpClient.ts`
  owns HTTP transport and error decoding; `src/shared/api/storefrontApi.ts`
  centralizes typed calls for catalog, semantic search, related items, orders,
  and assistant chat. Shared domain/wire types live in
  `src/shared/types/storefront.ts`. Vitest/Testing Library/MSW cover UI flows,
  and Playwright covers the shopper journey.
- **Consequences:** Components consume shared typed functions instead of
  duplicating fetch logic. The app currently keeps cart and assistant state in
  the browser session; persistent carts, authentication, and server-side
  personalization remain outside this implementation.

## Adding a decision

Use the following template and append the new record to the index:

### ADR-NNN: Decision title

- **Status:** Proposed | Accepted | Superseded
- **Date:** YYYY-MM-DD
- **Context:** What problem or constraint prompted this decision?
- **Decision:** What was selected?
- **Consequences:** What tradeoffs and follow-up work result?
