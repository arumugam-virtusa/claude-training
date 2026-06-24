package com.marketscope.catalog.service;

import com.marketscope.catalog.Stock;
import com.marketscope.catalog.repository.StockRepository;
import com.marketscope.domain.marketdata.MarketDataFeed;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Static price source with a configurable random-walk on a scheduled tick, per
 * docs/business-case.md §6.2 "Market Data Feed (stub)". Explicitly NOT real exchange
 * connectivity — see specs/app_spec.md §2 and the out-of-scope list.
 *
 * This is the single source of truth for both current quote and previous close, consumed by
 * portfolio (AC-09) and analytics (AC-10) via the MarketDataFeed domain interface — see
 * src/main/java/com/marketscope/analytics/CLAUDE.md.
 */
@Service
public class SimulatedMarketDataFeed implements MarketDataFeed {

    private static final BigDecimal MAX_TICK_PERCENT = new BigDecimal("0.02"); // +/-2% per tick

    private final StockRepository stockRepository;
    private final SecureRandom random = new SecureRandom();

    // previousClose snapshot taken at the start of each scheduled tick, before this tick's walk is applied
    private final Map<String, BigDecimal> previousCloseBySymbol = new ConcurrentHashMap<>();

    public SimulatedMarketDataFeed(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Override
    public BigDecimal currentQuote(String symbol) {
        return stockRepository.findBySymbol(symbol.toUpperCase())
                .map(Stock::getLastQuote)
                .orElse(null);
    }

    @Override
    public BigDecimal previousClose(String symbol) {
        return previousCloseBySymbol.get(symbol.toUpperCase());
    }

    /**
     * Scheduled tick: snapshots current quotes as "previous close," then applies a bounded
     * random walk to each ACTIVE stock's lastQuote. Runs every 5 minutes by default
     * (configurable via marketscope.market-feed.tick-interval-ms).
     */
    @Scheduled(fixedRateString = "${marketscope.market-feed.tick-interval-ms:300000}")
    @Transactional
    public void tick() {
        List<Stock> activeStocks = stockRepository.findAllByStatus(Stock.StockStatus.ACTIVE);
        for (Stock stock : activeStocks) {
            previousCloseBySymbol.put(stock.getSymbol(), stock.getLastQuote());
            BigDecimal walkPercent = randomWalkPercent();
            BigDecimal newQuote = stock.getLastQuote()
                    .multiply(BigDecimal.ONE.add(walkPercent))
                    .setScale(4, RoundingMode.HALF_UP);
            // Quotes never go to zero or negative — floor at a small positive value.
            if (newQuote.signum() <= 0) {
                newQuote = new BigDecimal("0.0100");
            }
            stock.setLastQuote(newQuote);
            stockRepository.save(stock);
        }
    }

    private BigDecimal randomWalkPercent() {
        double walk = (random.nextDouble() * 2 - 1) * MAX_TICK_PERCENT.doubleValue();
        return BigDecimal.valueOf(walk).setScale(6, RoundingMode.HALF_UP);
    }
}
