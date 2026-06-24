package com.marketscope.watchlist.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marketscope.catalog.Stock;
import com.marketscope.catalog.repository.StockRepository;
import com.marketscope.config.security.JwtService;
import com.marketscope.domain.user.AccountStatus;
import com.marketscope.domain.user.Role;
import com.marketscope.user.User;
import com.marketscope.user.repository.UserRepository;
import com.marketscope.watchlist.Watchlist;
import com.marketscope.watchlist.repository.WatchlistRepository;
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
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WatchlistControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private WatchlistRepository watchlistRepository;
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
                "wlcust-" + System.nanoTime() + "@marketscope.test",
                passwordEncoder.encode("CustPass123"), Role.CUSTOMER, AccountStatus.ACTIVE, new BigDecimal("10000.00")));
        if (stockRepository.findBySymbol("WLAX").isEmpty()) {
            stockRepository.save(new Stock("WLAX", "Watchlist Co A", "Technology", "NYSE-SIM", new BigDecimal("20.00")));
            stockRepository.save(new Stock("WLBX", "Watchlist Co B", "Technology", "NYSE-SIM", new BigDecimal("30.00")));
        }
    }

    private String tokenFor(User user) {
        return jwtService.issueToken(user.getId(), user.getEmail(), user.getRole().name());
    }

    @Test
    @Tag("AC-04")
    @DisplayName("AC-04: creating an 11th watchlist is rejected with 409")
    void exceedingMaxWatchlistsRejected() throws Exception {
        for (int i = 0; i < 10; i++) {
            watchlistRepository.save(new Watchlist(customer.getId(), "WL-" + i, Set.of("WLAX")));
        }

        String body = objectMapper.writeValueAsString(java.util.Map.of("name", "WL-11", "symbols", Set.of("WLAX")));

        mockMvc.perform(post("/api/watchlists")
                        .header("Authorization", "Bearer " + tokenFor(customer))
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isConflict());
    }

    @Test
    @Tag("AC-05")
    @DisplayName("AC-05: a combined rename + add invalid symbol is rejected, original watchlist is unchanged")
    void atomicUpdateRejectsPartialFailure() throws Exception {
        Watchlist watchlist = watchlistRepository.save(new Watchlist(customer.getId(), "Original Name", Set.of("WLAX")));

        String body = objectMapper.writeValueAsString(java.util.Map.of(
                "newName", "Renamed", "addSymbols", Set.of("NOTREAL"), "removeSymbols", Set.of()));

        mockMvc.perform(patch("/api/watchlists/{id}", watchlist.getId())
                        .header("Authorization", "Bearer " + tokenFor(customer))
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isBadRequest());

        Optional<Watchlist> unchanged = watchlistRepository.findById(watchlist.getId());
        assertThat(unchanged).isPresent();
        assertThat(unchanged.get().getName()).isEqualTo("Original Name"); // rename was NOT applied
        assertThat(unchanged.get().getSymbols()).containsExactly("WLAX"); // add was NOT applied
    }

    @Test
    @Tag("AC-05")
    @DisplayName("AC-05: a valid combined rename + add + remove succeeds atomically")
    void atomicUpdateSucceeds() throws Exception {
        Watchlist watchlist = watchlistRepository.save(new Watchlist(customer.getId(), "Original Name", Set.of("WLAX")));

        String body = objectMapper.writeValueAsString(java.util.Map.of(
                "newName", "Renamed", "addSymbols", Set.of("WLBX"), "removeSymbols", Set.of("WLAX")));

        mockMvc.perform(patch("/api/watchlists/{id}", watchlist.getId())
                        .header("Authorization", "Bearer " + tokenFor(customer))
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isOk());

        Watchlist updated = watchlistRepository.findById(watchlist.getId()).orElseThrow();
        assertThat(updated.getName()).isEqualTo("Renamed");
        assertThat(updated.getSymbols()).containsExactly("WLBX");
    }

    @Test
    @DisplayName("A customer cannot access another customer's watchlist (404, not leaked)")
    void cannotAccessAnotherCustomersWatchlist() throws Exception {
        User otherCustomer = userRepository.save(new User(
                "other-" + System.nanoTime() + "@marketscope.test",
                passwordEncoder.encode("Pass123456"), Role.CUSTOMER, AccountStatus.ACTIVE, BigDecimal.ZERO));
        Watchlist theirs = watchlistRepository.save(new Watchlist(otherCustomer.getId(), "Their List", Set.of("WLAX")));

        mockMvc.perform(delete("/api/watchlists/{id}", theirs.getId())
                        .header("Authorization", "Bearer " + tokenFor(customer)))
                .andExpect(status().isNotFound());
    }
}
