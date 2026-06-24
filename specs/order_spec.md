# Feature Spec — Order

`specs/order_spec.md` · Module: `order` · ACs: AC-06, AC-07, AC-08

## Purpose

Stubbed-execution order placement and lifecycle management. This is the module with the tightest
correctness requirements in the platform — see NFR-01 and NFR-02.

## Domain Model

```
Order {
  id: UUID
  customerId: UUID
  symbol: String
  side: OrderSide { BUY, SELL }
  type: OrderType { MARKET, LIMIT }
  limitPrice: BigDecimal | null        // required if type = LIMIT, null if MARKET
  quantity: BigDecimal                  // BigDecimal, not int — fractional shares allowed
  status: OrderStatus { PENDING, EXECUTED, CANCELLED, REJECTED }
  quoteAtExecution: BigDecimal | null   // set only on EXECUTED
  createdAt: Instant                    // server-set, immutable once written
  resolvedAt: Instant | null            // set on EXECUTED/CANCELLED/REJECTED, immutable once written
}
```

## State Machine (binding — NFR-02)

```
        ┌──────────┐
        │ PENDING  │ (initial state on creation)
        └────┬─────┘
   ┌─────────┼─────────┐
   ▼         ▼         ▼
EXECUTED  CANCELLED  REJECTED
 (terminal, immutable — no further transition, no field mutation)
```

Any transition not explicitly drawn above — including any transition *out of* a terminal state — raises
`InvalidOrderStateException`.

## Endpoints

| Method | Path | Role | Description |
|---|---|---|---|
| POST | `/api/orders` | CUSTOMER | Place a BUY/SELL market or limit order |
| GET | `/api/orders` | CUSTOMER | List own orders |
| POST | `/api/orders/{id}/cancel` | CUSTOMER | Cancel own PENDING order |
| GET | `/api/admin/orders` | ADMIN | Platform-wide order view (for analytics/audit) |

## Acceptance Criteria

### AC-06 — Placing an order creates it PENDING with a server-side timestamp

```
Given an authenticated customer and a valid order request
When  POST /api/orders is called
Then  an Order row is created with status = PENDING
And   createdAt is set by the server, ignoring any client-supplied timestamp
```

### AC-07 — Lifecycle transitions are enforced; invalid transitions raise InvalidOrderStateException

```
Given an Order in status EXECUTED
When  a cancel is attempted on it
Then  InvalidOrderStateException is raised
And   the Order row is unchanged (no field, including resolvedAt, is modified)
```

This must be tested both as a direct unit test of `OrderLifecyclePolicy` and as an architecture test
(`tests/architecture/ExecutedOrderImmutabilityTest.java`) asserting no service method can construct an
`UPDATE` against an `Order` row once `status = EXECUTED`.

### AC-08 — Insufficient funds rejects a BUY before it reaches PENDING-with-funds-committed state

```
Given a customer with available_cash = 500.00
And   a MARKET BUY order for 100 shares of a stock quoted at 10.00
When  the order is submitted (quote_price × quantity = 1000.00 > 500.00)
Then  InsufficientFundsException is raised
And   no Order row is persisted
And   available_cash is unchanged
```

Edge cases:
- Funds check must use `BigDecimal.multiply` and `BigDecimal.compareTo` — never `==`/`<`/`>` on a
  primitive `double` derived from the BigDecimal. This is the canonical case the
  `portfolio-pnl-calculator` skill and `password-hash-check.sh`-style guard hooks exist to catch (see
  `.claude/hooks/bigdecimal-money-check.sh`).
- LIMIT order funds check uses `limitPrice`, not the live quote, since a limit order may execute later at
  a different price than the live quote at submission time.
- SELL order funds check does not apply (no cash check on the sell side); instead a holdings-quantity
  check applies — selling more shares than currently held → `InsufficientHoldingsException` (documented
  here for completeness; not one of the 10 graded ACs but required for AC-09's portfolio math to remain
  consistent).

## Notes for the Generator Agent

The order state machine should be implemented as an explicit `enum`-driven transition table
(`OrderStatus.canTransitionTo(OrderStatus)`), not scattered `if` statements in the service — this is what
makes `InvalidOrderStateException` reliably raised for *every* invalid transition rather than only the ones
a developer happened to think to guard.
