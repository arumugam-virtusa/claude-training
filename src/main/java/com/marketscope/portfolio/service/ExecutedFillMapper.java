package com.marketscope.portfolio.service;

import com.marketscope.domain.order.OrderStatus;
import com.marketscope.domain.portfolio.ExecutedFill;
import com.marketscope.order.Order;
import com.marketscope.order.repository.OrderRepository;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Adapts Order JPA entities into the domain layer's ExecutedFill value objects. The domain
 * layer (com.marketscope.domain.*) must never depend on JPA entity types directly — see
 * src/main/java/com/marketscope/domain/CLAUDE.md — so this mapping lives at the service layer,
 * the boundary between persistence and domain.
 */
@Component
public class ExecutedFillMapper {

    private final OrderRepository orderRepository;

    public ExecutedFillMapper(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * @return the customer's EXECUTED order fills, sorted chronologically by createdAt — the
     * order HoldingsResolver requires for its fold-over-fills computation.
     */
    public List<ExecutedFill> executedFillsFor(UUID customerId) {
        List<Order> executedOrders = orderRepository.findAllByCustomerIdAndStatus(customerId, OrderStatus.EXECUTED);
        return executedOrders.stream()
                .sorted(Comparator.comparing(Order::getCreatedAt))
                .map(o -> new ExecutedFill(o.getSymbol(), o.getSide(), o.getQuantity(), o.getQuoteAtExecution(), o.getCreatedAt()))
                .toList();
    }
}
