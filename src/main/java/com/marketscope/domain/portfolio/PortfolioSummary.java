package com.marketscope.domain.portfolio;

import java.math.BigDecimal;
import java.util.List;

/**
 * Derived, read-only portfolio-level summary. Never persisted — always computed fresh.
 * See specs/portfolio_spec.md AC-09.
 */
public record PortfolioSummary(
        List<Holding> holdings,
        BigDecimal totalInvested,
        BigDecimal currentValue,
        BigDecimal absolutePnl,
        BigDecimal percentPnl
) {
}
