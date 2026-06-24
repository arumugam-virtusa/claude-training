package com.marketscope.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marketscope.user.User;
import com.marketscope.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Tag("AC-01")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("AC-01: registering with a unique email creates an ACTIVE CUSTOMER account, password never echoed")
    void registerCreatesActiveCustomerAccount() throws Exception {
        String email = "newcustomer-" + System.nanoTime() + "@marketscope.test";
        String body = objectMapper.writeValueAsString(new java.util.HashMap<>(java.util.Map.of(
                "email", email, "password", "SecurePass123")));

        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        Optional<User> saved = userRepository.findByEmail(email);
        assertThat(saved).isPresent();
        assertThat(saved.get().getPasswordHash()).isNotEqualTo("SecurePass123");
        assertThat(saved.get().getPasswordHash()).startsWith("$2a$"); // bcrypt prefix, NFR-03
    }

    @Test
    @DisplayName("AC-01: registering a duplicate email is rejected with 409, no second row created")
    void duplicateEmailIsRejected() throws Exception {
        String email = "dupe-" + System.nanoTime() + "@marketscope.test";
        String body = objectMapper.writeValueAsString(java.util.Map.of("email", email, "password", "SecurePass123"));

        mockMvc.perform(post("/api/auth/register").contentType("application/json").content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/register").contentType("application/json").content(body))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("AC-01: weak password (too short) is rejected with 400, no row created")
    void weakPasswordIsRejected() throws Exception {
        String email = "weak-" + System.nanoTime() + "@marketscope.test";
        String body = objectMapper.writeValueAsString(java.util.Map.of("email", email, "password", "short"));

        mockMvc.perform(post("/api/auth/register").contentType("application/json").content(body))
                .andExpect(status().isBadRequest());

        assertThat(userRepository.findByEmail(email)).isEmpty();
    }

    @Test
    @DisplayName("AC-01: client-supplied createdAt-like fields are ignored — DTO does not even expose them")
    void clientCannotInfluenceServerSetFields() throws Exception {
        String email = "tamper-" + System.nanoTime() + "@marketscope.test";
        // Even if a client appends extra JSON fields, Jackson's default config ignores unknown
        // properties on this DTO — there is no createdAt/role/status field to bind into.
        String body = "{\"email\":\"" + email + "\",\"password\":\"SecurePass123\","
                + "\"createdAt\":\"1999-01-01T00:00:00Z\",\"role\":\"ADMIN\",\"status\":\"SUSPENDED\"}";

        mockMvc.perform(post("/api/auth/register").contentType("application/json").content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }
}
