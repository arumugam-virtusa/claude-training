---
description: Cross-reference every AC-NN identifier in specs/ against test files and report coverage gaps
---

# /ac-coverage-report

Produces a coverage table showing, for every AC-NN mentioned across `specs/*.md`, whether at least one
test method in `src/test/java/` is tagged with that identifier (via `@Tag("AC-NN")` or a
`@DisplayName` containing `AC-NN:`).

## Steps

1. Scan `specs/*.md` for every `### AC-NN` heading; build the full list of AC IDs that must have
   coverage (AC-01 through AC-10 per the current root spec, but re-scan rather than hardcoding, since
   future feature specs may add more).
2. Scan `src/test/java/**/*.java` for `@Tag("AC-NN")` and `@DisplayName(...)` annotations referencing an
   AC ID.
3. Output a markdown table: `AC ID | Spec File | Covered? | Test File(s)`.
4. For any AC ID with zero matching tests, flag it prominently at the top of the output — this is a
   rubric-relevant gap (rubric §7.4: "every spec AC has at least 1 corresponding test").
5. Do not modify any file — this command is read-only/reporting. If gaps are found, suggest invoking the
   relevant feature-owning agent (`order-lifecycle-agent` for order ACs, `portfolio-stats-agent` for
   portfolio/analytics ACs, `tester` agent otherwise) to close them, but let the user/agent decide whether
   to act on the suggestion.
