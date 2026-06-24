package com.marketscope.domain.portfolio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Centralized BigDecimal weighted-average and P&L percentage math — the implementation behind
 * the portfolio-pnl-calculator skill (.claude/skills/portfolio-pnl-calculator/SKILL.md).
 * Used by both the portfolio module (AC-09) and the analytics module (AC-10).
 *
 * Conventions (binding, see the skill file for full rationale):
 *  - Currency amounts: scale 2, RoundingMode.HALF_UP
 *  - Percentages: scale 4, RoundingMode.HALF_UP
 *  - All divide() calls specify scale + rounding mode explicitly — never the no-arg divide().
 *
 * Plain Java, zero Spring dependencies — unit-testable without any application context.
 */
public class PnlCalculator {

    private static final int CURRENCY_SCALE = 2;
    private static final int PERCENT_SCALE = 4;

    /**
     * Builds a full Holding for one symbol from its resolved position snapshot and current quote.
     */
    public Holding computeHolding(String symbol, HoldingsResolver.PositionSnapshot position, BigDecimal currentQuote) {
        BigDecimal quantity = position.quantity();
        BigDecimal averageBuyPrice = position.averageBuyPrice().setScale(CURRENCY_SCALE, RoundingMode.HALF_UP);
        BigDecimal totalInvested = quantity.multiply(averageBuyPrice).setScale(CURRENCY_SCALE, RoundingMode.HALF_UP);
        BigDecimal currentValue = quantity.multiply(currentQuote).setScale(CURRENCY_SCALE, RoundingMode.HALF_UP);

        return new Holding(symbol, quantity, averageBuyPrice, currentQuote, currentValue, totalInvested);
    }

    /**
     * Aggregates a list of Holdings into a portfolio-level PortfolioSummary (AC-09).
     * Returns percentPnl = 0 when totalInvested is zero, never throws on divide-by-zero.
     */
    public PortfolioSummary computeSummary(List<Holding> holdings) {
        BigDecimal totalInvested = sum(holdings, Holding::totalInvested);
        BigDecimal currentValue = sum(holdings, Holding::currentValue);
        BigDecimal absolutePnl = currentValue.subtract(totalInvested).setScale(CURRENCY_SCALE, RoundingMode.HALF_UP);

        BigDecimal percentPnl;
        if (totalInvested.signum() == 0) {
            percentPnl = BigDecimal.ZERO.setScale(PERCENT_SCALE, RoundingMode.HALF_UP);
        } else {
            percentPnl = absolutePnl
                    .multiply(BigDecimal.valueOf(100))
                    .divide(totalInvested, PERCENT_SCALE, RoundingMode.HALF_UP);
        }

        return new PortfolioSummary(holdings, totalInvested, currentValue, absolutePnl, percentPnl);
    }

    /**
     * Daily percent change for ranking gainers/losers (AC-10):
     * (currentQuote - previousCloseQuote) / previousCloseQuote * 100
     *
     * @return 0 if previousCloseQuote is zero (guards divide-by-zero; should not occur in
     * practice for a tradable symbol, but the contract is defensive regardless).
     */
    public BigDecimal dailyPercentChange(BigDecimal currentQuote, BigDecimal previousCloseQuote) {
        if (previousCloseQuote.signum() == 0) {
            return BigDecimal.ZERO.setScale(PERCENT_SCALE, RoundingMode.HALF_UP);
        }
        return currentQuote.subtract(previousCloseQuote)
                .multiply(BigDecimal.valueOf(100))
                .divide(previousCloseQuote, PERCENT_SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal sum(List<Holding> holdings, java.util.function.Function<Holding, BigDecimal> extractor) {
        BigDecimal total = BigDecimal.ZERO;
        for (Holding h : holdings) {
            total = total.add(extractor.apply(h));
        }
        return total.setScale(CURRENCY_SCALE, RoundingMode.HALF_UP);
    }
}
