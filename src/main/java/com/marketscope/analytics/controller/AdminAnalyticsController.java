package com.marketscope.analytics.controller;

import com.marketscope.analytics.service.AnalyticsService;
import com.marketscope.domain.order.OrderStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * docs/business-case.md §6.2 "Order Audit & Statistics." ADMIN-only.
 */
@RestController
@RequestMapping("/api/admin/analytics")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAnalyticsController {

    private final AnalyticsService analyticsService;

    public AdminAnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/orders")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<OrderStatus, Long> orderVolumeByStatus() {
        return analyticsService.orderVolumeByStatus();
    }
}
