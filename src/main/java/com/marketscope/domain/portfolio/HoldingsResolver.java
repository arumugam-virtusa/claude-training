package com.marketscope.domain.portfolio;

import com.marketscope.domain.order.OrderSide;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reduces a customer's EXECUTED order fill history into per-symbol holdings (quantity and
 * weighted average buy price). This is the single shared implementation used by both the
 * portfolio module (AC-09) and the analytics module (AC-10) — see
 * src/main/java/com/marketscope/portfolio/CLAUDE.md and
 * src/main/java/com/marketscope/analytics/CLAUDE.md: the two modules must never disagree about
 * what a customer currently holds.
 *
 * Plain Java, zero Spring dependencies — unit-testable without any application context.
 */
public class HoldingsResolver {

    /**
     * Internal running state per symbol while folding over fills in chronological order.
     */
    private static final class RunningPosition {
        BigDecimal quantity = BigDecimal.ZERO;
        BigDecimal totalCostBasis = BigDecimal.ZERO; // quantity-weighted cost basis of currently held shares
    }

    /**
     * Folds a chronologically-ordered list of EXECUTED fills into current per-symbol positions.
     * Only EXECUTED fills should be passed in — PENDING/CANCELLED/REJECTED orders are never
     * represented as ExecutedFill instances by the caller.
     *
     * A SELL fill reduces quantity and proportionally reduces totalCostBasis using the existing
     * weighted average — it does not change the average buy price of the remaining shares
     * (see specs/portfolio_spec.md AC-09 edge cases).
     *
     * @return map of symbol -> RunningPosition-derived (quantity, averageBuyPrice), excluding any
     * symbol whose net quantity is zero (fully sold) — see specs/analytics_spec.md AC-10 edge cases.
     */
    public Map<String, PositionSnapshot> resolvePositions(List<ExecutedFill> fillsChronological) {
        Map<String, RunningPosition> positions = new LinkedHashMap<>();

        for (ExecutedFill fill : fillsChronological) {
            RunningPosition pos = positions.computeIfAbsent(fill.symbol(), s -> new RunningPosition());

            if (fill.side() == OrderSide.BUY) {
                BigDecimal addedCost = fill.quotePriceAtExecution().multiply(fill.quantity());
                pos.totalCostBasis = pos.totalCostBasis.add(addedCost);
                pos.quantity = pos.quantity.add(fill.quantity());
            } else { // SELL
                if (pos.quantity.signum() > 0) {
                    BigDecimal avgBuyPrice = pos.totalCostBasis.divide(
                            pos.quantity, 10, java.math.RoundingMode.HALF_UP);
                    BigDecimal soldQuantity = fill.quantity().min(pos.quantity);
                    BigDecimal costBasisReduction = avgBuyPrice.multiply(soldQuantity);
                    pos.totalCostBasis = pos.totalCostBasis.subtract(costBasisReduction);
                    pos.quantity = pos.quantity.subtract(soldQuantity);
                }
                // Selling beyond held quantity is rejected upstream by FundsCheckPolicy /
                // InsufficientHoldingsException before an ExecutedFill is ever recorded; this
                // resolver does not re-validate that invariant, it trusts its input.
            }
        }

        Map<String, PositionSnapshot> result = new LinkedHashMap<>();
        for (Map.Entry<String, RunningPosition> entry : positions.entrySet()) {
            RunningPosition pos = entry.getValue();
            if (pos.quantity.signum() == 0) {
                continue; // fully sold — excluded per AC-10 edge cases
            }
            BigDecimal avgBuyPrice = pos.totalCostBasis.divide(
                    pos.quantity, 10, java.math.RoundingMode.HALF_UP);
            result.put(entry.getKey(), new PositionSnapshot(pos.quantity, avgBuyPrice));
        }
        return result;
    }

    /**
     * Convenience accessor returning just the held symbols (net quantity > 0), in resolution order.
     */
    public List<String> resolveHeldSymbols(List<ExecutedFill> fillsChronological) {
        return new ArrayList<>(resolvePositions(fillsChronological).keySet());
    }

    /**
     * Raw (quantity, averageBuyPrice) snapshot for one symbol — intermediate type consumed by
     * PnlCalculator to build a full Holding (which additionally needs the current quote).
     */
    public record PositionSnapshot(BigDecimal quantity, BigDecimal averageBuyPrice) {
    }
}
