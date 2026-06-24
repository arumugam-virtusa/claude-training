package com.marketscope.config;

import com.marketscope.domain.order.FundsCheckPolicy;
import com.marketscope.domain.order.OrderLifecyclePolicy;
import com.marketscope.domain.portfolio.HoldingsResolver;
import com.marketscope.domain.portfolio.PnlCalculator;
import com.marketscope.domain.user.LastAdminGuard;
import com.marketscope.domain.watchlist.WatchlistLimitPolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The domain package (com.marketscope.domain.*) is deliberately plain Java with zero Spring
 * annotations — see src/main/java/com/marketscope/domain/CLAUDE.md. This config class is the
 * single place those plain classes are wired as beans for injection into services.
 */
@Configuration
public class DomainBeansConfig {

    @Bean
    public OrderLifecyclePolicy orderLifecyclePolicy() {
        return new OrderLifecyclePolicy();
    }

    @Bean
    public FundsCheckPolicy fundsCheckPolicy() {
        return new FundsCheckPolicy();
    }

    @Bean
    public LastAdminGuard lastAdminGuard() {
        return new LastAdminGuard();
    }

    @Bean
    public WatchlistLimitPolicy watchlistLimitPolicy() {
        return new WatchlistLimitPolicy();
    }

    @Bean
    public HoldingsResolver holdingsResolver() {
        return new HoldingsResolver();
    }

    @Bean
    public PnlCalculator pnlCalculator() {
        return new PnlCalculator();
    }
}
