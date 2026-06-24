package com.marketscope.domain.user;

/**
 * Domain policy preventing the platform from being left with zero ADMIN users. Enforced here
 * (not only at the REST controller) so the rule holds even if invoked via a future internal
 * script or batch job — see specs/user-management_spec.md AC-02 edge cases.
 *
 * Plain Java, zero Spring dependencies — unit-testable without any application context.
 */
public class LastAdminGuard {

    /**
     * @param targetIsCurrentlyAdmin   whether the user being changed currently holds ADMIN
     * @param newRole                  the role being assigned
     * @param remainingAdminCountAfterExcludingTarget  count of ADMIN users other than the target
     * @throws LastAdminLockoutException if this change would leave zero ADMIN users on the platform
     */
    public void assertChangeDoesNotLockOutAdmins(
            boolean targetIsCurrentlyAdmin,
            Role newRole,
            long remainingAdminCountAfterExcludingTarget) {

        boolean targetLosesAdmin = targetIsCurrentlyAdmin && newRole != Role.ADMIN;
        if (targetLosesAdmin && remainingAdminCountAfterExcludingTarget == 0) {
            throw new LastAdminLockoutException();
        }
    }
}
