# Feature Spec — Watchlist

`specs/watchlist_spec.md` · Module: `watchlist` · ACs: AC-04, AC-05

## Purpose

Customer-curated lists of symbols to monitor. Bounded per customer; mutations are atomic.

## Domain Model

```
Watchlist {
  id: UUID
  ownerId: UUID            // the customer who owns it
  name: String
  symbols: Set<String>      // at least 1 symbol enforced at creation
  createdAt: Instant
  updatedAt: Instant
}
```

## Endpoints

| Method | Path | Role | Description |
|---|---|---|---|
| GET | `/api/watchlists` | CUSTOMER | List own watchlists |
| POST | `/api/watchlists` | CUSTOMER | Create (name + ≥1 symbol) |
| PATCH | `/api/watchlists/{id}` | CUSTOMER | Rename and/or add/remove symbols (atomic) |
| DELETE | `/api/watchlists/{id}` | CUSTOMER | Delete own watchlist |

## Acceptance Criteria

### AC-04 — Create with name + ≥1 symbol; max 10 per customer

```
Given a customer who already owns 10 watchlists
When  POST /api/watchlists is called with a valid name and symbol
Then  the request is rejected with 409 and WatchlistLimitExceededException
And   no row is created

Given a customer who owns fewer than 10 watchlists
When  POST /api/watchlists is called with a name and an empty symbol set
Then  the request is rejected with 400 — at least one symbol is required
```

### AC-05 — Atomic updates; partial failure raises WatchlistUpdateException

```
Given a watchlist owned by the calling customer
And   an update request that both renames the watchlist and adds two symbols,
      one of which does not exist in the stock catalog
When  PATCH /api/watchlists/{id} is called
Then  the entire operation is rejected with WatchlistUpdateException
And   neither the rename nor the valid symbol addition is persisted
      (verified by re-fetching the watchlist in the test and asserting it is unchanged)
```

Edge cases:
- A customer attempting to PATCH/DELETE another customer's watchlist → 403/404 (do not leak existence;
  return 404).
- Removing the last symbol from a watchlist via PATCH → 400 (a watchlist must always have ≥1 symbol;
  delete the whole watchlist instead).

## Notes for the Generator Agent

`AC-05`'s atomicity must be implemented as a single `@Transactional` service method that validates the
*entire* requested symbol set against the catalog **before** applying any mutation — not a loop that
applies symbols one at a time and rolls back on failure. The `watchlist-validator` skill (see
`.claude/skills/`) exists specifically to centralize this validate-then-apply pattern so it isn't
reimplemented inconsistently across endpoints.
