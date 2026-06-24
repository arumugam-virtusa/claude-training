---
description: Scaffold a new feature spec file from the MarketScope standard template
argument-hint: <feature-name> <module-name>
---

# /new-feature-spec

Creates `specs/$1_spec.md` following the structure used by the existing six feature specs
(`user-management_spec.md`, `stock-catalog_spec.md`, `watchlist_spec.md`, `order_spec.md`,
`portfolio_spec.md`, `analytics_spec.md`).

## Steps

1. Confirm the feature doesn't already have a spec file under `specs/`.
2. Create `specs/$1_spec.md` with these sections, in this order:
   - Title line with the file path, module name (`$2`), and a placeholder for AC IDs to fill in once
     assigned in `specs/app_spec.md` §6.
   - `## Purpose` — one paragraph.
   - `## Domain Model` — a fenced code block sketching the entity/value-object shape.
   - `## Endpoints` — a markdown table: Method, Path, Role, Description.
   - `## Acceptance Criteria` — one `### AC-NN — <short title>` subsection per criterion, each containing
     a fenced Given-When-Then block, followed by an "Edge cases" bullet list.
   - `## Notes for the Generator Agent` — implementation guidance specific to this feature (which skill
     to route through, which existing module not to duplicate logic from, etc).
3. Add the new module row to the table in `specs/app_spec.md` §3 (Module Map).
4. Add the new module's `CLAUDE.md` path under `src/main/java/com/marketscope/$2/CLAUDE.md` to the table
   in root `CLAUDE.md` §"Module Map", and create that file following the pattern of the existing
   per-module `CLAUDE.md` files (module-specific rules + package boundaries sections).
5. Do not assign AC-NN numbers yourself — flag in your response that AC numbering needs explicit
   confirmation against `specs/app_spec.md` §6 before any test is tagged, so numbering never collides
   with an existing AC.
