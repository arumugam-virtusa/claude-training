package com.marketscope.domain.portfolio;

import java.math.BigDecimal;

/**
 * Derived, read-only view of a customer's position in a single symbol. Never persisted — always
 * computed fresh from ExecutedFill history plus the current quote. See specs/portfolio_spec.md.
 */
public record Holding(
        String symbol,
        BigDecimal quantity,
        BigDecimal averageBuyPrice,
        BigDecimal currentQuote,
        BigDecimal currentValue,
        BigDecimal totalInvested
) {
}
