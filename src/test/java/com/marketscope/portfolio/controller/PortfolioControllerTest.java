package com.marketscope.portfolio.controller;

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
@Tag("AC-09")
class PortfolioControllerTest {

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
                "pfcust-" + System.nanoTime() + "@marketscope.test",
                passwordEncoder.encode("CustPass123"), Role.CUSTOMER, AccountStatus.ACTIVE, new BigDecimal("100000.00")));
        Stock stock = stockRepository.save(new Stock("PFLX", "Portfolio Test Co", "Technology", "NYSE-SIM", new BigDecimal("14.00")));
    }

    private String tokenFor(User user) {
        return jwtService.issueToken(user.getId(), user.getEmail(), user.getRole().name());
    }

    /**
     * Directly persists two EXECUTED fills via the repository (bypassing OrderService) so this
     * test isolates AC-09's read-side computation from AC-06/08's write-side logic, which are
     * covered separately in OrderControllerTest.
     */
    private void seedExecutedFill(String symbol, OrderSide side, BigDecimal quantity, BigDecimal price) throws Exception {
        Order order = new Order(customer.getId(), symbol, side, OrderType.MARKET, null, quantity);
        Field statusField = findField(Order.class, "status");
        Field quoteField = findField(Order.class, "quoteAtExecution");
        statusField.setAccessible(true);
        quoteField.setAccessible(true);
        statusField.set(order, OrderStatus.EXECUTED);
        quoteField.set(order, price);
        orderRepository.save(order);
    }

    private Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        return clazz.getDeclaredField(name);
    }

    @Test
    @DisplayName("AC-09: portfolio summary matches the exact spec example (50@10 + 50@12, quote 14.00)")
    void portfolioSummaryMatchesSpecExample() throws Exception {
        seedExecutedFill("PFLX", OrderSide.BUY, new BigDecimal("50"), new BigDecimal("10.00"));
        seedExecutedFill("PFLX", OrderSide.BUY, new BigDecimal("50"), new BigDecimal("12.00"));

        mockMvc.perform(get("/api/portfolio")
                        .header("Authorization", "Bearer " + tokenFor(customer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalInvested").value(org.hamcrest.Matchers.closeTo(1100.00, 0.001)))
                .andExpect(jsonPath("$.currentValue").value(org.hamcrest.Matchers.closeTo(1400.00, 0.001)))
                .andExpect(jsonPath("$.absolutePnl").value(org.hamcrest.Matchers.closeTo(300.00, 0.001)))
                .andExpect(jsonPath("$.holdings[0].quantity").value(org.hamcrest.Matchers.closeTo(100, 0.001)))
                .andExpect(jsonPath("$.holdings[0].averageBuyPrice").value(org.hamcrest.Matchers.closeTo(11.00, 0.001)));
    }

    @Test
    @DisplayName("AC-09: a customer with no executed orders gets percentPnl = 0, not an error")
    void noExecutedOrdersReturnsZeroPercent() throws Exception {
        mockMvc.perform(get("/api/portfolio")
                        .header("Authorization", "Bearer " + tokenFor(customer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalInvested").value(org.hamcrest.Matchers.closeTo(0.00, 0.001)))
                .andExpect(jsonPath("$.percentPnl").value(org.hamcrest.Matchers.closeTo(0.00, 0.001)));
    }
}
