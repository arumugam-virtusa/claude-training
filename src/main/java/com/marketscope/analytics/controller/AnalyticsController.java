package com.marketscope.analytics.controller;

import com.marketscope.analytics.dto.AnalyticsDtos.DailyStatsResponse;
import com.marketscope.analytics.service.AnalyticsService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * specs/analytics_spec.md AC-10. CUSTOMER-scoped daily gainers/losers.
 */
@RestController
@RequestMapping("/api/analytics")
@PreAuthorize("hasRole('CUSTOMER')")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/daily")
    @PreAuthorize("hasRole('CUSTOMER')")
    public DailyStatsResponse daily(Authentication authentication) {
        UUID customerId = UUID.fromString(authentication.getName());
        return new DailyStatsResponse(
                analyticsService.gainers(customerId),
                analyticsService.losers(customerId));
    }
}
