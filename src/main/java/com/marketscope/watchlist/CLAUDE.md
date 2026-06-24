# CLAUDE.md — watchlist module

Spec: `specs/watchlist_spec.md` · ACs: AC-04, AC-05

## Module-Specific Rules

- All mutation (`create`, the combined rename/add/remove `PATCH`, `delete`) goes through
  `WatchlistService` methods annotated `@Transactional`. The PATCH handler validates the *entire*
  requested change set against the stock catalog and the 10-watchlist cap before applying anything —
  validate-then-apply, never apply-then-rollback-partially.
- Use the `watchlist-validator` skill (`.claude/skills/watchlist-validator/`) for the validate-then-apply
  logic rather than reimplementing it inline in the service — this keeps AC-05's atomicity guarantee in
  one place.
- `WatchlistUpdateException` is the only exception type a failed PATCH may surface to the controller;
  don't let a lower-level exception (e.g. a constraint violation) leak past the service boundary
  unwrapped, since the spec's AC-05 test asserts on this exception type specifically.

## Package Boundaries

`watchlist.controller` → `watchlist.service` → `watchlist.repository`, plus a read-only dependency on
`catalog.service` (to validate symbol existence) — this is the one permitted cross-module service-to-service
call in the system and must stay one-directional (catalog must never depend on watchlist).
