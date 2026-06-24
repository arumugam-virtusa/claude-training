package com.marketscope.portfolio.service;

import com.marketscope.catalog.repository.StockRepository;
import com.marketscope.domain.portfolio.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * specs/portfolio_spec.md AC-09. Owned end-to-end by the portfolio-stats-agent
 * (.claude/agents/portfolio-stats-agent.md). All math is delegated to PnlCalculator and
 * HoldingsResolver (domain layer) — this service is purely the persistence-to-domain adapter,
 * per src/main/java/com/marketscope/portfolio/CLAUDE.md.
 */
@Service
public class PortfolioService {

    private final ExecutedFillMapper fillMapper;
    private final StockRepository stockRepository;
    private final HoldingsResolver holdingsResolver;
    private final PnlCalculator pnlCalculator;

    public PortfolioService(
            ExecutedFillMapper fillMapper,
            StockRepository stockRepository,
            HoldingsResolver holdingsResolver,
            PnlCalculator pnlCalculator) {
        this.fillMapper = fillMapper;
        this.stockRepository = stockRepository;
        this.holdingsResolver = holdingsResolver;
        this.pnlCalculator = pnlCalculator;
    }

    /**
     * AC-09: returns totalInvested, currentValue, absolutePnl, percentPnl, computed fresh from
     * the append-only order history — never a stored/cached value (business-case.md §4 rule 6).
     */
    public PortfolioSummary computeSummary(UUID customerId) {
        List<ExecutedFill> fills = fillMapper.executedFillsFor(customerId);
        Map<String, HoldingsResolver.PositionSnapshot> positions = holdingsResolver.resolvePositions(fills);

        List<Holding> holdings = positions.entrySet().stream()
                .map(entry -> {
                    String symbol = entry.getKey();
                    BigDecimal currentQuote = stockRepository.findBySymbol(symbol)
                            .map(s -> s.getLastQuote())
                            .orElse(BigDecimal.ZERO);
                    return pnlCalculator.computeHolding(symbol, entry.getValue(), currentQuote);
                })
                .toList();

        return pnlCalculator.computeSummary(holdings);
    }
}
