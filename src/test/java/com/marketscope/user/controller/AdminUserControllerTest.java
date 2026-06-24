package com.marketscope.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marketscope.config.security.JwtService;
import com.marketscope.domain.user.AccountStatus;
import com.marketscope.domain.user.Role;
import com.marketscope.user.User;
import com.marketscope.user.repository.RoleChangeAuditRepository;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Tag("AC-02")
class AdminUserControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleChangeAuditRepository auditRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtService jwtService;

    private User admin;
    private User customer;
    private User secondAdmin;

    @BeforeEach
    void setUp() {
        admin = userRepository.save(new User(
                "admin2-" + System.nanoTime() + "@marketscope.test",
                passwordEncoder.encode("AdminPass123"), Role.ADMIN, AccountStatus.ACTIVE, BigDecimal.ZERO));
        secondAdmin = userRepository.save(new User(
                "admin3-" + System.nanoTime() + "@marketscope.test",
                passwordEncoder.encode("AdminPass123"), Role.ADMIN, AccountStatus.ACTIVE, BigDecimal.ZERO));
        customer = userRepository.save(new User(
                "cust-" + System.nanoTime() + "@marketscope.test",
                passwordEncoder.encode("CustPass123"), Role.CUSTOMER, AccountStatus.ACTIVE, new BigDecimal("10000.00")));
    }

    private String tokenFor(User user) {
        return jwtService.issueToken(user.getId(), user.getEmail(), user.getRole().name());
    }

    @Test
    @DisplayName("AC-02: ADMIN can change a CUSTOMER's role; an audit row is created with actor and timestamp")
    void adminChangingCustomerRoleIsAuditedWithActor() throws Exception {
        String body = objectMapper.writeValueAsString(java.util.Map.of("newRole", "ADMIN"));

        mockMvc.perform(patch("/api/admin/users/{id}/role", customer.getId())
                        .header("Authorization", "Bearer " + tokenFor(admin))
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));

        List<com.marketscope.user.RoleChangeAudit> audits = auditRepository.findAllByTargetUserId(customer.getId());
        assertThat(audits).hasSize(1);
        assertThat(audits.get(0).getActorUserId()).isEqualTo(admin.getId());
        assertThat(audits.get(0).getPreviousRole()).isEqualTo(Role.CUSTOMER);
        assertThat(audits.get(0).getNewRole()).isEqualTo(Role.ADMIN);
        assertThat(audits.get(0).getTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("AC-02 role boundary: a CUSTOMER calling the admin role-change endpoint receives 403")
    void customerCallingAdminEndpointReceives403() throws Exception {
        String body = objectMapper.writeValueAsString(java.util.Map.of("newRole", "ADMIN"));

        mockMvc.perform(patch("/api/admin/users/{id}/role", customer.getId())
                        .header("Authorization", "Bearer " + tokenFor(customer))
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("AC-02 edge case: demoting the last remaining ADMIN is rejected with 409")
    void demotingLastAdminIsRejected() throws Exception {
        // Demote every admin except `admin` down to a single remaining admin first.
        secondAdmin.setRole(Role.CUSTOMER);
        userRepository.save(secondAdmin);

        String body = objectMapper.writeValueAsString(java.util.Map.of("newRole", "CUSTOMER"));

        mockMvc.perform(patch("/api/admin/users/{id}/role", admin.getId())
                        .header("Authorization", "Bearer " + tokenFor(admin))
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isConflict());
    }
}
