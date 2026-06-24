# CLAUDE.md — analytics module

Spec: `specs/analytics_spec.md` · AC: AC-10

## Module-Specific Rules

- Customer-scoped daily gainers/losers (AC-10) must call the same `HoldingsResolver` domain service that
  `portfolio` uses — do not write a second holdings-reduction implementation here. If the two modules ever
  need slightly different holdings semantics, that's a spec change to `specs/analytics_spec.md` and
  `specs/portfolio_spec.md` together, discussed explicitly, not an organic drift.
- ADMIN-scoped platform statistics (`/api/admin/analytics/orders`) is internal-only tooling per
  business-case.md §6.2 — partition this endpoint with `@PreAuthorize("hasRole('ADMIN')")` the same as
  every other admin endpoint, and cover it in `RoleBoundaryTest`.
- "Previous close" comes from `MarketDataFeed`'s stored prior-tick snapshot, not recomputed from order
  history — the market feed stub is the single source of truth for quote history in this system.

## Package Boundaries

`analytics.controller` → `analytics.service` → (read-only) `domain.portfolio.HoldingsResolver`,
`domain.marketdata.MarketDataFeed`, `order.repository` (for admin-scoped order statistics only).
