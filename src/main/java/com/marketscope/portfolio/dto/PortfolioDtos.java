package com.marketscope.portfolio.dto;

import com.marketscope.domain.portfolio.Holding;
import com.marketscope.domain.portfolio.PortfolioSummary;

import java.math.BigDecimal;
import java.util.List;

public class PortfolioDtos {

    public record HoldingResponse(
            String symbol,
            BigDecimal quantity,
            BigDecimal averageBuyPrice,
            BigDecimal currentQuote,
            BigDecimal currentValue,
            BigDecimal totalInvested
    ) {
        public static HoldingResponse from(Holding h) {
            return new HoldingResponse(
                    h.symbol(), h.quantity(), h.averageBuyPrice(), h.currentQuote(),
                    h.currentValue(), h.totalInvested());
        }
    }

    public record PortfolioResponse(
            List<HoldingResponse> holdings,
            BigDecimal totalInvested,
            BigDecimal currentValue,
            BigDecimal absolutePnl,
            BigDecimal percentPnl
    ) {
        public static PortfolioResponse from(PortfolioSummary summary) {
            return new PortfolioResponse(
                    summary.holdings().stream().map(HoldingResponse::from).toList(),
                    summary.totalInvested(), summary.currentValue(),
                    summary.absolutePnl(), summary.percentPnl());
        }
    }
}
