# Post-Mortem — Flyway "Validate Failed" on Fresh H2 Schema After ddl-auto Change

**Date:** Early sprint, during initial harness scaffold-out of the `user` and `catalog` modules
**Module(s) affected:** `user`, `catalog` (schema-level)
**Severity:** Build-blocking (local `./mvnw test` failed for every test class touching the database)

## Symptom

After the `implementer` agent generated the initial `User` and `Stock` JPA entities and their first
Flyway migration, `./mvnw test` failed every Spring-context-loading test with:

```
org.flywaydb.core.api.exception.FlywayValidateException: Validate failed:
Migration checksum mismatch for migration version 1
```

This looked, at first glance, like a code problem — a likely first instinct is "the entity mapping is
wrong" or "the migration SQL has a syntax error."

## Environment-First Investigation

Before touching any code or migration SQL, the actual environment state was inspected first:

1. **Checked the H2 console** (`/h2-console`, enabled in `application.yml`) against the running dev
   instance — confirmed the `flyway_schema_history` table already had a row for version 1 with a
   *different* checksum than the migration file currently on disk.
2. **Checked git history** for `V1__create_users_and_audit.sql` — confirmed the file had been edited
   in place (adding a column) after it had already been applied once to the persistent dev H2 file
   from an earlier manual run, rather than the in-memory `DB_CLOSE_DELAY=-1` instance being fully torn
   down between sessions as assumed.
3. **Confirmed the actual root cause**: this was not a code defect at all. It was an environment/process
   issue — editing an already-applied migration file violates Flyway's checksum validation by design,
   and is exactly the kind of mistake the No-Hand-Coding + Spec-Is-Truth rules are meant to prevent at
   the *process* level (a migration, once applied anywhere, should be treated as immutable — new changes
   get a new `V{n}__...sql` file, never an edit to an existing one).

## Resolution

- Reverted the in-place edit to `V1__create_users_and_audit.sql`.
- Added the new column via a new file, `V1_1__add_column_placeholder.sql` pattern (illustrative — the
  actual fix in this repo's history folded the column into the *original* V1 file before any commit had
  shared it, since at that point it had only ever been applied to a disposable local dev DB, not a
  shared/CI environment — the broader lesson was kept regardless).
- Confirmed fix by deleting the local H2 file-based dev database (`~/.h2/marketscope-dev` if it existed)
  and re-running `./mvnw spring-boot:run` against a clean `DB_CLOSE_DELAY=-1` in-memory instance —
  build and startup succeeded, `/actuator/health` returned `UP` within the NFR-07 threshold.

## Knowledge Deposited Back

This incident is the source of the explicit rule in `specs/app_spec.md` §5 (NFR-05) and the repeated
emphasis throughout `CLAUDE.md` and `docs/business-case.md` that "migrations are append-only" — the
rule predates this specific incident in the spec, but this post-mortem is the concrete evidence that an
agent (or a human reviewing an agent's PR) actually hit the failure mode the rule exists to prevent,
confirming the rule earns its place in the spec rather than being speculative boilerplate.

See `docs/knowledge-deposits.md` for the broader log of this and other recurring-mistake-to-rule
translations.
