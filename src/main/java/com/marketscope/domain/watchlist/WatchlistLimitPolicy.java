package com.marketscope.domain.watchlist;

/**
 * Domain policy enforcing AC-04: a customer may hold at most 10 watchlists, and each watchlist
 * needs a name and at least one symbol.
 *
 * Plain Java, zero Spring dependencies — unit-testable without any application context.
 */
public class WatchlistLimitPolicy {

    public static final int MAX_WATCHLISTS_PER_CUSTOMER = 10;
    public static final int MIN_SYMBOLS_PER_WATCHLIST = 1;

    /**
     * @throws WatchlistLimitExceededException if creating a new watchlist would exceed the cap.
     */
    public void assertCanCreateAnotherWatchlist(int currentWatchlistCount) {
        if (currentWatchlistCount >= MAX_WATCHLISTS_PER_CUSTOMER) {
            throw new WatchlistLimitExceededException(currentWatchlistCount, MAX_WATCHLISTS_PER_CUSTOMER);
        }
    }

    /**
     * @throws WatchlistUpdateException if the resulting symbol set would have fewer than the
     * minimum required symbols. Used both at creation and on every atomic update (AC-05) —
     * a watchlist can never be left with zero symbols via update; it must be deleted instead.
     */
    public void assertMinimumSymbolCount(int resultingSymbolCount) {
        if (resultingSymbolCount < MIN_SYMBOLS_PER_WATCHLIST) {
            throw new WatchlistUpdateException(
                    "A watchlist must have at least " + MIN_SYMBOLS_PER_WATCHLIST + " symbol(s); "
                            + "delete the watchlist instead of removing its last symbol.");
        }
    }
}
