# Knowledge Deposits — MarketScope

Recurring mistakes (or near-misses caught during review) encoded back into rules, hooks, or skills, so
the same class of error doesn't need to be caught by manual review a second time.

| Date / Sprint | Mistake Observed | Encoded Into |
|---|---|---|
| Early sprint (schema scaffold) | An already-applied Flyway migration was edited in place, breaking checksum validation. | NFR-05 ("migrations are append-only") in `specs/app_spec.md`, plus `tests/architecture/MigrationAppendOnlyTest.java` scanning every migration file for destructive SQL patterns. |
| Watchlist feature sprint | An early draft of the PATCH endpoint applied symbol additions and removals in a loop with per-item `save()` calls — a failure partway through the loop left a half-updated watchlist (violating AC-05 before the validator existed). | Extracted into the `watchlist-validator` skill's validate-then-apply pattern: resolve the full target state, validate it completely, then persist once. |
| Portfolio feature sprint | The analytics module's first draft recomputed holdings independently from the portfolio module's logic, using slightly different rounding on the weighted-average calculation, producing a P&L figure that disagreed by a cent between the two endpoints in one test fixture. | Centralized into `HoldingsResolver` + `PnlCalculator` (domain layer), consumed identically by both `PortfolioService` and `AnalyticsService` — see `src/main/java/com/marketscope/analytics/CLAUDE.md`'s explicit instruction not to reimplement holdings resolution. |
| Order feature sprint | A draft of `OrderService` called `order.setStatus(...)` directly in two places instead of routing through `OrderLifecyclePolicy`, which would have allowed an untested transition path to slip through. | `.claude/hooks/executed-order-immutability-check.sh` (blocks direct setter calls outside the designated transition path) and `tests/architecture/ExecutedOrderImmutabilityTest.java` (structurally asserts only `OrderService`/`Order`/`OrderLifecyclePolicy` may call `transitionTo`). |
| Funds-check implementation | An early version of the funds check converted the BigDecimal total cost to `double` purely for a debug log statement ("just for readability"), which is harmless in isolation but normalizes exactly the kind of incidental `double` usage NFR-01 exists to prevent. | `.claude/hooks/bigdecimal-money-check.sh` and the explicit note in `.claude/agents/order-lifecycle-agent.md`'s Non-Negotiables: "a `.doubleValue()` call purely for a log message is still a violation of the spirit of NFR-01." |

## Process Note

Each row above represents a case where the *first* implementation attempt either failed a test, failed
review, or (in the Flyway case) failed at runtime — and rather than just fixing the immediate instance,
the fix was generalized into something that prevents the same category of mistake automatically next
time (a hook, an architecture test, or a shared domain class). This is the intended feedback loop between
the Generator/Evaluator harness cycle and the project-specific substrate: the substrate should get
stricter over the project's lifetime, not stay static.
