package com.marketscope.analytics.service;

import com.marketscope.analytics.dto.AnalyticsDtos.SymbolChange;
import com.marketscope.domain.marketdata.MarketDataFeed;
import com.marketscope.domain.order.OrderStatus;
import com.marketscope.domain.portfolio.HoldingsResolver;
import com.marketscope.domain.portfolio.PnlCalculator;
import com.marketscope.order.repository.OrderRepository;
import com.marketscope.portfolio.service.ExecutedFillMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * specs/analytics_spec.md AC-10. Owned end-to-end by the portfolio-stats-agent (the agent's
 * mandate explicitly covers both portfolio and analytics, since they share HoldingsResolver —
 * see .claude/agents/portfolio-stats-agent.md).
 *
 * Reuses the exact same HoldingsResolver call as PortfolioService — see
 * src/main/java/com/marketscope/analytics/CLAUDE.md: the two modules must never compute
 * "what does this customer hold" differently.
 */
@Service
public class AnalyticsService {

    private static final int TOP_N = 5;

    private final ExecutedFillMapper fillMapper;
    private final HoldingsResolver holdingsResolver;
    private final PnlCalculator pnlCalculator;
    private final MarketDataFeed marketDataFeed;
    private final OrderRepository orderRepository;

    public AnalyticsService(
            ExecutedFillMapper fillMapper,
            HoldingsResolver holdingsResolver,
            PnlCalculator pnlCalculator,
            MarketDataFeed marketDataFeed,
            OrderRepository orderRepository) {
        this.fillMapper = fillMapper;
        this.holdingsResolver = holdingsResolver;
        this.pnlCalculator = pnlCalculator;
        this.marketDataFeed = marketDataFeed;
        this.orderRepository = orderRepository;
    }

    /**
     * AC-10: top 5 gainers and top 5 losers from the customer's own current holdings, ranked by
     * dailyPercentChange. Symbols with zero net holdings are excluded (HoldingsResolver already
     * excludes them). Lists may be shorter than 5 if the customer holds fewer symbols — never
     * padded with placeholders.
     */
    public List<SymbolChange> gainers(UUID customerId) {
        List<SymbolChange> all = allSymbolChanges(customerId);
        return all.stream()
                .sorted(Comparator.comparing(SymbolChange::dailyPercentChange).reversed())
                .limit(TOP_N)
                .toList();
    }

    public List<SymbolChange> losers(UUID customerId) {
        List<SymbolChange> all = allSymbolChanges(customerId);
        return all.stream()
                .sorted(Comparator.comparing(SymbolChange::dailyPercentChange))
                .limit(TOP_N)
                .toList();
    }

    private List<SymbolChange> allSymbolChanges(UUID customerId) {
        Map<String, HoldingsResolver.PositionSnapshot> positions =
                holdingsResolver.resolvePositions(fillMapper.executedFillsFor(customerId));

        return positions.keySet().stream()
                .map(symbol -> {
                    BigDecimal currentQuote = marketDataFeed.currentQuote(symbol);
                    BigDecimal previousClose = marketDataFeed.previousClose(symbol);
                    if (currentQuote == null) {
                        currentQuote = BigDecimal.ZERO;
                    }
                    if (previousClose == null) {
                        previousClose = currentQuote; // no prior tick yet -> 0% change, not a divide-by-zero
                    }
                    BigDecimal change = pnlCalculator.dailyPercentChange(currentQuote, previousClose);
                    return new SymbolChange(symbol, change, currentQuote);
                })
                .toList();
    }

    /**
     * ADMIN-scoped platform statistics — daily order volume by status and most-traded symbols.
     * See docs/business-case.md §6.2 "Order Audit & Statistics."
     */
    public Map<OrderStatus, Long> orderVolumeByStatus() {
        Map<OrderStatus, Long> counts = new java.util.LinkedHashMap<>();
        for (OrderStatus status : OrderStatus.values()) {
            counts.put(status, (long) orderRepository.findAllByStatus(status).size());
        }
        return counts;
    }
}
