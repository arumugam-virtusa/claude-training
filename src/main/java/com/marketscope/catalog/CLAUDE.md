# CLAUDE.md — catalog module

Spec: `specs/stock-catalog_spec.md` · AC: AC-03

## Module-Specific Rules

- `StockRepository` must not expose any method capable of issuing a hard `DELETE` against the `stocks`
  table. The only "removal" path is `markDeleted(UUID id)`, which performs an `UPDATE status = 'DELETED'`.
  This is asserted by an ArchUnit test, not left to code review discipline alone.
- `GET /api/stocks` defaults to excluding `DELETED` rows; `includeDeleted=true` is the only way to see
  them, and that flag is available to both roles (browsing deleted history isn't sensitive — it's the
  deletion mechanism itself that's restricted to ADMIN).
- Symbol uniqueness is case-insensitive (`ACME` and `acme` are the same symbol) — normalize to uppercase
  at the service boundary before any repository lookup or write.

## Package Boundaries

`catalog.controller` → `catalog.service` → `catalog.repository`. The simulated market feed
(`domain.marketdata.MarketDataFeed`) is read by `catalog.service` to populate `lastQuote` on a scheduled
tick; `catalog.controller` never calls `MarketDataFeed` directly.
