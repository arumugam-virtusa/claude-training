package com.marketscope.order.dto;

import com.marketscope.domain.order.OrderSide;
import com.marketscope.domain.order.OrderStatus;
import com.marketscope.domain.order.OrderType;
import com.marketscope.order.Order;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class OrderDtos {

    /**
     * Deliberately has no createdAt/resolvedAt/status field — there is nothing for the client
     * to supply that could be mistakenly trusted, per AC-06's server-side timestamp requirement.
     */
    public record PlaceOrderRequest(
            @NotBlank String symbol,
            @NotNull OrderSide side,
            @NotNull OrderType type,
            BigDecimal limitPrice, // required if type == LIMIT, ignored/null if MARKET
            @NotNull @DecimalMin(value = "0.00000001") BigDecimal quantity
    ) {
    }

    public record OrderResponse(
            UUID id,
            String symbol,
            OrderSide side,
            OrderType type,
            BigDecimal limitPrice,
            BigDecimal quantity,
            OrderStatus status,
            BigDecimal quoteAtExecution,
            Instant createdAt,
            Instant resolvedAt
    ) {
        public static OrderResponse from(Order order) {
            return new OrderResponse(
                    order.getId(), order.getSymbol(), order.getSide(), order.getType(),
                    order.getLimitPrice(), order.getQuantity(), order.getStatus(),
                    order.getQuoteAtExecution(), order.getCreatedAt(), order.getResolvedAt());
        }
    }
}
