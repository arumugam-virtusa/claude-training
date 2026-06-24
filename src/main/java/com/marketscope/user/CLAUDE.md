# CLAUDE.md — user module

Spec: `specs/user-management_spec.md` · ACs: AC-01, AC-02

## Module-Specific Rules

- `passwordHash` is the only field that may ever hold credential material. Never log the raw password,
  even at DEBUG level, even in an exception message. The `password-hash-check.sh` hook scans diffs for
  this.
- `User.createdAt` and `RoleChangeAudit.timestamp` are always `Instant.now()` set server-side in the
  service layer — never accept a client-supplied value for either field, even if the DTO happens to
  expose one for deserialization convenience elsewhere.
- Role changes always go through `RoleChangeService`, which is the only class permitted to write to
  `RoleChangeAudit`. Do not let `UserController` write audit rows directly.
- See `domain/user/LastAdminGuard.java` (domain rule, not just a service-layer check) for the
  last-remaining-admin lockout protection — this must be enforced even if called via a future internal
  script, not only via the REST endpoint.

## Package Boundaries

`user.controller` → `user.service` → `user.repository`, plus `domain.user.*` reachable from
`user.service`. `user.controller` must never import `user.repository` directly (enforced by
`tests/architecture/LayeringRuleTest.java`).
