package com.marketscope.order;

import com.marketscope.domain.order.OrderSide;
import com.marketscope.domain.order.OrderStatus;
import com.marketscope.domain.order.OrderType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * specs/order_spec.md. Once status == EXECUTED, no field on this entity may be mutated again
 * (NFR-02, AC-07) — see src/main/java/com/marketscope/order/CLAUDE.md and
 * .claude/hooks/executed-order-immutability-check.sh. Setters for status/resolvedAt exist only
 * to support the one designated transition path in OrderService, guarded by
 * OrderLifecyclePolicy — they are not called anywhere else in this codebase.
 */
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID customerId;

    @Column(nullable = false)
    private String symbol;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderSide side;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderType type;

    @Column(precision = 19, scale = 4)
    private BigDecimal limitPrice; // null for MARKET orders

    @Column(nullable = false, precision = 19, scale = 8)
    private BigDecimal quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(precision = 19, scale = 4)
    private BigDecimal quoteAtExecution; // set only on EXECUTED

    @Column(nullable = false)
    private Instant createdAt; // server-set, immutable once written

    private Instant resolvedAt; // set on EXECUTED/CANCELLED/REJECTED, immutable once written

    protected Order() {
        // JPA
    }

    public Order(UUID customerId, String symbol, OrderSide side, OrderType type, BigDecimal limitPrice, BigDecimal quantity) {
        this.customerId = customerId;
        this.symbol = symbol.toUpperCase();
        this.side = side;
        this.type = type;
        this.limitPrice = limitPrice;
        this.quantity = quantity;
        this.status = OrderStatus.PENDING; // AC-06: always created PENDING
        this.createdAt = Instant.now(); // AC-06: server-side timestamp, never client-supplied
    }

    public UUID getId() {
        return id;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public String getSymbol() {
        return symbol;
    }

    public OrderSide getSide() {
        return side;
    }

    public OrderType getType() {
        return type;
    }

    public BigDecimal getLimitPrice() {
        return limitPrice;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public BigDecimal getQuoteAtExecution() {
        return quoteAtExecution;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    /**
     * The ONLY method permitted to transition this order's status. Callers (OrderService) must
     * have already validated the transition via OrderLifecyclePolicy before calling this — this
     * method itself does not re-validate, by design, to keep the single source of transition
     * authority in the domain policy rather than duplicated here.
     */
    public void transitionTo(OrderStatus newStatus, BigDecimal executionQuote) {
        this.status = newStatus;
        this.resolvedAt = Instant.now();
        if (newStatus == OrderStatus.EXECUTED) {
            this.quoteAtExecution = executionQuote;
        }
    }
}
