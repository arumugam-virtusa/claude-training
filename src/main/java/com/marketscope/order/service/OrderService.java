package com.marketscope.order.service;

import com.marketscope.catalog.Stock;
import com.marketscope.catalog.repository.StockRepository;
import com.marketscope.domain.order.*;
import com.marketscope.order.Order;
import com.marketscope.order.repository.OrderRepository;
import com.marketscope.user.User;
import com.marketscope.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * specs/order_spec.md AC-06, AC-07, AC-08. Owned end-to-end by the order-lifecycle-agent
 * (.claude/agents/order-lifecycle-agent.md). All status transitions go through
 * OrderLifecyclePolicy; all fund/holdings checks go through FundsCheckPolicy. This is the only
 * service permitted to call Order.transitionTo(...) — see Order.java's javadoc and
 * .claude/hooks/executed-order-immutability-check.sh.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final StockRepository stockRepository;
    private final UserRepository userRepository;
    private final OrderLifecyclePolicy lifecyclePolicy;
    private final FundsCheckPolicy fundsCheckPolicy;

    public OrderService(
            OrderRepository orderRepository,
            StockRepository stockRepository,
            UserRepository userRepository,
            OrderLifecyclePolicy lifecyclePolicy,
            FundsCheckPolicy fundsCheckPolicy) {
        this.orderRepository = orderRepository;
        this.stockRepository = stockRepository;
        this.userRepository = userRepository;
        this.lifecyclePolicy = lifecyclePolicy;
        this.fundsCheckPolicy = fundsCheckPolicy;
    }

    public List<Order> listForCustomer(UUID customerId) {
        return orderRepository.findAllByCustomerId(customerId);
    }

    /**
     * AC-06: creates the order PENDING with a server-side timestamp.
     * AC-08: a BUY order is rejected before any row is persisted if funds are insufficient.
     *
     * For simplicity in this capstone reference implementation, MARKET BUY orders are
     * funds-checked and then immediately executed in the same transaction (the "stubbed
     * execution" called for in docs/business-case.md §1) rather than staying PENDING — LIMIT
     * orders remain PENDING until a separate execution trigger (out of scope to implement a
     * matching engine for; see specs/app_spec.md out-of-scope list).
     */
    @Transactional
    public Order placeOrder(UUID customerId, String symbol, OrderSide side, OrderType type,
                             BigDecimal limitPrice, BigDecimal quantity) {

        Stock stock = stockRepository.findBySymbol(symbol.toUpperCase())
                .orElseThrow(() -> new NoSuchElementException("Stock not found: " + symbol));
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new NoSuchElementException("Customer not found: " + customerId));

        BigDecimal effectivePrice = (type == OrderType.LIMIT) ? limitPrice : stock.getLastQuote();

        if (side == OrderSide.BUY) {
            fundsCheckPolicy.assertSufficientFunds(effectivePrice, quantity, customer.getAvailableCash());
        } else {
            BigDecimal held = currentHoldingQuantity(customerId, symbol.toUpperCase());
            fundsCheckPolicy.assertSufficientHoldings(symbol.toUpperCase(), quantity, held);
        }

        Order order = new Order(customerId, symbol, side, type, limitPrice, quantity); // AC-06: PENDING, server timestamp

        if (type == OrderType.MARKET) {
            executeImmediately(order, customer, stock, effectivePrice);
        }
        // LIMIT orders remain PENDING — out of scope to implement a price-trigger matching loop.

        return orderRepository.save(order);
    }

    /**
     * AC-07: cancel is only legal from PENDING. Any other status raises
     * InvalidOrderStateException via OrderLifecyclePolicy, and the order row is left completely
     * unchanged (we check-then-act, we never partially apply a cancel).
     */
    @Transactional
    public Order cancel(UUID customerId, UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Order not found: " + orderId));
        if (!order.getCustomerId().equals(customerId)) {
            throw new NoSuchElementException("Order not found: " + orderId); // don't leak existence
        }

        lifecyclePolicy.assertTransitionAllowed(order.getStatus(), OrderStatus.CANCELLED); // AC-07

        order.transitionTo(OrderStatus.CANCELLED, null);
        return orderRepository.save(order);
    }

    private void executeImmediately(Order order, User customer, Stock stock, BigDecimal executionQuote) {
        lifecyclePolicy.assertTransitionAllowed(order.getStatus(), OrderStatus.EXECUTED); // AC-07

        BigDecimal totalAmount = executionQuote.multiply(order.getQuantity());
        if (order.getSide() == OrderSide.BUY) {
            customer.setAvailableCash(customer.getAvailableCash().subtract(totalAmount));
        } else {
            customer.setAvailableCash(customer.getAvailableCash().add(totalAmount));
        }
        userRepository.save(customer);

        order.transitionTo(OrderStatus.EXECUTED, executionQuote);
    }

    /**
     * Sums EXECUTED BUY quantity minus EXECUTED SELL quantity for a symbol — used for the
     * SELL-side holdings check (AC-08's sibling rule). This intentionally does NOT reuse
     * HoldingsResolver here to avoid a circular module dependency (order -> portfolio domain);
     * it is a simpler net-quantity-only calculation sufficient for this guard. The authoritative,
     * fuller holdings view (with average buy price) lives in the portfolio/analytics modules via
     * HoldingsResolver, as documented in src/main/java/com/marketscope/order/CLAUDE.md.
     */
    private BigDecimal currentHoldingQuantity(UUID customerId, String symbol) {
        List<Order> executedOrders = orderRepository.findAllByCustomerIdAndSymbolAndStatus(
                customerId, symbol, OrderStatus.EXECUTED);
        BigDecimal net = BigDecimal.ZERO;
        for (Order o : executedOrders) {
            net = (o.getSide() == OrderSide.BUY) ? net.add(o.getQuantity()) : net.subtract(o.getQuantity());
        }
        return net;
    }
}
