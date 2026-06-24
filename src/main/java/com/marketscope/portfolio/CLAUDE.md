# CLAUDE.md — portfolio module

Spec: `specs/portfolio_spec.md` · AC: AC-09

## Module-Specific Rules

- `PortfolioSummary` and `Holding` are computed on every read from the append-only `order` history plus
  the current quote — never persisted as a separately-updatable row. If you find yourself adding an
  `@Entity` for portfolio summary data, stop: that would create a second source of truth that can drift
  from the order ledger, which is exactly what business-case.md §4 rule 6 forbids.
- All weighted-average and percentage math goes through the `portfolio-pnl-calculator` skill — this
  module and `analytics` are the two call sites, and they must not diverge in rounding mode or scale.
  Use `RoundingMode.HALF_UP` and scale 4 for percentages, scale 2 for currency amounts, consistently.
- Zero-totalInvested must return `percentPnl = 0`, not throw, not return `null`, not return `NaN`-equivalent.

## Package Boundaries

`portfolio.controller` → `portfolio.service` → (read-only) `order.repository`, `catalog.service` for
current quotes, and `domain.portfolio.PnlCalculator`. `portfolio.repository` does not exist — there is
nothing for it to persist.
