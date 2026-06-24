package com.marketscope.domain.user;

/**
 * Raised when an action would leave the platform with zero ADMIN users (e.g. demoting the
 * last remaining admin). See src/main/java/com/marketscope/user/CLAUDE.md.
 */
public class LastAdminLockoutException extends RuntimeException {

    public LastAdminLockoutException() {
        super("Cannot complete this action: it would leave the platform with no ADMIN users.");
    }
}
