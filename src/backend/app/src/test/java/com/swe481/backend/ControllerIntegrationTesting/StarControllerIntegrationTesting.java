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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration test for StarController
 */
@SpringBootTest
@AutoConfigureMockMvc
class StarControllerIntegrationTesting {

    @Autowired
    private MockMvc mockMvc;

    private MockHttpSession session;

    @BeforeEach
    void setUp() throws Exception {
        // Create fresh session for each test
        session = new MockHttpSession();
        session.setAttribute("customerId", 135002);}

    @Test
    void getStar_shouldReturn200WithStarData_whenIdExists()
            throws Exception {

        String starId = "nm1651765";

        mockMvc.perform(
                get("/api/stars/{starId}", starId)
                        .session(session))

                // 1. CONNECTION
                .andExpect(status().isOk())

                // 2. CONTENT TYPE
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))

                // 3. RESPONSE KEYS EXIST
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").exists())

                // 4. TYPES
                .andExpect(jsonPath("$.id").isString())
                .andExpect(jsonPath("$.name").isString());
    }

    @Test
    void getStarMovies_shouldReturn200WithMovieData_whenStarExists()
            throws Exception {

        String starId = "nm1651765";

        mockMvc.perform(
                get("/api/stars/{starId}/movies", starId)
                        .session(session))

                // 1. CONNECTION
                .andExpect(status().isOk())

                // 2. CONTENT TYPE
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))

                // 3. RESPONSE IS ARRAY
                .andExpect(jsonPath("$").isArray())

                // 4. FIRST ELEMENT KEYS EXIST
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].title").exists())

                // 5. TYPES
                .andExpect(jsonPath("$[0].id").isString())
                .andExpect(jsonPath("$[0].title").isString());
    }

    /*
     * Star endpoints should reject unauthorized requests
     */
    @Test
    void getStar_shouldReturn401WhenUnauthorized()
            throws Exception {

        mockMvc.perform(
                get("/api/stars/{starId}", "nm1651765"))

                .andExpect(status().isUnauthorized());
    }
}