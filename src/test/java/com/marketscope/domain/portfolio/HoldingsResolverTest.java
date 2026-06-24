package com.marketscope.domain.portfolio;

import com.marketscope.domain.order.OrderSide;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@Tag("AC-09")
class HoldingsResolverTest {

    private final HoldingsResolver resolver = new HoldingsResolver();

    @Test
    @DisplayName("AC-09: two BUY fills produce correct weighted average buy price")
    void twoBuyFillsProduceWeightedAverage() {
        // 50 @ 10.00, then 50 @ 12.00 -> avg = 11.00, quantity = 100 (matches spec example)
        List<ExecutedFill> fills = List.of(
                new ExecutedFill("ACME", OrderSide.BUY, new BigDecimal("50"), new BigDecimal("10.00"), Instant.now()),
                new ExecutedFill("ACME", OrderSide.BUY, new BigDecimal("50"), new BigDecimal("12.00"), Instant.now())
        );

        Map<String, HoldingsResolver.PositionSnapshot> positions = resolver.resolvePositions(fills);

        assertTrue(positions.containsKey("ACME"));
        HoldingsResolver.PositionSnapshot snapshot = positions.get("ACME");
        assertEquals(new BigDecimal("100"), snapshot.quantity());
        assertEquals(0, snapshot.averageBuyPrice().setScale(2, java.math.RoundingMode.HALF_UP).compareTo(new BigDecimal("11.00")));
    }

    @Test
    @DisplayName("AC-10: a fully-sold symbol (net quantity zero) is excluded from results")
    void fullySoldSymbolIsExcluded() {
        List<ExecutedFill> fills = List.of(
                new ExecutedFill("ACME", OrderSide.BUY, new BigDecimal("10"), new BigDecimal("10.00"), Instant.now()),
                new ExecutedFill("ACME", OrderSide.SELL, new BigDecimal("10"), new BigDecimal("11.00"), Instant.now())
        );

        Map<String, HoldingsResolver.PositionSnapshot> positions = resolver.resolvePositions(fills);

        assertFalse(positions.containsKey("ACME"));
    }

    @Test
    @DisplayName("AC-09: a SELL fill reduces quantity but does not change average buy price of remaining shares")
    void sellFillDoesNotChangeAverageBuyPrice() {
        List<ExecutedFill> fills = List.of(
                new ExecutedFill("ACME", OrderSide.BUY, new BigDecimal("100"), new BigDecimal("10.00"), Instant.now()),
                new ExecutedFill("ACME", OrderSide.SELL, new BigDecimal("40"), new BigDecimal("15.00"), Instant.now())
        );

        Map<String, HoldingsResolver.PositionSnapshot> positions = resolver.resolvePositions(fills);

        HoldingsResolver.PositionSnapshot snapshot = positions.get("ACME");
        assertEquals(new BigDecimal("60"), snapshot.quantity());
        // average buy price of remaining shares is still 10.00, NOT influenced by the 15.00 sell price
        assertEquals(0, snapshot.averageBuyPrice().setScale(2, java.math.RoundingMode.HALF_UP).compareTo(new BigDecimal("10.00")));
    }

    @Test
    @DisplayName("Empty fill history resolves to no positions")
    void emptyFillHistoryResolvesToNoPositions() {
        Map<String, HoldingsResolver.PositionSnapshot> positions = resolver.resolvePositions(List.of());
        assertTrue(positions.isEmpty());
    }
}
