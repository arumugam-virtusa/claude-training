#!/usr/bin/env bash
# .claude/hooks/bigdecimal-money-check.sh
#
# Pre-commit hook. Blocks introduction of float/double on any field or method whose name
# suggests it carries price, quantity, or P&L data. Enforces NFR-01 from specs/app_spec.md.

set -euo pipefail

DIFF="$(git diff --cached -U0 -- '*.java')"
VIOLATIONS=0

# Match: float/double field or param declarations with a money/quantity/pnl-suggestive name
PATTERN='\b(float|double)\s+\w*(price|quantity|qty|amount|cash|pnl|value|invested|total|cost)\w*\b'

if echo "$DIFF" | grep -iE "^\+.*${PATTERN}" >/dev/null; then
  echo "BLOCKED: float/double used on what looks like a money/quantity/P&L field."
  echo "$DIFF" | grep -iE "^\+.*${PATTERN}"
  VIOLATIONS=1
fi

if [ "$VIOLATIONS" -ne 0 ]; then
  echo ""
  echo "All price/quantity/P&L computation must use BigDecimal — see specs/app_spec.md NFR-01."
  echo "If this is a false positive (e.g. a UI-only display field unrelated to authoritative"
  echo "computation), rename it to remove the misleading suffix and re-run."
  exit 1
fi

exit 0
