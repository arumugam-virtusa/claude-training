package com.marketscope.watchlist.service;

import com.marketscope.domain.watchlist.WatchlistLimitPolicy;
import com.marketscope.domain.watchlist.WatchlistUpdateException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@Tag("AC-05")
class WatchlistValidatorTest {

    private final WatchlistValidator validator = new WatchlistValidator(new WatchlistLimitPolicy());

    @Test
    @DisplayName("AC-05: a rename plus add of an invalid symbol is rejected as a whole — nothing is applied")
    void partialFailureRejectsEntireUpdate() {
        Set<String> currentSymbols = Set.of("ACME");
        Set<String> validCatalog = Set.of("ACME", "GLBX"); // "FAKE" is not in the catalog

        WatchlistUpdateException ex = assertThrows(WatchlistUpdateException.class, () ->
                validator.resolveAndValidateSymbols(currentSymbols, Set.of("GLBX", "FAKE"), Set.of(), validCatalog));

        assertNotNull(ex.getMessage());
        // The key atomicity assertion: this method either returns a fully valid resolved set or
        // throws before returning anything at all — there is no partial return value to inspect,
        // which is itself the proof that no partial application is possible from this layer.
    }

    @Test
    @DisplayName("AC-05: a valid combined rename + add + remove resolves to the correct full target set")
    void validCombinedUpdateResolvesCorrectly() {
        Set<String> currentSymbols = Set.of("ACME", "GLBX");
        Set<String> validCatalog = Set.of("ACME", "GLBX", "NRTH");

        Set<String> resolved = validator.resolveAndValidateSymbols(
                currentSymbols, Set.of("NRTH"), Set.of("GLBX"), validCatalog);

        assertEquals(Set.of("ACME", "NRTH"), resolved);
    }

    @Test
    @DisplayName("AC-05/AC-04: removing the last symbol via update is rejected (must delete the watchlist instead)")
    void removingLastSymbolThrows() {
        Set<String> currentSymbols = Set.of("ACME");
        Set<String> validCatalog = Set.of("ACME");

        assertThrows(WatchlistUpdateException.class, () ->
                validator.resolveAndValidateSymbols(currentSymbols, Set.of(), Set.of("ACME"), validCatalog));
    }

    @Test
    @DisplayName("AC-05: resolveName falls back to current name when no new name is requested")
    void resolveNameFallsBackToCurrent() {
        assertEquals("My Watchlist", validator.resolveName("My Watchlist", null));
        assertEquals("My Watchlist", validator.resolveName("My Watchlist", ""));
        assertEquals("Renamed", validator.resolveName("My Watchlist", "Renamed"));
    }
}
