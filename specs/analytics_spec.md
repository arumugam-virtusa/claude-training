# Feature Spec — Analytics

`specs/analytics_spec.md` · Module: `analytics` · AC: AC-10

## Purpose

Daily statistics derived from a customer's own holdings (customer-scoped) plus platform-wide order
statistics for ADMIN (internal scope, §6.2 of the business case).

## Endpoints

| Method | Path | Role | Description |
|---|---|---|---|
| GET | `/api/analytics/daily` | CUSTOMER | Top 5 gainers / losers within own holdings |
| GET | `/api/admin/analytics/orders` | ADMIN | Daily order volume by status, most-traded symbols |

## Acceptance Criteria

### AC-10 — Daily statistics returns top 5 gainers and top 5 losers from own holdings

```
Given a customer holding 7 symbols with varying daily percent change
      (computed as (currentQuote - previousCloseQuote) / previousCloseQuote)
When  GET /api/analytics/daily is called
Then  the response's gainers list contains at most 5 symbols, sorted descending by daily percent change
And   the response's losers list contains at most 5 symbols, sorted ascending by daily percent change
And   a symbol with zero net holdings (fully sold) is excluded from both lists
```

Edge cases:
- Customer holds fewer than 5 symbols → both lists are shorter than 5, never padded with placeholder
  entries.
- A symbol with unchanged price (0.00% change) appears in neither list once both lists are full at rank 5,
  but can appear if either list has fewer than 5 entries.
- `previousCloseQuote` comes from the simulated market feed's stored prior-tick snapshot
  (`MarketDataFeed` stub), not recomputed from order history.

## Notes for the Generator Agent

This endpoint must reuse the same holdings-resolution logic as the `portfolio` module (do not duplicate
the EXECUTED-orders-to-holdings reduction) — both should call the same `HoldingsResolver` domain service
so the two endpoints can never silently disagree about what a customer currently holds.
