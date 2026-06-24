# Feature Spec — Stock Catalog

`specs/stock-catalog_spec.md` · Module: `catalog` · AC: AC-03

## Purpose

Admin-managed reference data for tradable symbols. Browsing is open to all authenticated users; mutation
is ADMIN-only.

## Domain Model

```
Stock {
  id: UUID
  symbol: String (unique, e.g. "ACME")
  companyName: String
  sector: String
  exchange: String
  status: StockStatus { ACTIVE, DELETED }   // soft-delete only, never hard-deleted
  lastQuote: BigDecimal                      // updated by the simulated market feed tick
  updatedAt: Instant
}
```

## Endpoints

| Method | Path | Role | Description |
|---|---|---|---|
| GET | `/api/stocks` | CUSTOMER, ADMIN | Search/list (filter by symbol, sector, exchange) |
| GET | `/api/stocks/{symbol}` | CUSTOMER, ADMIN | Detail |
| POST | `/api/admin/stocks` | ADMIN | Create symbol |
| PUT | `/api/admin/stocks/{id}` | ADMIN | Update symbol metadata |
| DELETE | `/api/admin/stocks/{id}` | ADMIN | Soft-delete (status → DELETED) |

## Acceptance Criteria

### AC-03 — Full ADMIN CRUD; delete is a soft status transition, never a row deletion

```
Given an authenticated ADMIN
When  DELETE /api/admin/stocks/{id} is called
Then  the Stock row's status becomes DELETED
And   the row still exists in the database (verified by direct repository query in the test,
      not just via the API)
And   GET /api/stocks no longer returns it by default
And   GET /api/stocks?includeDeleted=true still returns it for audit purposes
```

Edge cases:
- Duplicate symbol on create → 409.
- CUSTOMER calling any `/api/admin/stocks/**` endpoint → 403 (verified by
  `tests/architecture/RoleBoundaryTest.java`).
- Update on a `DELETED` symbol → 409 (must be reactivated via a dedicated reactivate transition first;
  reactivation is intentionally out of scope for this capstone — document as a known limitation in
  `docs/knowledge-deposits.md` if encountered).

## Notes for the Generator Agent

- `Stock.status` must never be backed by a column that supports a hard `DELETE` SQL statement from the
  repository layer for this entity. Encode this as a repository method whitelist, not just a convention —
  the `archtest-author` skill should produce an ArchUnit test asserting `StockRepository` has no method
  named `delete*` that isn't `markDeleted(...)`.
