package com.marketscope.domain.portfolio;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("AC-09")
class PnlCalculatorTest {

    private final PnlCalculator calculator = new PnlCalculator();

    @Test
    @DisplayName("AC-09: exact spec example — 100 shares avg 11.00, quote 14.00 -> totalInvested 1100.00, currentValue 1400.00, absolutePnl 300.00, percentPnl ~27.2727")
    void specExampleProducesExactFigures() {
        HoldingsResolver.PositionSnapshot snapshot =
                new HoldingsResolver.PositionSnapshot(new BigDecimal("100"), new BigDecimal("11.00"));
        Holding holding = calculator.computeHolding("ACME", snapshot, new BigDecimal("14.00"));

        assertEquals(0, holding.totalInvested().compareTo(new BigDecimal("1100.00")));
        assertEquals(0, holding.currentValue().compareTo(new BigDecimal("1400.00")));

        PortfolioSummary summary = calculator.computeSummary(List.of(holding));

        assertEquals(0, summary.totalInvested().compareTo(new BigDecimal("1100.00")));
        assertEquals(0, summary.currentValue().compareTo(new BigDecimal("1400.00")));
        assertEquals(0, summary.absolutePnl().compareTo(new BigDecimal("300.00")));
        // (300 / 1100) * 100 = 27.272727... -> scale 4 HALF_UP = 27.2727
        assertEquals(0, summary.percentPnl().compareTo(new BigDecimal("27.2727")));
    }

    @Test
    @DisplayName("AC-09: zero totalInvested returns percentPnl = 0, never throws")
    void zeroTotalInvestedReturnsZeroPercent() {
        PortfolioSummary summary = calculator.computeSummary(List.of());
        assertEquals(0, summary.totalInvested().compareTo(BigDecimal.ZERO));
        assertEquals(0, summary.percentPnl().compareTo(BigDecimal.ZERO));
    }

    @Test
    @DisplayName("AC-10: dailyPercentChange computes (current - previousClose) / previousClose * 100")
    void dailyPercentChangeComputesCorrectly() {
        BigDecimal change = calculator.dailyPercentChange(new BigDecimal("110.00"), new BigDecimal("100.00"));
        assertEquals(0, change.compareTo(new BigDecimal("10.0000")));
    }

    @Test
    @DisplayName("AC-10: dailyPercentChange guards against zero previousClose")
    void dailyPercentChangeGuardsZeroPreviousClose() {
        BigDecimal change = calculator.dailyPercentChange(new BigDecimal("50.00"), BigDecimal.ZERO);
        assertEquals(0, change.setScale(4, RoundingMode.HALF_UP).compareTo(BigDecimal.ZERO));
    }

    @Test
    @DisplayName("AC-10: dailyPercentChange handles a negative (loser) change correctly")
    void dailyPercentChangeHandlesLoser() {
        BigDecimal change = calculator.dailyPercentChange(new BigDecimal("90.00"), new BigDecimal("100.00"));
        assertEquals(0, change.compareTo(new BigDecimal("-10.0000")));
    }
}
