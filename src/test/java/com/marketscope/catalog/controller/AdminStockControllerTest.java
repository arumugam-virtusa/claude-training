package com.marketscope.catalog.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marketscope.catalog.Stock;
import com.marketscope.catalog.repository.StockRepository;
import com.marketscope.config.security.JwtService;
import com.marketscope.domain.user.AccountStatus;
import com.marketscope.domain.user.Role;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Tag("AC-03")
class AdminStockControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private StockRepository stockRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtService jwtService;

    private User admin;
    private User customer;

    @BeforeEach
    void setUp() {
        admin = userRepository.save(new User(
                "catadmin-" + System.nanoTime() + "@marketscope.test",
                passwordEncoder.encode("AdminPass123"), Role.ADMIN, AccountStatus.ACTIVE, BigDecimal.ZERO));
        customer = userRepository.save(new User(
                "catcust-" + System.nanoTime() + "@marketscope.test",
                passwordEncoder.encode("CustPass123"), Role.CUSTOMER, AccountStatus.ACTIVE, new BigDecimal("10000.00")));
    }

    private String tokenFor(User user) {
        return jwtService.issueToken(user.getId(), user.getEmail(), user.getRole().name());
    }

    @Test
    @DisplayName("AC-03: ADMIN soft-deletes a symbol — row still exists in DB with status DELETED, not hard-deleted")
    void softDeleteMarksDeletedWithoutRemovingRow() throws Exception {
        Stock stock = stockRepository.save(new Stock("TSTX", "Test Co", "Technology", "NYSE-SIM", new BigDecimal("50.00")));

        mockMvc.perform(delete("/api/admin/stocks/{id}", stock.getId())
                        .header("Authorization", "Bearer " + tokenFor(admin)))
                .andExpect(status().isNoContent());

        Optional<Stock> stillExists = stockRepository.findById(stock.getId());
        assertThat(stillExists).isPresent(); // row was NOT hard-deleted
        assertThat(stillExists.get().getStatus()).isEqualTo(Stock.StockStatus.DELETED);
    }

    @Test
    @DisplayName("AC-03: deleted symbol is excluded from default GET /api/stocks but visible with includeDeleted=true")
    void deletedSymbolExcludedByDefaultVisibleWithFlag() throws Exception {
        Stock stock = stockRepository.save(new Stock("HIDX", "Hidden Co", "Technology", "NYSE-SIM", new BigDecimal("20.00")));
        stock.markDeleted();
        stockRepository.save(stock);

        mockMvc.perform(get("/api/stocks")
                        .header("Authorization", "Bearer " + tokenFor(customer)))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .jsonPath("$[?(@.symbol=='HIDX')]").isEmpty());

        mockMvc.perform(get("/api/stocks").param("includeDeleted", "true")
                        .header("Authorization", "Bearer " + tokenFor(customer)))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .jsonPath("$[?(@.symbol=='HIDX')]").isNotEmpty());
    }

    @Test
    @DisplayName("AC-03 role boundary: a CUSTOMER calling the admin delete endpoint receives 403")
    void customerCallingAdminDeleteReceives403() throws Exception {
        Stock stock = stockRepository.save(new Stock("BLKX", "Blocked Co", "Technology", "NYSE-SIM", new BigDecimal("30.00")));

        mockMvc.perform(delete("/api/admin/stocks/{id}", stock.getId())
                        .header("Authorization", "Bearer " + tokenFor(customer)))
                .andExpect(status().isForbidden());

        // Confirm nothing changed
        Optional<Stock> unchanged = stockRepository.findById(stock.getId());
        assertThat(unchanged).isPresent();
        assertThat(unchanged.get().getStatus()).isEqualTo(Stock.StockStatus.ACTIVE);
    }

    @Test
    @DisplayName("AC-03: creating a duplicate symbol is rejected with 409")
    void duplicateSymbolRejected() throws Exception {
        stockRepository.save(new Stock("DUPX", "Dup Co", "Technology", "NYSE-SIM", new BigDecimal("40.00")));

        String body = objectMapper.writeValueAsString(java.util.Map.of(
                "symbol", "DUPX", "companyName", "Dup Co 2", "sector", "Technology",
                "exchange", "NYSE-SIM", "initialQuote", "45.00"));

        mockMvc.perform(post("/api/admin/stocks")
                        .header("Authorization", "Bearer " + tokenFor(admin))
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isConflict());
    }
}
