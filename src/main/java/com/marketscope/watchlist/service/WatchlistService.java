package com.marketscope.watchlist.service;

import com.marketscope.catalog.Stock;
import com.marketscope.catalog.repository.StockRepository;
import com.marketscope.domain.watchlist.WatchlistLimitPolicy;
import com.marketscope.watchlist.Watchlist;
import com.marketscope.watchlist.dto.WatchlistDtos.CreateWatchlistRequest;
import com.marketscope.watchlist.dto.WatchlistDtos.UpdateWatchlistRequest;
import com.marketscope.watchlist.repository.WatchlistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * specs/watchlist_spec.md AC-04, AC-05. Delegates atomic validate-then-apply logic to
 * WatchlistValidator (the watchlist-validator skill's implementation) — see
 * src/main/java/com/marketscope/watchlist/CLAUDE.md.
 *
 * Has a one-directional read-only dependency on StockRepository to validate symbol existence —
 * the one permitted cross-module dependency in this system (catalog never depends on watchlist).
 */
@Service
public class WatchlistService {

    private final WatchlistRepository watchlistRepository;
    private final StockRepository stockRepository;
    private final WatchlistValidator watchlistValidator;
    private final WatchlistLimitPolicy limitPolicy;

    public WatchlistService(
            WatchlistRepository watchlistRepository,
            StockRepository stockRepository,
            WatchlistLimitPolicy limitPolicy) {
        this.watchlistRepository = watchlistRepository;
        this.stockRepository = stockRepository;
        this.limitPolicy = limitPolicy;
        this.watchlistValidator = new WatchlistValidator(limitPolicy);
    }

    public List<Watchlist> listOwnedBy(UUID ownerId) {
        return watchlistRepository.findAllByOwnerId(ownerId);
    }

    @Transactional
    public Watchlist create(UUID ownerId, CreateWatchlistRequest request) {
        long currentCount = watchlistRepository.countByOwnerId(ownerId);
        limitPolicy.assertCanCreateAnotherWatchlist((int) currentCount); // AC-04 cap

        Set<String> validCatalogSymbols = activeCatalogSymbols();
        Set<String> resolvedSymbols = watchlistValidator.resolveAndValidateSymbols(
                Set.of(), request.symbols(), Set.of(), validCatalogSymbols);

        Watchlist watchlist = new Watchlist(ownerId, request.name(), resolvedSymbols);
        return watchlistRepository.save(watchlist);
    }

    /**
     * Atomic combined rename/add/remove — see AC-05. Validates the entire resulting state
     * before persisting anything; throws WatchlistUpdateException and applies nothing on any
     * failure.
     */
    @Transactional
    public Watchlist update(UUID ownerId, UUID watchlistId, UpdateWatchlistRequest request) {
        Watchlist watchlist = findOwnedWatchlistOrNotFound(ownerId, watchlistId);

        Set<String> validCatalogSymbols = activeCatalogSymbols();
        Set<String> resolvedSymbols = watchlistValidator.resolveAndValidateSymbols(
                watchlist.getSymbols(), request.addSymbols(), request.removeSymbols(), validCatalogSymbols);
        String resolvedName = watchlistValidator.resolveName(watchlist.getName(), request.newName());

        // Single atomic apply — both name and symbols change together, or neither does.
        watchlist.applyResolvedState(resolvedName, resolvedSymbols);
        return watchlistRepository.save(watchlist);
    }

    @Transactional
    public void delete(UUID ownerId, UUID watchlistId) {
        Watchlist watchlist = findOwnedWatchlistOrNotFound(ownerId, watchlistId);
        watchlistRepository.delete(watchlist);
    }

    private Watchlist findOwnedWatchlistOrNotFound(UUID ownerId, UUID watchlistId) {
        Watchlist watchlist = watchlistRepository.findById(watchlistId)
                .orElseThrow(() -> new NoSuchElementException("Watchlist not found: " + watchlistId));
        // Do not leak existence of another customer's watchlist — treat ownership mismatch the
        // same as not-found.
        if (!watchlist.getOwnerId().equals(ownerId)) {
            throw new NoSuchElementException("Watchlist not found: " + watchlistId);
        }
        return watchlist;
    }

    private Set<String> activeCatalogSymbols() {
        return stockRepository.findAllByStatus(Stock.StockStatus.ACTIVE).stream()
                .map(Stock::getSymbol)
                .collect(Collectors.toCollection(HashSet::new));
    }
}
