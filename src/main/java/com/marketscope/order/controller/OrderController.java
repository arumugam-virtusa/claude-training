package com.marketscope.order.controller;

import com.marketscope.order.Order;
import com.marketscope.order.dto.OrderDtos.OrderResponse;
import com.marketscope.order.dto.OrderDtos.PlaceOrderRequest;
import com.marketscope.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * specs/order_spec.md AC-06, AC-07, AC-08. CUSTOMER-only.
 */
@RestController
@RequestMapping("/api/orders")
@PreAuthorize("hasRole('CUSTOMER')")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<OrderResponse> place(
            @Valid @RequestBody PlaceOrderRequest request, Authentication authentication) {
        UUID customerId = UUID.fromString(authentication.getName());
        Order order = orderService.placeOrder(
                customerId, request.symbol(), request.side(), request.type(),
                request.limitPrice(), request.quantity());
        return ResponseEntity.status(HttpStatus.CREATED).body(OrderResponse.from(order));
    }

    @GetMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<OrderResponse> list(Authentication authentication) {
        UUID customerId = UUID.fromString(authentication.getName());
        return orderService.listForCustomer(customerId).stream().map(OrderResponse::from).toList();
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('CUSTOMER')")
    public OrderResponse cancel(@PathVariable UUID id, Authentication authentication) {
        UUID customerId = UUID.fromString(authentication.getName());
        Order order = orderService.cancel(customerId, id);
        return OrderResponse.from(order);
    }
}
