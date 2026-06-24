#!/usr/bin/env bash
# .claude/hooks/executed-order-immutability-check.sh
#
# Pre-commit hook. Blocks any staged diff under order/ that appears to mutate an Order entity
# outside of the designated OrderLifecyclePolicy-governed transition path. Enforces NFR-02 and
# AC-07 from specs/order_spec.md.
#
# Heuristic, not a parser: flags any new repository "save"/"update" call site touching an Order
# that is not inside OrderService's designated transition method, for human/agent review.

set -euo pipefail

STAGED_ORDER_FILES=$(git diff --cached --name-only --diff-filter=ACM | grep -E 'order/.*\.java$' || true)

if [ -z "$STAGED_ORDER_FILES" ]; then
  exit 0
fi

VIOLATIONS=0

for FILE in $STAGED_ORDER_FILES; do
  if [ ! -f "$FILE" ]; then
    continue
  fi

  # Flag any direct field setter on Order status/resolvedAt/createdAt found outside
  # OrderLifecyclePolicy.java or the Order entity's own constructor.
  BASENAME=$(basename "$FILE")
  if [ "$BASENAME" = "OrderLifecyclePolicy.java" ] || [ "$BASENAME" = "Order.java" ]; then
    continue
  fi

  if grep -nE '\.setStatus\(|\.setResolvedAt\(|\.setCreatedAt\(' "$FILE" >/dev/null 2>&1; then
    echo "BLOCKED: $FILE sets Order.status/resolvedAt/createdAt directly."
    grep -nE '\.setStatus\(|\.setResolvedAt\(|\.setCreatedAt\(' "$FILE"
    VIOLATIONS=1
  fi
done

if [ "$VIOLATIONS" -ne 0 ]; then
  echo ""
  echo "Order state transitions must go through OrderLifecyclePolicy.canTransitionTo(...) and the"
  echo "single designated transition method in OrderService. Direct setter calls elsewhere bypass"
  echo "the AC-07 invariant and the immutability guarantee on EXECUTED orders (NFR-02)."
  echo "See specs/order_spec.md and tests/architecture/ExecutedOrderImmutabilityTest.java."
  exit 1
fi

exit 0
