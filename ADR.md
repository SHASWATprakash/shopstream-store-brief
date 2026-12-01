# Architecture Decision Records

This document records significant architecture decisions for ShopStream Store.
New decisions should be added chronologically using the template below.

## ADR index

| ID | Decision | Status |
| --- | --- | --- |
| ADR-001 | Monorepo and application boundaries | Proposed |
| ADR-002 | Semantic search provider integration | Proposed |
| ADR-003 | Order persistence and idempotency | Proposed |

## ADR-001: Monorepo and application boundaries

- **Status:** Proposed
- **Date:** TBD
- **Context:** The storefront needs a separately deployable Java API and React web client.
- **Decision:** Keep the Spring Boot application in `/backend` and the Vite application in `/frontend`. Share behavior through explicit API contracts rather than cross-runtime source imports.
- **Consequences:** Each application can be built independently; API contracts and fixtures should remain centralized in their respective shared modules.

## ADR-002: Semantic search provider integration

- **Status:** Proposed
- **Date:** TBD
- **Context:** Semantic retrieval may use external embedding and language-model providers.
- **Decision:** Isolate provider access behind backend ports and resolve endpoint, model, and credential settings from environment variables.
- **Consequences:** No provider credential is committed. A provider can be substituted without changing application/domain code.

## ADR-003: Order persistence and idempotency

- **Status:** Proposed
- **Date:** TBD
- **Context:** Order creation must preserve stock and pricing invariants and handle retries safely.
- **Decision:** TBD after persistence and transaction requirements are confirmed.
- **Consequences:** TBD.

## New ADR template

### ADR-NNN: Decision title

- **Status:** Proposed | Accepted | Superseded
- **Date:** YYYY-MM-DD
- **Context:** What problem or constraint prompted this decision?
- **Decision:** What was selected?
- **Consequences:** What tradeoffs and follow-up work result?
