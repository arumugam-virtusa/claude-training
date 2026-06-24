package com.marketscope.order.repository;

import com.marketscope.domain.order.OrderStatus;
import com.marketscope.order.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {

    List<Order> findAllByCustomerId(UUID customerId);

    List<Order> findAllByCustomerIdAndStatus(UUID customerId, OrderStatus status);

    List<Order> findAllByCustomerIdAndSymbolAndStatus(UUID customerId, String symbol, OrderStatus status);

    List<Order> findAllByStatus(OrderStatus status);
}
