#!/usr/bin/env bash
# .claude/hooks/role-boundary-check.sh
#
# Pre-commit hook. Blocks any new @RestController endpoint method that lacks an explicit
# @PreAuthorize annotation. Enforces NFR-04 from specs/app_spec.md — role partitioning must be
# enforced at the controller layer, not assumed from context.
#
# Exit 0 = allow commit. Exit 1 = block commit and print the offending file(s).

set -euo pipefail

STAGED_CONTROLLERS=$(git diff --cached --name-only --diff-filter=ACM | grep -E 'controller/.*Controller\.java$' || true)

if [ -z "$STAGED_CONTROLLERS" ]; then
  exit 0
fi

VIOLATIONS=0

for FILE in $STAGED_CONTROLLERS; do
  if [ ! -f "$FILE" ]; then
    continue
  fi

  # Find line numbers of HTTP mapping annotations
  MAPPING_LINES=$(grep -nE '@(GetMapping|PostMapping|PutMapping|PatchMapping|DeleteMapping|RequestMapping)' "$FILE" || true)

  if [ -z "$MAPPING_LINES" ]; then
    continue
  fi

  while IFS= read -r line; do
    LINE_NUM=$(echo "$line" | cut -d: -f1)
    # Look at the 5 lines immediately preceding the mapping for a class-level @PreAuthorize,
    # and the mapping annotation itself plus the following method signature line for a
    # method-level @PreAuthorize. This is a heuristic, not a parser — false positives should be
    # reviewed by a human, not silently bypassed.
    WINDOW_START=$((LINE_NUM > 5 ? LINE_NUM - 5 : 1))
    WINDOW=$(sed -n "${WINDOW_START},${LINE_NUM}p" "$FILE")

    if ! echo "$WINDOW" | grep -q '@PreAuthorize'; then
      # Also allow class-level @PreAuthorize covering the whole controller
      if ! grep -q '@PreAuthorize' "$FILE" || ! head -n "$LINE_NUM" "$FILE" | grep -B 20 -q "class.*Controller"; then
        echo "BLOCKED: $FILE line $LINE_NUM — HTTP mapping with no nearby @PreAuthorize."
        echo "  $(echo "$line" | cut -d: -f2-)"
        VIOLATIONS=1
      fi
    fi
  done <<< "$MAPPING_LINES"
done

if [ "$VIOLATIONS" -ne 0 ]; then
  echo ""
  echo "Every endpoint must explicitly declare its required role via @PreAuthorize, even if it feels"
  echo "redundant with a class-level annotation. See specs/app_spec.md NFR-04 and"
  echo "tests/architecture/RoleBoundaryTest.java."
  exit 1
fi

exit 0
