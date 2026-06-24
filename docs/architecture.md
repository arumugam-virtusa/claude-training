# Architecture — MarketScope

## Layered Structure

MarketScope follows a strict four-layer architecture, enforced by `tests/architecture/LayeringRuleTest.java`
(see `specs/app_spec.md` §4):

```
controller  →  service  →  repository
                  ↓
               domain
```

- **controller** — REST endpoints, request/response mapping, `@PreAuthorize` role enforcement (NFR-04).
- **service** — orchestration, transaction boundaries, delegates business rules to `domain`.
- **repository** — Spring Data JPA interfaces, persistence only.
- **domain** — plain-Java rule/policy/validator classes (`OrderLifecyclePolicy`, `FundsCheckPolicy`,
  `WatchlistLimitPolicy`, `LastAdminGuard`, `PnlCalculator`, `HoldingsResolver`). Zero dependencies on
  Spring or JPA — unit-testable in isolation.

## Module Map

| Module | Responsibility | Primary ACs |
|---|---|---|
| `user` | Registration, auth, role/status admin | AC-01, AC-02 |
| `catalog` | Stock symbol CRUD, soft-delete, simulated market feed | AC-03 |
| `watchlist` | Customer watchlists, atomic mutation | AC-04, AC-05 |
| `order` | Order placement, lifecycle, funds check | AC-06, AC-07, AC-08 |
| `portfolio` | Derived portfolio valuation | AC-09 |
| `analytics` | Daily gainers/losers, platform order stats | AC-10 |
| `domain` | Shared business rules (innermost layer) | — |

## System Context Diagram

```mermaid
graph TD
    Customer[Customer - Browser/React UI]
    Admin[Admin - Browser/React UI]

    Customer -->|HTTPS + JWT| API[MarketScope REST API<br/>Spring Boot]
    Admin -->|HTTPS + JWT| API

    API --> UserModule[user module]
    API --> CatalogModule[catalog module]
    API --> WatchlistModule[watchlist module]
    API --> OrderModule[order module]
    API --> PortfolioModule[portfolio module]
    API --> AnalyticsModule[analytics module]

    UserModule --> DB[(H2 / RDBMS)]
    CatalogModule --> DB
    WatchlistModule --> DB
    OrderModule --> DB

    PortfolioModule -.reads.-> OrderModule
    AnalyticsModule -.reads.-> OrderModule
    PortfolioModule -.reads.-> CatalogModule
    AnalyticsModule -.reads.-> CatalogModule
    WatchlistModule -.validates against.-> CatalogModule

    CatalogModule --> Feed[Simulated Market Data Feed<br/>scheduled random-walk tick]
```

## Order Placement Sequence (AC-06, AC-07, AC-08)

```mermaid
sequenceDiagram
    participant C as Customer
    participant OC as OrderController
    participant OS as OrderService
    participant FCP as FundsCheckPolicy
    participant OLP as OrderLifecyclePolicy
    participant DB as Database

    C->>OC: POST /api/orders (BUY, MARKET, qty)
    OC->>OS: placeOrder(customerId, symbol, side, type, qty)
    OS->>DB: load Stock (current quote)
    OS->>DB: load Customer (available cash)
    OS->>FCP: assertSufficientFunds(price, qty, cash)
    alt insufficient funds
        FCP-->>OS: throws InsufficientFundsException
        OS-->>OC: 409 Conflict
        OC-->>C: 409 INSUFFICIENT_FUNDS
    else sufficient funds
        OS->>OS: new Order() -> status=PENDING, createdAt=now()
        OS->>OLP: assertTransitionAllowed(PENDING, EXECUTED)
        OS->>DB: deduct cash, save Customer
        OS->>OS: order.transitionTo(EXECUTED, quote)
        OS->>DB: save Order
        OS-->>OC: Order (EXECUTED)
        OC-->>C: 201 Created
    end
```

## Why This Shape

The domain layer's isolation from Spring/JPA is the single architectural decision that makes the
heaviest-weighted rubric items (AC-07's state machine, AC-08's funds check, AC-09's P&L math) testable
with fast, dependency-free unit tests (see `src/test/java/com/marketscope/domain/`) in addition to the
slower Spring-context integration tests per controller. This mirrors the No-Hand-Coding Rule's intent:
an agent regenerating a service implementation can't accidentally corrupt a business rule, because the
rule lives in a domain class the service merely calls — see `docs/tdd.md` for how this plays out in the
red-green-refactor cycle.
