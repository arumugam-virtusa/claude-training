package com.marketscope.domain.watchlist;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Tag("AC-04")
class WatchlistLimitPolicyTest {

    private final WatchlistLimitPolicy policy = new WatchlistLimitPolicy();

    @Test
    @DisplayName("AC-04: creating an 11th watchlist raises WatchlistLimitExceededException")
    void exceedingMaxWatchlistsThrows() {
        assertThrows(WatchlistLimitExceededException.class,
                () -> policy.assertCanCreateAnotherWatchlist(10));
    }

    @Test
    @DisplayName("AC-04: creating the 10th watchlist (boundary) is allowed")
    void creatingTenthWatchlistIsAllowed() {
        assertDoesNotThrow(() -> policy.assertCanCreateAnotherWatchlist(9));
    }

    @Test
    @DisplayName("AC-04: a watchlist update that would drop to zero symbols raises WatchlistUpdateException")
    void droppingToZeroSymbolsThrows() {
        assertThrows(WatchlistUpdateException.class,
                () -> policy.assertMinimumSymbolCount(0));
    }

    @Test
    @DisplayName("AC-04: a watchlist update resulting in exactly 1 symbol (boundary) is allowed")
    void exactlyOneSymbolIsAllowed() {
        assertDoesNotThrow(() -> policy.assertMinimumSymbolCount(1));
    }
}
