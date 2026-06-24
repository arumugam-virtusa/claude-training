package com.marketscope;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * MarketScope — AI-Native Engineer Capstone BC-AINE-006.
 * See docs/business-case.md and specs/app_spec.md for full context.
 *
 * @EnableScheduling powers SimulatedMarketDataFeed's tick() method (the market data feed stub).
 */
@SpringBootApplication
@EnableScheduling
public class MarketScopeApplication {

    public static void main(String[] args) {
        SpringApplication.run(MarketScopeApplication.class, args);
    }
}
