---
name: portfolio-pnl-calculator
description: >
  Centralized BigDecimal weighted-average buy price and P&L percentage math, used by both
  the portfolio module (AC-09) and the analytics module (AC-10). Use whenever implementing
  or modifying any computation involving average buy price, total invested, current value,
  absolute P&L, or percent P&L, so the two call sites can never silently diverge in formula,
  rounding mode, or scale.
---

# portfolio-pnl-calculator

## When to use this skill

Any time code needs to turn a customer's `EXECUTED` order history into holdings, valuation, or P&L
figures — for the portfolio endpoint (AC-09) or the daily gainers/losers endpoint (AC-10).

## Conventions (binding across both call sites)

- **Currency amounts:** scale 2, `RoundingMode.HALF_UP`.
- **Percentages:** scale 4, `RoundingMode.HALF_UP`.
- **All arithmetic:** `BigDecimal` only — `add`, `subtract`, `multiply`, `divide` (with explicit scale +
  rounding mode on every `divide` call; never call the no-arg `divide` that can throw
  `ArithmeticException` on a non-terminating decimal expansion).

## Formulas

```
averageBuyPrice (weighted, BUY fills only):
  Σ(fillQuantity_i × fillPrice_i) / Σ(fillQuantity_i)   for all EXECUTED BUY orders on this symbol

  On a SELL fill: reduce quantity proportionally; averageBuyPrice of the REMAINING shares is unchanged
  (do not recompute the average down — a sell doesn't change what you paid for what's left).

totalInvested (per symbol) = quantity × averageBuyPrice
totalInvested (portfolio)  = Σ totalInvested across all held symbols

currentValue (per symbol) = quantity × currentQuote
currentValue (portfolio)  = Σ currentValue across all held symbols

absolutePnl = currentValue − totalInvested

percentPnl =
  0                                          if totalInvested == 0
  (absolutePnl / totalInvested) × 100        otherwise, scale 4, HALF_UP

dailyPercentChange (per symbol, for AC-10's gainers/losers ranking) =
  (currentQuote − previousCloseQuote) / previousCloseQuote × 100
```

## Anti-patterns to avoid

- Computing `percentPnl` with a naive `/` that can throw on `totalInvested = 0` — always guard first.
- Implementing this formula a second time in the analytics module "because it's a slightly different
  context." It is not a different context — analytics ranks the same per-symbol numbers portfolio
  reports; both must call this skill's logic, not parallel reimplementations.
- Mixing scale-2 and scale-4 BigDecimals in a single comparison or arithmetic chain without an explicit
  `setScale` — silent scale mismatches are a common source of subtly-wrong test failures.

## Reference Signature

```java
public class PnlCalculator {
    public Holding computeHolding(String symbol, List<ExecutedFill> fills, BigDecimal currentQuote);
    public PortfolioSummary computeSummary(List<Holding> holdings);
    public BigDecimal dailyPercentChange(BigDecimal currentQuote, BigDecimal previousCloseQuote);
}
```
