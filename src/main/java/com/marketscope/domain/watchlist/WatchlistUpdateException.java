package com.marketscope.domain.watchlist;

/**
 * Raised when an atomic watchlist mutation (rename / add symbols / remove symbols, in any
 * combination) fails validation as a whole. No partial application occurs when this is thrown.
 * See specs/watchlist_spec.md AC-05.
 */
public class WatchlistUpdateException extends RuntimeException {

    public WatchlistUpdateException(String message) {
        super(message);
    }
}
