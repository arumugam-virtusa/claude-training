# MarketScope — Root Application Spec

`specs/app_spec.md`

> **Spec-Is-Truth Rule.** If this spec and the running code ever disagree, this spec wins. Fix the
> disagreement by updating the spec deliberately first, then regenerating code from it — never by quietly
> patching code to match old behavior and leaving the spec stale.

## 1. Purpose

MarketScope is a self-serve brokerage workflow platform: account onboarding, stock catalog
administration, watchlists, stubbed-execution order placement, and portfolio/analytics reporting. Full
business context lives in `docs/business-case.md`. This document is the technical contract Claude Code
agents implement against.

## 2. System Boundaries

- **In:** user auth & roles, stock catalog CRUD, watchlists, order placement with a *simulated* market
  feed, portfolio valuation, daily statistics.
- **Out:** real exchange connectivity, real settlement, WebSocket feeds, margin/derivatives, multi-currency,
  real KYC, tax computation, production deployment. See `docs/business-case.md` §6 for the full list.

## 3. Module Map (maps 1:1 to feature specs and to `src/main/java/com/marketscope/<module>`)

| Module | Feature Spec | Primary AC IDs |
|---|---|---|
| `user` | `specs/user-management_spec.md` | AC-01, AC-02 |
| `catalog` | `specs/stock-catalog_spec.md` | AC-03 |
| `watchlist` | `specs/watchlist_spec.md` | AC-04, AC-05 |
| `order` | `specs/order_spec.md` | AC-06, AC-07, AC-08 |
| `portfolio` | `specs/portfolio_spec.md` | AC-09 |
| `analytics` | `specs/analytics_spec.md` | AC-10 |

## 4. Layered Architecture (binding — enforced by `tests/architecture/`)

```
controller  →  service  →  repository  →  domain
                  ↓
               domain (rules/validators/policies — no inbound dependency on controller/service)
```

Rules:

- `controller` package may depend on `service` and `domain` (for request/response mapping of domain
  types), never directly on `repository`.
- `service` may depend on `repository` and `domain`, never on `controller`.
- `domain` depends on nothing else in this codebase — it is the innermost layer (rule/policy/validator
  classes, value objects, the order state machine).
- `repository` may depend on `domain` (for entity/value-object types) only.
- No package may depend on `..internal..` of another module.

These rules are the literal assertions in `tests/architecture/LayeringRuleTest.java` and
`tests/architecture/ModuleBoundaryTest.java` (ArchUnit). A PR that violates them fails CI even if all
business-logic tests pass.

## 5. Cross-Cutting Non-Functional Contracts

| ID | Contract | Enforcement |
|---|---|---|
| NFR-01 | All money/quantity/P&L math is `BigDecimal`. No `float`/`double` on any price/quantity/P&L field or computation. | ArchUnit test forbidding `float`/`double` field types in `domain`/`order`/`portfolio` packages. |
| NFR-02 | Trade records and executed orders are append-only. | ArchUnit test forbidding `UPDATE`/`DELETE`-capable repository methods on `Order` once `EXECUTED`; enforced again at the service layer by `OrderLifecyclePolicy`. |
| NFR-03 | Passwords hashed with bcrypt/argon2; plaintext never logged. | Spring Security `PasswordEncoder` bean = BCrypt; logging filter strips `password` field. |
| NFR-04 | AuthN/AuthZ enforced at controller layer; ADMIN/CUSTOMER endpoints partitioned. | `@PreAuthorize` per endpoint + `RoleBoundaryTest` (ArchUnit + integration). |
| NFR-05 | DB migrations append-only. | Flyway/Liquibase convention: no `DROP`/destructive `ALTER` in any migration file; checked by `MigrationAppendOnlyTest`. |
| NFR-06 | Structured JSON logs with correlation IDs. | `logback-spring.xml` JSON encoder + `CorrelationIdFilter`. |
| NFR-07 | `/health` returns 200 within 1s of successful startup. | Spring Boot Actuator health endpoint; verified in `HealthEndpointTest`. |
| NFR-08 | Architectural rules enforced as automated tests. | `tests/architecture/*` — see §4. |

## 6. Acceptance Criteria Index

Full text lives in the per-feature specs; this is the index used by the AC-tagging convention
(`@DisplayName("AC-NN: ...")` or `@Tag("AC-NN")` on the corresponding test):

AC-01, AC-02 → `user-management_spec.md`
AC-03 → `stock-catalog_spec.md`
AC-04, AC-05 → `watchlist_spec.md`
AC-06, AC-07, AC-08 → `order_spec.md`
AC-09 → `portfolio_spec.md`
AC-10 → `analytics_spec.md`

## 7. Synthetic Data Only

Per the Synthetic-Data Rule, all seed data (`src/main/resources/db/seed/`) is fabricated: fake users, fake
symbols, fake price history. No Virtusa-confidential or real customer data may enter this repository at any
point, including in test fixtures, screenshots, or example payloads in docs.

## 8. Change Process

1. Edit the relevant spec file.
2. Open a sprint contract under `sprint-contracts/` describing the delta.
3. Run the Generator agent against the updated spec.
4. Evaluator agent validates against AC IDs + architecture tests + Playwright MCP UI check.
5. PR opened, reviewed (by security-reviewer/reviewer agent + Aru), merged with `--no-ff`.

No direct commits to `main`. No hand-written production code — see `docs/tdd.md` and the No-Hand-Coding
Rule for what "hand-written" excludes (specs, CLAUDE.md, agent/skill/hook/command definitions).
