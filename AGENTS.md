# AGENTS.md

This file is a table of contents only. Behavioral detail for each agent/skill/hook/command lives in its
own definition file — do not duplicate it here.

## Agents — `.claude/agents/`

| Agent | Source | Purpose |
|---|---|---|
| `planner` | Harness foundation | Breaks a sprint contract into ordered implementation steps |
| `implementer` (renamed from `generator`) | Harness foundation | Writes production code/tests against the active spec |
| `reviewer` (renamed from `evaluator`) | Harness foundation | Validates implementation against AC IDs, architecture tests, Playwright MCP |
| `security-reviewer` | Harness foundation | Reviews PRs for auth, secrets, injection, logging hygiene |
| `tester` (renamed from `test-engineer`) | Harness foundation | Authors/maintains the test suite |
| `design-critic` | Harness foundation | Reviews UI/UX coherence |
| `ui-designer` | Harness foundation | Produces UI implementation from design intent |
| `portfolio-stats-agent` | Project-added | Owns portfolio + analytics P&L correctness end-to-end |
| `order-lifecycle-agent` | Project-added | Owns order state machine + funds-check correctness end-to-end |

## Skills — `.claude/skills/`

| Skill | Purpose |
|---|---|
| `crud-controller-scaffolder` | Generates controller/service/repository CRUD scaffolding consistent with the layered architecture rules |
| `watchlist-validator` | Centralized validate-then-apply logic for atomic watchlist mutations (AC-05) |
| `portfolio-pnl-calculator` | Centralized BigDecimal weighted-average and P&L percentage math (AC-09, AC-10) |
| `archtest-author` | Generates ArchUnit tests from the layering rules in `specs/app_spec.md` §4 |

## Commands — `.claude/commands/`

| Command | Purpose |
|---|---|
| `/new-feature-spec` | Scaffolds a new feature spec file from the standard template |
| `/ac-coverage-report` | Cross-references every AC-NN in `specs/` against test files, reports gaps |

## Hooks — `.claude/hooks/`

| Hook | Trigger | Purpose |
|---|---|---|
| `password-hash-check.sh` | pre-commit | Blocks any diff that logs or persists a plaintext password |
| `role-boundary-check.sh` | pre-commit | Blocks any new `@RestController` endpoint without an explicit `@PreAuthorize` |
| `executed-order-immutability-check.sh` | pre-commit | Blocks any code path that issues an UPDATE/SET against an Order where status could be EXECUTED |
| `bigdecimal-money-check.sh` | pre-commit | Blocks introduction of `float`/`double` on price/quantity/P&L fields |

## Sprint Contracts — `sprint-contracts/`

See individual contract files for the per-sprint scope; this directory itself has no index file by design
since contracts are dated and append-only.
