# CLAUDE.md — Root

This file applies to the entire MarketScope repository. Per-module `CLAUDE.md` files add module-specific
detail and take precedence within their own directory tree for anything not covered here.

## Non-Negotiable Rules (apply to every agent, every module)

1. **No hand-coding.** You (the agent) write all production code, tests, and migrations. Aru reviews and
   approves PRs but does not write production code by hand. If Aru hand-edits something other than a
   spec, `CLAUDE.md`, an agent/skill/hook/command definition file, or a doc, flag it in the PR description
   as an exception requiring justification.
2. **Spec-Is-Truth.** Before implementing or changing behavior, read the relevant file under `specs/`.
   If the spec and existing code disagree, stop and ask whether the spec should be updated — do not
   silently follow stale code, and do not silently follow a stale spec either.
3. **No direct commits to `main`.** Every change is a branch + PR, merged with `--no-ff`.
4. **BigDecimal only for money/quantity/P&L.** Never introduce a `float` or `double` anywhere on a
   price, quantity, or P&L computation path. The `bigdecimal-money-check.sh` hook will block this, but
   don't rely on the hook catching it — write it correctly the first time.
5. **Append-only invariants.** Executed orders and trade records are never updated or deleted after
   execution. Database migrations are never destructive (no `DROP TABLE`, no destructive `ALTER`).
6. **Role boundaries are enforced at the controller layer**, via `@PreAuthorize`, and independently
   verified by an architecture test. A passing unit test on the service layer is not sufficient evidence
   that a role boundary holds.
7. **Synthetic data only.** Every seed row, fixture, and example payload is fabricated. Never reference
   real Virtusa or customer data.

## Module Map

| Module | Path | Spec | CLAUDE.md |
|---|---|---|---|
| User Management | `src/main/java/com/marketscope/user/` | `specs/user-management_spec.md` | `src/main/java/com/marketscope/user/CLAUDE.md` |
| Stock Catalog | `src/main/java/com/marketscope/catalog/` | `specs/stock-catalog_spec.md` | `src/main/java/com/marketscope/catalog/CLAUDE.md` |
| Watchlist | `src/main/java/com/marketscope/watchlist/` | `specs/watchlist_spec.md` | `src/main/java/com/marketscope/watchlist/CLAUDE.md` |
| Order | `src/main/java/com/marketscope/order/` | `specs/order_spec.md` | `src/main/java/com/marketscope/order/CLAUDE.md` |
| Portfolio | `src/main/java/com/marketscope/portfolio/` | `specs/portfolio_spec.md` | `src/main/java/com/marketscope/portfolio/CLAUDE.md` |
| Analytics | `src/main/java/com/marketscope/analytics/` | `specs/analytics_spec.md` | `src/main/java/com/marketscope/analytics/CLAUDE.md` |
| Domain (shared rules) | `src/main/java/com/marketscope/domain/` | (referenced from all feature specs) | `src/main/java/com/marketscope/domain/CLAUDE.md` |
| Frontend | `frontend/` | (UI evidence, §7.2) | `frontend/CLAUDE.md` |
| Architecture tests | `tests/architecture/` | `specs/app_spec.md` §4 | — |

See `AGENTS.md` for the full agent/skill/hook/command index — that file is a table of contents only and
should not duplicate behavioral detail that belongs here or in a module `CLAUDE.md`.

## Build & Test Commands

```bash
./mvnw spring-boot:run        # run the app locally with seed data
./mvnw test                    # unit + architecture tests
./mvnw verify                  # full verify including coverage gate
cd frontend && npm start       # run the React frontend
```

## Tech Stack

Java 21 + Spring Boot 3 (backend), React (frontend), H2 in-memory by default / MySQL-compatible schema
for parity, Maven, JUnit 5 + ArchUnit, Playwright (UI/E2E + MCP), GitLab CI.
