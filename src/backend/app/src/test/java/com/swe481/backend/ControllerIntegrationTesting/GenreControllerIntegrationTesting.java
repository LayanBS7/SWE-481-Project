package com.swe481.backend.ControllerIntegrationTesting;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

/**
 * Integration test for GenreController
 * Tests the /api/genres endpoint.
 */
@SpringBootTest
@AutoConfigureMockMvc
public class GenreControllerIntegrationTesting {

    @Autowired
    private MockMvc mockMvc;

    private MockHttpSession session;

    @BeforeEach
    void setUp() throws Exception {
        // Create fresh session for each test
        session = new MockHttpSession();
        session.setAttribute("customerId", 135002);
    }

    @Test
    void getAllGenres() throws Exception {

        mockMvc.perform(
                get("/api/genres")
                        .session(session))

                // 1. CONNECTION
                .andExpect(status().isOk())

                // 2. CONTENT TYPE
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))

                // 3. RESPONSE IS ARRAY
                .andExpect(jsonPath("$").isArray())

                // 4. FIRST ELEMENT KEYS EXIST
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].name").exists())

                // 5. TYPES
                .andExpect(jsonPath("$[0].id").isNumber())
                .andExpect(jsonPath("$[0].name").isString());
    }

    /*
     * Genres endpoint should reject unauthorized requests
     */
    @Test
    void getAllGenres_shouldReturn401WhenUnauthorized()
            throws Exception {

        mockMvc.perform(
                get("/api/genres"))

                .andExpect(status().isUnauthorized());
    }
}