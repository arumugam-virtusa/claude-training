# Feature Spec — User Management

`specs/user-management_spec.md` · Module: `user` · ACs: AC-01, AC-02

## Purpose

Account registration, authentication, and role/status administration.

## Domain Model

```
User {
  id: UUID
  email: String (unique, lowercase-normalized)
  passwordHash: String (bcrypt, cost factor 12)
  role: Role { CUSTOMER, ADMIN }
  status: AccountStatus { ACTIVE, SUSPENDED }
  availableCash: BigDecimal  (seed default: 100000.00, synthetic)
  createdAt: Instant (server-set, never client-supplied)
}

RoleChangeAudit {
  id: UUID
  targetUserId: UUID
  actorUserId: UUID       // the admin who made the change
  previousRole: Role
  newRole: Role
  timestamp: Instant (server-set)
}
```

## Endpoints

| Method | Path | Role | Description |
|---|---|---|---|
| POST | `/api/auth/register` | public | Register a new customer account |
| POST | `/api/auth/login` | public | Authenticate, return JWT |
| GET | `/api/users/me` | CUSTOMER, ADMIN | Current user's profile |
| GET | `/api/admin/users` | ADMIN | List all users |
| PATCH | `/api/admin/users/{id}/role` | ADMIN | Change a user's role (audited) |
| PATCH | `/api/admin/users/{id}/status` | ADMIN | Suspend / reactivate a user |

## Acceptance Criteria

### AC-01 — Customer registration creates an ACTIVE CUSTOMER account

```
Given a unique email and a password meeting the password policy
When  POST /api/auth/register is called
Then  a User row is created with status = ACTIVE and role = CUSTOMER
And   the password is stored as a bcrypt hash, never plaintext
And   the response does not echo the password or its hash
```

Edge cases the test suite must cover:
- Duplicate email → 409 Conflict, no row created.
- Weak password (below policy) → 400, no row created.
- `createdAt` is server-assigned even if the client sends one (client value ignored).

### AC-02 — Admin role change is audited with actor and timestamp

```
Given an authenticated ADMIN
And   a target user with role CUSTOMER
When  PATCH /api/admin/users/{id}/role is called with newRole = ADMIN
Then  the target user's role becomes ADMIN
And   a RoleChangeAudit row is created with actorUserId = the calling admin's id,
      previousRole = CUSTOMER, newRole = ADMIN, and a server-set timestamp
```

Edge cases:
- A CUSTOMER calling this endpoint → 403, verified independently by
  `tests/architecture/RoleBoundaryTest.java`, not only by a service-layer unit test.
- Admin attempts to change their own role to a non-ADMIN value while being the last remaining ADMIN →
  reject with 409 (prevents lockout); this rule lives in `domain/user/LastAdminGuard.java`.

## Non-Functional Hooks

- NFR-03 (password hashing) and NFR-04 (role partitioning at controller layer) apply directly to this
  module and are the primary targets of the `password-hash-check.sh` and `role-boundary-check.sh` project
  hooks (see `.claude/hooks/`).
