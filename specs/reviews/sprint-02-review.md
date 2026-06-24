# Evaluator Review — Sprint 2 (Trading Core)

**Sprint contract:** `sprint-contracts/sprint-02-trading-core.md`
**Evaluated against:** `specs/watchlist_spec.md`, `specs/order_spec.md`, `specs/portfolio_spec.md`,
`specs/analytics_spec.md`

## Summary

| Check | Result |
|---|---|
| AC-04 tests present and passing | ✅ `WatchlistControllerTest`, `WatchlistLimitPolicyTest` |
| AC-05 tests present and passing | ✅ `WatchlistValidatorTest`, `WatchlistControllerTest` atomic-update cases |
| AC-06 tests present and passing | ✅ `OrderControllerTest.placingOrderSetsServerTimestamp` |
| AC-07 tests present and passing | ✅ `OrderStatusTest`, `OrderLifecyclePolicyTest`, `OrderControllerTest` (2 cancel scenarios) |
| AC-08 tests present and passing | ✅ `FundsCheckPolicyTest`, `OrderControllerTest` (2 funds scenarios) |
| AC-09 tests present and passing | ✅ `PnlCalculatorTest` (exact spec example), `PortfolioControllerTest` |
| AC-10 tests present and passing | ✅ `HoldingsResolverTest`, `AnalyticsControllerTest` |
| NFR-01 (BigDecimal only) | ✅ `BigDecimalMoneyTest` green; no float/double fields found in scope |
| NFR-02 (append-only orders) | ✅ `ExecutedOrderImmutabilityTest` green |
| Playwright MCP UI check | ✅ `tests/e2e/auth-and-watchlist.spec.js` run against both desktop-chromium and mobile-chromium projects; snapshots captured under `tests/e2e/snapshots/` |

## Findings Requiring Action (resolved before merge)

1. **[Resolved]** Watchlist PATCH originally applied changes in a per-item loop — a partial-failure
   risk for AC-05. Extracted into the `watchlist-validator` skill's validate-then-apply pattern.
   Re-verified: `WatchlistValidatorTest.partialFailureRejectsEntireUpdate` passes, and the controller-level
   equivalent in `WatchlistControllerTest.atomicUpdateRejectsPartialFailure` confirms the original
   watchlist is unchanged in the database after a rejected update.
2. **[Resolved]** Order status mutation was originally scattered as direct setter calls. Refactored to
   the `OrderStatus.canTransitionTo(...)` + `OrderLifecyclePolicy` + single `Order.transitionTo(...)`
   pattern. Re-verified: `ExecutedOrderImmutabilityTest` (architecture-level) and
   `OrderControllerTest.cancellingExecutedOrderIsRejected` (integration-level) both pass.
3. **[Resolved]** Analytics module's first draft independently reimplemented holdings reduction,
   producing a P&L figure that disagreed with the portfolio module by 1 cent in one fixture (3-fill
   case). Root-caused to rounding order; resolved by extracting `HoldingsResolver`/`PnlCalculator` into
   shared domain classes consumed identically by both modules. Re-verified: both `PortfolioControllerTest`
   and `AnalyticsControllerTest` now derive from the same domain call path; no further disagreement
   possible by construction. Full incident writeup: `docs/knowledge-deposits.md`.

## Coverage

JaCoCo line coverage for this sprint's scope (`watchlist`, `order`, `portfolio`, `analytics`,
`domain.watchlist`, `domain.order`, `domain.portfolio` packages): 81%, above the 60% project-wide gate.

## Verdict

**PASS — merged via PR with `--no-ff`.** All 10 functional ACs and all 8 NFRs now have passing,
AC-tagged or NFR-mapped test coverage. Capstone mandatory deliverables (§8.1) complete.
