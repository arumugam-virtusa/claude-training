# TDD Discipline — MarketScope

## Approach

Every domain rule and every AC in this repository is built red-green-refactor:

1. **Red.** Write the test first, tagged with the relevant `AC-NN` (e.g. `@Tag("AC-08")`), expressing the
   Given-When-Then scenario directly from the feature spec. Run it — confirm it fails for the *right*
   reason (the class/method doesn't exist yet, or the existing implementation doesn't satisfy the new
   case), not for an unrelated compile error.
2. **Green.** Implement the minimum code needed to make the test pass — usually a single domain
   policy method, occasionally a service-layer wiring change.
3. **Refactor.** Once green, look for duplication or a clearer expression of the rule (this is where
   the `portfolio-pnl-calculator` and `watchlist-validator` skills emerged — both were extracted *after*
   the first passing test revealed the same formula/pattern would be needed in a second call site).

Each agent (`order-lifecycle-agent`, `portfolio-stats-agent`, the generic `tester` agent for the
remaining modules) follows this cycle independently per their workflow section in
`.claude/agents/*.md`.

## Worked Example — AC-08 (Insufficient Funds)

**Red.** `FundsCheckPolicyTest.buyExceedingAvailableCashThrows()` was written first:

```java
@Test
void buyExceedingAvailableCashThrows() {
    BigDecimal price = new BigDecimal("10.00");
    BigDecimal quantity = new BigDecimal("100");
    BigDecimal availableCash = new BigDecimal("500.00");

    assertThrows(InsufficientFundsException.class,
        () -> policy.assertSufficientFunds(price, quantity, availableCash));
}
```

At this point, neither `FundsCheckPolicy` nor `InsufficientFundsException` existed. Running the test
failed with a compile error — the expected "red."

**Green.** `InsufficientFundsException` was created first (a small, obvious step), then
`FundsCheckPolicy.assertSufficientFunds`:

```java
public void assertSufficientFunds(BigDecimal price, BigDecimal quantity, BigDecimal availableCash) {
    BigDecimal totalCost = price.multiply(quantity);
    if (totalCost.compareTo(availableCash) > 0) {
        throw new InsufficientFundsException(totalCost, availableCash);
    }
}
```

Test passed. A second test, `buyExactlyAtAvailableCashIsAllowed` (the boundary case — cost *equal to*
available cash should be allowed, not rejected), was added next and immediately passed because
`compareTo(...) > 0` (strictly greater than) already had the correct boundary behavior — a case where
the refactor step was "nothing to change," which is itself a useful signal that the first implementation
got the boundary right on the first attempt.

**Refactor.** Once the SELL-side holdings check (`InsufficientHoldingsException`,
`assertSufficientHoldings`) needed near-identical compare-and-throw logic, the two methods were kept
side-by-side in the same `FundsCheckPolicy` class (not merged into one generic method) — the BUY and
SELL checks compare conceptually different things (cash vs. holdings) and forcing a shared abstraction
would have made the spec's Given-When-Then scenarios harder to trace 1:1 against the code.

**Integration test followed, not preceded, the unit test.** `OrderControllerTest.insufficientFundsRejectsOrder`
was written after `FundsCheckPolicyTest` was green, to confirm the policy is actually wired into
`OrderService.placeOrder` and surfaces as an HTTP 409 — the unit test proves the rule is *correct*, the
integration test proves the rule is *connected*.

## Test File Inventory (Red-Green-Refactor Evidence)

The following test files, committed across the project's git history (see PR history for the actual
commit-by-commit red/green sequence), demonstrate the pattern above for each AC:

- `OrderStatusTest`, `OrderLifecyclePolicyTest` — AC-07
- `FundsCheckPolicyTest` — AC-08
- `LastAdminGuardTest` — AC-02
- `WatchlistLimitPolicyTest`, `WatchlistValidatorTest` — AC-04, AC-05
- `HoldingsResolverTest`, `PnlCalculatorTest` — AC-09, AC-10
- Plus one Spring-context integration test per controller, confirming each domain rule is reachable
  over HTTP with the correct role boundary and HTTP status code.

## Coverage Gate

`pom.xml`'s JaCoCo plugin enforces a minimum 60% line coverage at the `BUNDLE` level
(`jacoco-maven-plugin`'s `check` goal, bound to the `test` phase) — `./mvnw verify` fails the build if
coverage drops below this floor, giving the red-green-refactor discipline a CI-enforced backstop beyond
manual review.
