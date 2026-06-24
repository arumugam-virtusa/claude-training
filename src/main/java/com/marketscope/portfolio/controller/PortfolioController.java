package com.marketscope.portfolio.controller;

import com.marketscope.domain.portfolio.PortfolioSummary;
import com.marketscope.portfolio.dto.PortfolioDtos.PortfolioResponse;
import com.marketscope.portfolio.service.PortfolioService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * specs/portfolio_spec.md AC-09. CUSTOMER-only.
 */
@RestController
@RequestMapping("/api/portfolio")
@PreAuthorize("hasRole('CUSTOMER')")
public class PortfolioController {

    private final PortfolioService portfolioService;

    public PortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @GetMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public PortfolioResponse getPortfolio(Authentication authentication) {
        UUID customerId = UUID.fromString(authentication.getName());
        PortfolioSummary summary = portfolioService.computeSummary(customerId);
        return PortfolioResponse.from(summary);
    }
}
