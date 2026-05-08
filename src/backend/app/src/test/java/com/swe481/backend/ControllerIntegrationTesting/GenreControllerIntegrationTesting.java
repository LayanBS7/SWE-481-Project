package com.swe481.backend.ControllerIntegrationTesting;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;


import org.springframework.http.MediaType;


/**
 * Integration test for GenreController
 * Tests the /api/genres endpoint.
 */
@SpringBootTest            
@AutoConfigureMockMvc 
public class GenreControllerIntegrationTesting {
    @Autowired
    private MockMvc mockMvc;  // Tool to perform fake HTTP requests against our controllers

    @Test
    void getAllGenres() throws Exception {
        mockMvc.perform(
                get("/api/genres"))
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
}
