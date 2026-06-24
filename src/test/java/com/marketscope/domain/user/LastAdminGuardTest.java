package com.marketscope.domain.user;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Tag("AC-02")
class LastAdminGuardTest {

    private final LastAdminGuard guard = new LastAdminGuard();

    @Test
    @DisplayName("AC-02: demoting the last remaining ADMIN raises LastAdminLockoutException")
    void demotingLastAdminThrows() {
        assertThrows(LastAdminLockoutException.class,
                () -> guard.assertChangeDoesNotLockOutAdmins(true, Role.CUSTOMER, 0));
    }

    @Test
    @DisplayName("AC-02: demoting an ADMIN when another ADMIN remains is allowed")
    void demotingAdminWithAnotherAdminRemainingIsAllowed() {
        assertDoesNotThrow(() -> guard.assertChangeDoesNotLockOutAdmins(true, Role.CUSTOMER, 1));
    }

    @Test
    @DisplayName("AC-02: promoting a CUSTOMER to ADMIN never triggers a lockout check")
    void promotingCustomerIsAlwaysAllowed() {
        assertDoesNotThrow(() -> guard.assertChangeDoesNotLockOutAdmins(false, Role.ADMIN, 0));
    }

    @Test
    @DisplayName("AC-02: changing an ADMIN's role to ADMIN (no-op) is always allowed")
    void noOpRoleChangeIsAllowed() {
        assertDoesNotThrow(() -> guard.assertChangeDoesNotLockOutAdmins(true, Role.ADMIN, 0));
    }
}
