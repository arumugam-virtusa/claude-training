#!/usr/bin/env bash
# .claude/hooks/password-hash-check.sh
#
# Pre-commit hook. Blocks any staged diff that appears to log, print, or persist a plaintext
# password. Enforces NFR-03 from specs/app_spec.md.
#
# Exit 0 = allow commit. Exit 1 = block commit and print the offending line(s).

set -euo pipefail

DIFF="$(git diff --cached -U0)"
VIOLATIONS=0

# Pattern 1: logging statements that include a variable literally named "password"
if echo "$DIFF" | grep -E '^\+.*\b(log\.|logger\.|System\.out\.println|System\.err\.println).*\bpassword\b' -i | grep -v 'passwordHash' >/dev/null; then
  echo "BLOCKED: a log/print statement appears to reference a raw 'password' variable."
  echo "$DIFF" | grep -E '^\+.*\b(log\.|logger\.|System\.out\.println|System\.err\.println).*\bpassword\b' -i | grep -v 'passwordHash'
  VIOLATIONS=1
fi

# Pattern 2: a field/column declared as plaintext password storage
if echo "$DIFF" | grep -E '^\+.*\b(String|private|public)\s+password\s*[;=]' -i >/dev/null; then
  echo "BLOCKED: a field named exactly 'password' (not 'passwordHash') appears to be declared for storage."
  echo "Only passwordHash (bcrypt/argon2 output) may be persisted — see specs/user-management_spec.md."
  echo "$DIFF" | grep -E '^\+.*\b(String|private|public)\s+password\s*[;=]' -i
  VIOLATIONS=1
fi

if [ "$VIOLATIONS" -ne 0 ]; then
  echo ""
  echo "If this is a false positive (e.g. a DTO field that is immediately hashed and never logged or"
  echo "persisted as-is), rename the field to make that explicit (e.g. rawPassword) and re-run."
  exit 1
fi

exit 0
