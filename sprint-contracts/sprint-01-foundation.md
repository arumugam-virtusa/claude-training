# Sprint Contract 1 — Foundation: User Management + Stock Catalog

**Status:** Completed
**Driven through:** Claude Harness Engine Generator → Evaluator loop
**Scope:** `specs/user-management_spec.md` (AC-01, AC-02), `specs/stock-catalog_spec.md` (AC-03)

## Goals

1. Stand up the project skeleton: `pom.xml`, `application.yml`, Flyway migration baseline.
2. Implement the `domain.user` package: `Role`, `AccountStatus`, `LastAdminGuard`.
3. Implement the `user` module end-to-end: entity, repository, service, controller, DTOs.
4. Implement the `catalog` module end-to-end, including the soft-delete invariant (AC-03) and the
   `SimulatedMarketDataFeed` stub.
5. Establish the architecture test suite's first three rules (layering, role boundary, soft-delete-only)
   so every subsequent sprint inherits a working CI gate.

## Acceptance Gate

- `OrderStatusTest`-equivalent unit coverage for this sprint's scope: `LastAdminGuardTest` green.
- `AuthControllerTest`, `AdminUserControllerTest`, `AdminStockControllerTest` green.
- `tests/architecture/LayeringRuleTest`, `RoleBoundaryTest`, `SoftDeleteOnlyTest` green.
- `./mvnw verify` passes including the JaCoCo gate.

## Generator → Evaluator Cycle Log (summary)

1. **Generator pass 1:** scaffolded `User`, `Stock` entities and naive CRUD services without the
   `LastAdminGuard`/soft-delete invariants yet.
2. **Evaluator pass 1:** flagged that `StockService.delete(...)` called `stockRepository.deleteById(...)`
   directly — a hard delete, violating AC-03. Flagged that role-change had no last-admin protection.
3. **Generator pass 2:** introduced `Stock.markDeleted()` + `StockRepository`'s deliberate absence of a
   delete-capable method; introduced `LastAdminGuard` and wired it into `RoleChangeService`.
4. **Evaluator pass 2:** all targeted tests green; architecture tests for soft-delete-only and role
   boundary added and passing. PR opened and merged via `--no-ff`.

See `specs/reviews/sprint-01-review.md` for the full evaluator output.
