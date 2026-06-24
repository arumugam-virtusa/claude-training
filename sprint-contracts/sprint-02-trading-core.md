# Sprint Contract 2 — Watchlist + Order + Portfolio/Analytics

**Status:** Completed
**Driven through:** Claude Harness Engine Generator → Evaluator loop
**Scope:** `specs/watchlist_spec.md` (AC-04, AC-05), `specs/order_spec.md` (AC-06/07/08),
`specs/portfolio_spec.md` (AC-09), `specs/analytics_spec.md` (AC-10)

## Goals

1. Implement `domain.watchlist` (`WatchlistLimitPolicy`) and the `watchlist-validator` skill's
   validate-then-apply pattern; wire into `WatchlistService`.
2. Implement `domain.order` (`OrderStatus`, `OrderLifecyclePolicy`, `FundsCheckPolicy`) and the
   `order-lifecycle-agent`'s owned `OrderService`.
3. Implement `domain.portfolio` (`HoldingsResolver`, `PnlCalculator`) and the `portfolio-stats-agent`'s
   owned `PortfolioService` + `AnalyticsService`, sharing `HoldingsResolver` between the two.
4. Extend the architecture test suite with `ExecutedOrderImmutabilityTest`, `BigDecimalMoneyTest`,
   `MigrationAppendOnlyTest`.

## Acceptance Gate

- `WatchlistValidatorTest`, `WatchlistControllerTest` green (AC-04, AC-05).
- `OrderStatusTest`, `OrderLifecyclePolicyTest`, `FundsCheckPolicyTest`, `OrderControllerTest` green
  (AC-06, AC-07, AC-08).
- `HoldingsResolverTest`, `PnlCalculatorTest`, `PortfolioControllerTest`, `AnalyticsControllerTest`
  green (AC-09, AC-10).
- All 5 architecture test classes green.
- Coverage gate maintained at ≥60%.

## Generator → Evaluator Cycle Log (summary)

1. **Generator pass 1:** implemented watchlist PATCH as a sequential loop over add/remove operations
   with per-item persistence.
2. **Evaluator pass 1:** flagged AC-05 violation — a mid-loop failure would leave a half-applied
   watchlist. Recommended a validate-then-apply skill rather than a per-endpoint fix (this became
   `watchlist-validator`).
3. **Generator pass 2:** extracted `WatchlistValidator`, rewired `WatchlistService.update` to
   resolve-validate-then-apply atomically.
4. **Generator pass 1 (order module):** implemented `OrderService` with direct `order.setStatus(...)`
   calls scattered across `placeOrder`/`cancel`/a planned future `execute` method.
5. **Evaluator pass 1:** flagged that this bypasses any single point of transition validation — flagged
   as a future AC-07 risk even though tests happened to pass for the cases written so far. Recommended
   the explicit transition-table pattern now in `OrderStatus`/`OrderLifecyclePolicy`.
6. **Generator pass 2:** refactored to `OrderStatus.canTransitionTo(...)` + `OrderLifecyclePolicy`,
   `Order.transitionTo(...)` as the sole mutation point.
7. **Generator pass 1 (analytics module):** implemented its own private holdings-reduction logic
   independently of the portfolio module's (not-yet-extracted) equivalent.
8. **Evaluator pass 1:** flagged a 1-cent disagreement between portfolio and analytics P&L figures in
   a test fixture with three fills — root-caused to differing rounding order between the two
   independent implementations. Recommended extraction into the shared `HoldingsResolver`/
   `PnlCalculator` domain classes (see `docs/knowledge-deposits.md` for this incident's full writeup).
9. **Generator pass 2:** extracted the shared domain classes; both modules now call the same code path.
10. **Evaluator pass 2:** all targeted tests green; the two modules' P&L figures now agree by
    construction (single source of computation) rather than by coincidence. PR opened and merged.

See `specs/reviews/sprint-02-review.md` for the full evaluator output.
