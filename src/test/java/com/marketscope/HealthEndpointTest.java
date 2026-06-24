package com.marketscope;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * NFR-07: health endpoint returns 200 within 1 second of a successful startup. By the time this
 * test class runs, the Spring context (including Flyway migrations) has already started
 * successfully, so this test focuses on confirming the endpoint is reachable and reports UP.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class HealthEndpointTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("NFR-07: /actuator/health returns 200 and status UP")
    void healthEndpointReturnsUp() throws Exception {
        long start = System.currentTimeMillis();

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        long elapsedMs = System.currentTimeMillis() - start;
        org.junit.jupiter.api.Assertions.assertTrue(elapsedMs < 1000,
                "Health endpoint took " + elapsedMs + "ms, expected under 1000ms (NFR-07)");
    }
}
