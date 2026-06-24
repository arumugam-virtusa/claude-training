---
name: watchlist-validator
description: >
  Validate-then-apply logic for atomic watchlist mutations. Use whenever implementing or
  modifying watchlist create/update/delete behavior so that AC-05's atomicity guarantee
  (WatchlistUpdateException on any partial-failure scenario) is centralized in one place
  rather than reimplemented per-endpoint.
---

# watchlist-validator

## When to use this skill

Any time code needs to apply a multi-part change to a `Watchlist` — rename + add symbols + remove
symbols in a single request — and that change must succeed or fail as a whole (AC-05).

## Pattern

1. **Resolve the full target state first.** Compute what the watchlist's name and symbol set *would*
   look like after applying every requested change, without writing anything yet.
2. **Validate the target state against every rule simultaneously:**
   - Every symbol in the resulting set exists in the stock catalog and is not `DELETED`.
   - The resulting symbol set has at least 1 entry (never allow it to drop to 0 via PATCH).
   - The name, if changed, is non-blank and within length limits.
   - The watchlist still belongs to the calling customer (re-check ownership at apply time, not just at
     the controller's initial lookup, to guard against a race).
3. **If any check fails, throw `WatchlistUpdateException` and apply nothing.** Do not partially persist
   a rename while rejecting a symbol addition, or vice versa.
4. **Only if every check passes**, persist the full target state in a single `@Transactional` write.

## Anti-patterns to avoid

- Looping over individual symbol additions/removals and calling `save()` after each one. This is the
  exact bug AC-05 is designed to catch — a partial loop failure leaves a half-applied watchlist.
- Catching a persistence-layer exception and trying to "roll back" the in-memory parts of the change
  manually. Validate before any write happens; don't write-then-recover.
- Reimplementing this validation logic separately in `create` vs. `update` — both should call into the
  same validator with "current state" being empty for create.

## Reference Signature

```java
public WatchlistState validateAndResolve(
    WatchlistState currentState,   // empty/null for create
    WatchlistMutationRequest request,
    Set<String> validCatalogSymbols
) throws WatchlistUpdateException
```

Returns the fully-resolved target state if valid, or throws before any caller attempts a write.
