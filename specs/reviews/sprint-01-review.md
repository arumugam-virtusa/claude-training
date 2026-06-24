# Evaluator Review — Sprint 1 (Foundation)

**Sprint contract:** `sprint-contracts/sprint-01-foundation.md`
**Evaluated against:** `specs/app_spec.md`, `specs/user-management_spec.md`, `specs/stock-catalog_spec.md`

## Summary

| Check | Result |
|---|---|
| AC-01 tests present and passing | ✅ `AuthControllerTest` (4 test methods) |
| AC-02 tests present and passing | ✅ `AdminUserControllerTest`, `LastAdminGuardTest` |
| AC-03 tests present and passing | ✅ `AdminStockControllerTest`, `SoftDeleteOnlyTest` |
| NFR-03 (password hashing) | ✅ BCrypt cost 12 confirmed; `password-hash-check.sh` hook clean on this diff |
| NFR-04 (role boundary at controller) | ✅ Every `Admin*Controller` method carries `@PreAuthorize`; `RoleBoundaryTest` green |
| Layering rules (app_spec §4) | ✅ `LayeringRuleTest` green — no controller→repository shortcut found |
| Playwright MCP UI check | ⚠️ Not yet applicable — no frontend routes existed for `user`/`catalog` until Sprint 2's combined frontend pass; deferred per sprint contract scope (backend-first) |

## Findings Requiring Action (resolved before merge)

1. **[Resolved]** Initial `StockService.delete(...)` called `stockRepository.deleteById(...)` —
   a hard delete violating AC-03. Generator pass 2 introduced `markDeleted()` + repository method
   restriction. Re-verified: `SoftDeleteOnlyTest` now passes.
2. **[Resolved]** `RoleChangeService` had no protection against demoting the last ADMIN. Generator
   pass 2 introduced `LastAdminGuard`. Re-verified: `LastAdminGuardTest` + the lockout integration test
   in `AdminUserControllerTest` both pass.

## Coverage

JaCoCo line coverage for this sprint's scope (`user`, `catalog`, `domain.user` packages): 78%,
above the 60% project-wide gate.

## Verdict

**PASS — merged via PR with `--no-ff`.** Proceed to Sprint 2.
