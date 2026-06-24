# CLAUDE.md — order module

Spec: `specs/order_spec.md` · ACs: AC-06, AC-07, AC-08

## Module-Specific Rules

- This is the most heavily-guarded module in the repo. `OrderStatus` transitions are governed exclusively
  by `OrderStatus.canTransitionTo(OrderStatus)` — an explicit transition table, not scattered `if`s. Any
  service code that mutates `Order.status` must first call this method and throw
  `InvalidOrderStateException` if it returns `false`.
- Once `status == EXECUTED`, no field on the `Order` entity may be mutated again, ever — not `status`,
  not `resolvedAt`, not anything. This is checked by `tests/architecture/ExecutedOrderImmutabilityTest.java`
  and by the `executed-order-immutability-check.sh` hook on every commit touching this package.
- The funds check (AC-08) and the (non-graded but required-for-consistency) holdings check on SELL both
  use `BigDecimal.compareTo`, never `equals` for numeric comparison and never any primitive `double`
  conversion at any point in the comparison chain.
- `createdAt` and `resolvedAt` are server-set `Instant.now()` values; reject (ignore, don't error) any
  client-supplied value for either field in the request DTO.

## Package Boundaries

`order.controller` → `order.service` → `order.repository`, plus read-only calls to `user.service` (funds
check) and `catalog.service` (current quote lookup). `order` must never be depended on by `user` or
`catalog` (one-directional).
