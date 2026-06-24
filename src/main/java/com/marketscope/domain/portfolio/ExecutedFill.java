package com.marketscope.domain.portfolio;

import com.marketscope.domain.order.OrderSide;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Immutable value object representing a single EXECUTED order's fill, used as input to
 * PnlCalculator and HoldingsResolver. Constructed from Order entities by the service layer —
 * domain code never depends on the JPA entity types directly (see
 * src/main/java/com/marketscope/domain/CLAUDE.md).
 */
public record ExecutedFill(
        String symbol,
        OrderSide side,
        BigDecimal quantity,
        BigDecimal quotePriceAtExecution,
        Instant executedAt
) {
}
