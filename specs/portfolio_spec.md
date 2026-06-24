# Feature Spec — Portfolio

`specs/portfolio_spec.md` · Module: `portfolio` · AC: AC-09

## Purpose

Derived, read-only portfolio valuation computed from the append-only order history plus the current
simulated quote feed. Never a separately-mutable cache — see business-case.md §4 rule 6.

## Derived Model (not a persisted entity — computed on read)

```
PortfolioSummary {
  customerId: UUID
  holdings: List<Holding>
  totalInvested: BigDecimal
  currentValue: BigDecimal
  absolutePnl: BigDecimal      // currentValue - totalInvested
  percentPnl: BigDecimal       // (absolutePnl / totalInvested) * 100, scale 4, HALF_UP
}

Holding {
  symbol: String
  quantity: BigDecimal          // net of all EXECUTED BUY/SELL orders for this symbol
  averageBuyPrice: BigDecimal   // weighted average of EXECUTED BUY fills only
  currentQuote: BigDecimal
  currentValue: BigDecimal      // quantity * currentQuote
}
```

## Endpoints

| Method | Path | Role | Description |
|---|---|---|---|
| GET | `/api/portfolio` | CUSTOMER | Current holdings + summary stats |

## Acceptance Criteria

### AC-09 — Portfolio endpoint returns total_invested, current_value, absolute_pnl, percent_pnl

```
Given a customer with two EXECUTED BUY orders for symbol ACME
      (50 shares @ 10.00, then 50 shares @ 12.00) and a current quote of 14.00
When  GET /api/portfolio is called
Then  the ACME holding shows quantity = 100, averageBuyPrice = 11.00
And   totalInvested = 1100.00
And   currentValue = 1400.00
And   absolutePnl = 300.00
And   percentPnl ≈ 27.2727 (scale 4, HALF_UP rounding, BigDecimal throughout)
```

Edge cases:
- `totalInvested = 0` (no executed orders yet) → `percentPnl` must return `0` rather than throwing a
  divide-by-zero; this guard belongs in `domain/portfolio/PnlCalculator.java`, not duplicated per-caller.
- PENDING/CANCELLED/REJECTED orders never contribute to holdings or `totalInvested` — only `EXECUTED`
  orders do.
- SELL fills reduce quantity and `totalInvested` proportionally (using the existing weighted average buy
  price for the reduced portion), they do not change `averageBuyPrice` of the remaining shares.

## Notes for the Generator Agent

This is the highest-risk module for floating-point creep (NFR-01). The `portfolio-pnl-calculator` skill
should be the *only* place weighted-average and P&L percentage math is implemented; every call site
(portfolio endpoint, analytics endpoint) delegates to it rather than reimplementing the formula.
