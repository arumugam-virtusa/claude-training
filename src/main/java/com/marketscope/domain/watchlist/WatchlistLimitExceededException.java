package com.marketscope.domain.watchlist;

/**
 * Raised when a customer attempts to create an 11th watchlist. See specs/watchlist_spec.md AC-04.
 */
public class WatchlistLimitExceededException extends RuntimeException {

    public WatchlistLimitExceededException(int currentCount, int max) {
        super(String.format(
                "Watchlist limit exceeded: customer already owns %d, maximum is %d", currentCount, max));
    }
}
