package com.swe481.backend.ControllerIntegrationTesting;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

/**
 * Integration tests for AuthController endpoints.
 * Uses SpringBootTest + MockMvc
 */
@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        session = new MockHttpSession();
        session.setAttribute("customerId", 150001);
    }

    @Test
    void login_returns200() throws Exception {
        mockMvc.perform(
                post("/api/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                    {
                                      "email": "Parker234@aol.com",
                                      "password": "test"
                                    }
                                """))

                // 1. CONNECTION
                .andExpect(status().isOk())

                // 2. CONTENT TYPE
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_JSON))

                // 3. RESPONSE KEYS EXIST
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.success").exists())
                .andExpect(jsonPath("$.customerId").exists())

                // 4. TYPES
                .andExpect(jsonPath("$.message").isString())
                .andExpect(jsonPath("$.success").isBoolean())
                .andExpect(jsonPath("$.customerId").isNumber());

    }

    @Test
    void login_withWrongPassword_shouldReturn401() throws Exception {
        mockMvc.perform(
                post("/api/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                "email": "Parker234@aol.com",
                                "password": "wrongpassword"
                                }
                                """))

                // 1. CONNECTION
                .andExpect(status().isUnauthorized())

                // 2. CONTENT TYPE
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_JSON))

                // 3. RESPONSE KEYS EXIST
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.success").exists())

                // 4. TYPES
                .andExpect(jsonPath("$.message").isString())
                .andExpect(jsonPath("$.success").isBoolean())

                // 5. customerId should be null on failure
                .andExpect(jsonPath("$.customerId").doesNotExist());
    }

    @Test
    void logout_withActiveSession_shouldReturn200() throws Exception {
        mockMvc.perform(post("/api/auth/logout")
                // Simulate an active session
                .session(session))

                // 1. CONNECTION
                .andExpect(status().isOk())

                // 2. CONTENT TYPE
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_JSON))

                // 3. RESPONSE KEYS EXIST
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.success").exists())

                // 4. TYPES
                .andExpect(jsonPath("$.message").isString())
                .andExpect(jsonPath("$.success").isBoolean());
    }

    @Test
    void logout_withoutActiveSession_shouldReturn401() throws Exception {
        mockMvc.perform(
                post("/api/auth/logout"))
                // No session set

                // 1. CONNECTION
                .andExpect(status().isUnauthorized())

                // 2. CONTENT TYPE
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_JSON))

                // 3. RESPONSE KEYS EXIST
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.success").exists())

                // 4. TYPES
                .andExpect(jsonPath("$.message").isString())
                .andExpect(jsonPath("$.success").isBoolean());
    }

    @Test
    void session_withActiveSession_shouldReturn200() throws Exception {

        mockMvc.perform(get("/api/auth/session")
                // Simulate an active session by setting a session attribute
                .session(session))

                // 1. CONNECTION — session exists → 200
                .andExpect(status().isOk());
    }

    @Test
    void session_withoutActiveSession_shouldReturn401() throws Exception {
        mockMvc.perform(
                get("/api/auth/session"))
                // No session attribute set

                // 1. CONNECTION — no session → 401
                .andExpect(status().isUnauthorized());
    }

    @Test
    void register_returns200() throws Exception {
        // Generate unique email and card number to avoid conflicts on repeated runs
        long timestamp = System.currentTimeMillis();
        String uniqueEmail = "test_" + timestamp + "@email.com";
        // Card number must be numeric — use timestamp padded to 16 digits
        String uniqueCard = String.format("%016d", timestamp % 10000000000000000L);

        mockMvc.perform(
                post("/api/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Hailah",
                                  "lastName": "Saad",
                                  "email": "%s",
                                  "password": "1234",
                                  "address": "Riyadh",
                                  "ccNumber": "%s",
                                  "ccExpiration": "2027-01-01",
                                  "ccFirstName": "Hailah",
                                  "ccLastName": "Saad"
                                }
                                """.formatted(uniqueEmail, uniqueCard)))

                // 1. CONNECTION — controller always returns 200
                .andExpect(status().isOk())

                // 2. CONTENT TYPE
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_JSON))

                // 3. RESPONSE KEYS EXIST
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.success").exists())
                .andExpect(jsonPath("$.customerId").exists())

                // 4. TYPES
                .andExpect(jsonPath("$.message").isString())
                .andExpect(jsonPath("$.success").isBoolean())
                .andExpect(jsonPath("$.customerId").isNumber());

    }

}