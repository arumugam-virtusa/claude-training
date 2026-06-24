package com.marketscope.analytics.dto;

import java.math.BigDecimal;
import java.util.List;

public class AnalyticsDtos {

    public record SymbolChange(String symbol, BigDecimal dailyPercentChange, BigDecimal currentQuote) {
    }

    public record DailyStatsResponse(List<SymbolChange> gainers, List<SymbolChange> losers) {
    }

    public record OrderVolumeByStatus(String status, long count) {
    }

    public record MostTradedSymbol(String symbol, long executedOrderCount) {
    }

    public record AdminOrderStatsResponse(
            List<OrderVolumeByStatus> volumeByStatus,
            List<MostTradedSymbol> mostTraded
    ) {
    }
}
