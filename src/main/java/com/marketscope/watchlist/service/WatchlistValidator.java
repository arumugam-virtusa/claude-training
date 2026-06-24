package com.marketscope.watchlist.service;

import com.marketscope.domain.watchlist.WatchlistLimitPolicy;
import com.marketscope.domain.watchlist.WatchlistUpdateException;

import java.util.HashSet;
import java.util.Set;

/**
 * Implements the validate-then-apply pattern described in
 * .claude/skills/watchlist-validator/SKILL.md. Used by WatchlistService for both create and the
 * combined rename/add/remove update (AC-05) — both call this with "current state" being empty
 * for create, so there is exactly one implementation of the atomicity guarantee.
 *
 * Plain Java aside from the WatchlistLimitPolicy domain dependency — easily unit-testable.
 */
public class WatchlistValidator {

    private final WatchlistLimitPolicy limitPolicy;

    public WatchlistValidator(WatchlistLimitPolicy limitPolicy) {
        this.limitPolicy = limitPolicy;
    }

    /**
     * Resolves the full target state from a current state + requested mutations, validating
     * every rule against the resolved target before returning anything. Throws and applies
     * nothing if any check fails — see AC-05.
     *
     * @param currentSymbols     the watchlist's current symbol set (empty for create)
     * @param addSymbols         symbols requested to be added (may be empty)
     * @param removeSymbols      symbols requested to be removed (may be empty)
     * @param validCatalogSymbols the full set of non-DELETED symbols currently in the stock catalog
     * @return the fully-resolved target symbol set if every check passes
     * @throws WatchlistUpdateException if any resulting symbol is invalid, or the resulting set
     * would have fewer than the minimum required symbols
     */
    public Set<String> resolveAndValidateSymbols(
            Set<String> currentSymbols,
            Set<String> addSymbols,
            Set<String> removeSymbols,
            Set<String> validCatalogSymbols) {

        Set<String> target = new HashSet<>(currentSymbols);
        if (addSymbols != null) {
            for (String s : addSymbols) {
                target.add(s.toUpperCase());
            }
        }
        if (removeSymbols != null) {
            for (String s : removeSymbols) {
                target.remove(s.toUpperCase());
            }
        }

        // Validate the FULL resolved target — not each individual add/remove — before applying anything.
        for (String symbol : target) {
            if (!validCatalogSymbols.contains(symbol)) {
                throw new WatchlistUpdateException(
                        "Symbol " + symbol + " does not exist in the active stock catalog; "
                                + "no changes were applied.");
            }
        }

        limitPolicy.assertMinimumSymbolCount(target.size());

        return target;
    }

    public String resolveName(String currentName, String requestedNewName) {
        if (requestedNewName == null || requestedNewName.isBlank()) {
            return currentName;
        }
        return requestedNewName;
    }
}
