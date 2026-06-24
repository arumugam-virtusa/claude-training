package com.marketscope.order.controller;

import com.marketscope.order.Order;
import com.marketscope.order.dto.OrderDtos.OrderResponse;
import com.marketscope.order.repository.OrderRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Platform-wide order view for audit purposes, per docs/business-case.md §6.2 "Order Audit &
 * Statistics." ADMIN-only.
 */
@RestController
@RequestMapping("/api/admin/orders")
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {

    private final OrderRepository orderRepository;

    public AdminOrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<OrderResponse> listAll() {
        return orderRepository.findAll().stream().map(OrderResponse::from).toList();
    }
}
