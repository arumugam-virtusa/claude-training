package com.marketscope.catalog.dto;

import com.marketscope.catalog.Stock;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class StockDtos {

    public record CreateStockRequest(
            @NotBlank String symbol,
            @NotBlank String companyName,
            @NotBlank String sector,
            @NotBlank String exchange,
            BigDecimal initialQuote
    ) {
    }

    public record UpdateStockRequest(
            String companyName,
            String sector,
            String exchange
    ) {
    }

    public record StockResponse(
            UUID id,
            String symbol,
            String companyName,
            String sector,
            String exchange,
            Stock.StockStatus status,
            BigDecimal lastQuote,
            Instant updatedAt
    ) {
        public static StockResponse from(Stock stock) {
            return new StockResponse(
                    stock.getId(), stock.getSymbol(), stock.getCompanyName(), stock.getSector(),
                    stock.getExchange(), stock.getStatus(), stock.getLastQuote(), stock.getUpdatedAt());
        }
    }
}
