package com.marketscope.order.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marketscope.catalog.Stock;
import com.marketscope.catalog.repository.StockRepository;
import com.marketscope.config.security.JwtService;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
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
    private Stock stock;

    @BeforeEach
    void setUp() {
        customer = userRepository.save(new User(
                "ordcust-" + System.nanoTime() + "@marketscope.test",
                passwordEncoder.encode("CustPass123"), Role.CUSTOMER, AccountStatus.ACTIVE, new BigDecimal("500.00")));
        stock = stockRepository.save(new Stock("ORDX", "Order Test Co", "Technology", "NYSE-SIM", new BigDecimal("10.00")));
    }

    private String tokenFor(User user) {
        return jwtService.issueToken(user.getId(), user.getEmail(), user.getRole().name());
    }

    @Test
    @Tag("AC-06")
    @DisplayName("AC-06: placing a market order creates it with a server-side timestamp, ignoring any client-supplied timestamp")
    void placingOrderSetsServerTimestamp() throws Exception {
        String body = "{\"symbol\":\"ORDX\",\"side\":\"BUY\",\"type\":\"MARKET\",\"quantity\":10,"
                + "\"createdAt\":\"1999-01-01T00:00:00Z\"}"; // extra field, should be ignored (no such field on DTO)

        mockMvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer " + tokenFor(customer))
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.createdAt").exists());

        List<Order> orders = orderRepository.findAllByCustomerId(customer.getId());
        assertThat(orders).hasSize(1);
        assertThat(orders.get(0).getCreatedAt().getEpochSecond()).isGreaterThan(0L);
        assertThat(orders.get(0).getCreatedAt().toString()).doesNotContain("1999");
    }

    @Test
    @Tag("AC-07")
    @DisplayName("AC-07: cancelling an already-EXECUTED order is rejected with 409 and the order is unchanged")
    void cancellingExecutedOrderIsRejected() throws Exception {
        String body = "{\"symbol\":\"ORDX\",\"side\":\"BUY\",\"type\":\"MARKET\",\"quantity\":5}";

        String response = mockMvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer " + tokenFor(customer))
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("EXECUTED")) // MARKET orders execute immediately in this reference impl
                .andReturn().getResponse().getContentAsString();

        String orderId = objectMapper.readTree(response).get("id").asText();

        mockMvc.perform(post("/api/orders/{id}/cancel", orderId)
                        .header("Authorization", "Bearer " + tokenFor(customer)))
                .andExpect(status().isConflict());

        Optional<Order> unchanged = orderRepository.findById(java.util.UUID.fromString(orderId));
        assertThat(unchanged).isPresent();
        assertThat(unchanged.get().getStatus().name()).isEqualTo("EXECUTED");
    }

    @Test
    @Tag("AC-07")
    @DisplayName("AC-07: cancelling a PENDING limit order succeeds")
    void cancellingPendingLimitOrderSucceeds() throws Exception {
        String body = "{\"symbol\":\"ORDX\",\"side\":\"BUY\",\"type\":\"LIMIT\",\"limitPrice\":5.00,\"quantity\":5}";

        String response = mockMvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer " + tokenFor(customer))
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();

        String orderId = objectMapper.readTree(response).get("id").asText();

        mockMvc.perform(post("/api/orders/{id}/cancel", orderId)
                        .header("Authorization", "Bearer " + tokenFor(customer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    @Tag("AC-08")
    @DisplayName("AC-08: a BUY order whose total cost exceeds available cash is rejected with 409, no order persisted")
    void insufficientFundsRejectsOrder() throws Exception {
        // customer has 500.00 available; 100 shares @ 10.00 = 1000.00 > 500.00
        String body = "{\"symbol\":\"ORDX\",\"side\":\"BUY\",\"type\":\"MARKET\",\"quantity\":100}";

        mockMvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer " + tokenFor(customer))
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isConflict());

        assertThat(orderRepository.findAllByCustomerId(customer.getId())).isEmpty();

        User unchanged = userRepository.findById(customer.getId()).orElseThrow();
        assertThat(unchanged.getAvailableCash()).isEqualTo(new BigDecimal("500.00"));
    }

    @Test
    @Tag("AC-08")
    @DisplayName("AC-08: a BUY order within available cash succeeds and deducts the correct amount")
    void sufficientFundsAllowsOrderAndDeductsCash() throws Exception {
        // 40 shares @ 10.00 = 400.00 <= 500.00
        String body = "{\"symbol\":\"ORDX\",\"side\":\"BUY\",\"type\":\"MARKET\",\"quantity\":40}";

        mockMvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer " + tokenFor(customer))
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("EXECUTED"));

        User updated = userRepository.findById(customer.getId()).orElseThrow();
        assertThat(updated.getAvailableCash()).isEqualByComparingTo(new BigDecimal("100.00"));
    }
}
