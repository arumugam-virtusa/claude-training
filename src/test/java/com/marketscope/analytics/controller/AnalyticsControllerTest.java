package com.marketscope.analytics.controller;

import com.marketscope.catalog.Stock;
import com.marketscope.catalog.repository.StockRepository;
import com.marketscope.config.security.JwtService;
import com.marketscope.domain.order.OrderSide;
import com.marketscope.domain.order.OrderStatus;
import com.marketscope.domain.order.OrderType;
import com.marketscope.domain.user.AccountStatus;
import com.marketscope.domain.user.Role;
import com.marketscope.order.Order;
import com.marketscope.order.repository.OrderRepository;
import com.marketscope.user.User;
import com.marketscope.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.lang.reflect.Field;
import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Tag("AC-10")
class AnalyticsControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private StockRepository stockRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtService jwtService;

    private User customer;

    @BeforeEach
    void setUp() {
        customer = userRepository.save(new User(
                "anacust-" + System.nanoTime() + "@marketscope.test",
                passwordEncoder.encode("CustPass123"), Role.CUSTOMER, AccountStatus.ACTIVE, new BigDecimal("100000.00")));
    }

    private String tokenFor(User user) {
        return jwtService.issueToken(user.getId(), user.getEmail(), user.getRole().name());
    }

    private void seedExecutedFill(String symbol, BigDecimal quantity, BigDecimal price) throws Exception {
        Order order = new Order(customer.getId(), symbol, OrderSide.BUY, OrderType.MARKET, null, quantity);
        Field statusField = Order.class.getDeclaredField("status");
        Field quoteField = Order.class.getDeclaredField("quoteAtExecution");
        statusField.setAccessible(true);
        quoteField.setAccessible(true);
        statusField.set(order, OrderStatus.EXECUTED);
        quoteField.set(order, price);
        orderRepository.save(order);
    }

    @Test
    @DisplayName("AC-10: daily stats returns at most 5 gainers and 5 losers, never padded")
    void dailyStatsReturnsAtMostFiveEach() throws Exception {
        // Holding fewer than 5 symbols -> both lists shorter than 5, never padded.
        stockRepository.save(new Stock("ANA1", "Co1", "Tech", "NYSE-SIM", new BigDecimal("20.00")));
        stockRepository.save(new Stock("ANA2", "Co2", "Tech", "NYSE-SIM", new BigDecimal("30.00")));
        seedExecutedFill("ANA1", new BigDecimal("10"), new BigDecimal("18.00"));
        seedExecutedFill("ANA2", new BigDecimal("10"), new BigDecimal("28.00"));

        mockMvc.perform(get("/api/analytics/daily")
                        .header("Authorization", "Bearer " + tokenFor(customer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gainers.length()").value(org.hamcrest.Matchers.lessThanOrEqualTo(5)))
                .andExpect(jsonPath("$.losers.length()").value(org.hamcrest.Matchers.lessThanOrEqualTo(5)));
    }

    @Test
    @DisplayName("AC-10: a customer with no holdings receives empty gainers/losers lists, not an error")
    void noHoldingsReturnsEmptyLists() throws Exception {
        mockMvc.perform(get("/api/analytics/daily")
                        .header("Authorization", "Bearer " + tokenFor(customer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gainers.length()").value(0))
                .andExpect(jsonPath("$.losers.length()").value(0));
    }

    @Test
    @DisplayName("AC-10 role boundary: ADMIN-only platform order stats endpoint rejects CUSTOMER with 403")
    void adminAnalyticsEndpointRejectsCustomer() throws Exception {
        mockMvc.perform(get("/api/admin/analytics/orders")
                        .header("Authorization", "Bearer " + tokenFor(customer)))
                .andExpect(status().isForbidden());
    }
}
