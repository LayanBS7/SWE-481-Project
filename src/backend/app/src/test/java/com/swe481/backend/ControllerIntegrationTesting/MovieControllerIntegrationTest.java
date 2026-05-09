package com.swe481.backend.ControllerIntegrationTesting;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

/**
 * Integration test for MovieController
 * Tests /api/movies endpoints.
 */
@SpringBootTest
@AutoConfigureMockMvc
public class MovieControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final String endPoint = "/api/movies";
    private MockHttpSession session;
    
    @BeforeEach
    void setUp() throws Exception {
        // Create fresh session for each test
        session = new MockHttpSession();
        session.setAttribute("customerId", 135002);}


    @Test
    void searchMovies_shouldReturnMoviesPageState_withDefaultPagination() throws Exception {

        mockMvc.perform(
                get(endPoint + "/search")
                        .param("title", "inception")
                        .session(session))

                // 1. CONNECTION
                .andExpect(status().isOk())

                // 2. CONTENT TYPE
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))

                // 3. RESPONSE KEYS EXIST
                .andExpect(jsonPath("$.page").exists())
                .andExpect(jsonPath("$.pageSize").exists())
                .andExpect(jsonPath("$.totalResults").exists())
                .andExpect(jsonPath("$.totalPages").exists())
                .andExpect(jsonPath("$.hasPrev").exists())
                .andExpect(jsonPath("$.hasNext").exists())
                .andExpect(jsonPath("$.movies").exists())

                // 4.TYPES
                .andExpect(jsonPath("$.page").isNumber())
                .andExpect(jsonPath("$.pageSize").isNumber())
                .andExpect(jsonPath("$.totalResults").isNumber())
                .andExpect(jsonPath("$.totalPages").isNumber())
                .andExpect(jsonPath("$.hasPrev").isBoolean())
                .andExpect(jsonPath("$.hasNext").isBoolean())
                .andExpect(jsonPath("$.movies").isArray());
    }

    @Test
    void browseMoviesByFirstLetter_shouldReturnPagedMovies() throws Exception {

        mockMvc.perform(
                get(endPoint + "/browseByFirstLetter")
                        .param("startsWith", "r")
                        .param("page", "1")
                        .param("pageSize", "20")
                        .session(session))

                // 1. CONNECTION
                .andExpect(status().isOk())

                // 2. CONTENT TYPE
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))

                // 3. RESPONSE KEYS EXIST
                .andExpect(jsonPath("$.page").exists())
                .andExpect(jsonPath("$.movies").exists())
                .andExpect(jsonPath("$.totalResults").exists())
                .andExpect(jsonPath("$.hasPrev").exists())
                .andExpect(jsonPath("$.hasNext").exists())

                // 4. TYPES
                .andExpect(jsonPath("$.page").isNumber())
                .andExpect(jsonPath("$.movies").isArray())
                .andExpect(jsonPath("$.totalResults").isNumber())
                .andExpect(jsonPath("$.hasPrev").isBoolean())
                .andExpect(jsonPath("$.hasNext").isBoolean());
    }

    @Test
    void browseMoviesByGenre_shouldReturnMoviesPageState() throws Exception {

        mockMvc.perform(
                get(endPoint + "/browseByGenre")
                        .param("genreId", "28")
                        .param("page", "1")
                        .param("pageSize", "20")
                        .session(session))

                // 1. CONNECTION
                .andExpect(status().isOk())

                // 2. CONTENT TYPE
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))

                // 3. RESPONSE KEYS EXIST
                .andExpect(jsonPath("$.page").exists())
                .andExpect(jsonPath("$.movies").exists())
                .andExpect(jsonPath("$.totalResults").exists())
                .andExpect(jsonPath("$.hasPrev").exists())
                .andExpect(jsonPath("$.hasNext").exists())

                // 4. TYPES
                .andExpect(jsonPath("$.page").isNumber())
                .andExpect(jsonPath("$.movies").isArray())
                .andExpect(jsonPath("$.totalResults").isNumber())
                .andExpect(jsonPath("$.hasPrev").isBoolean())
                .andExpect(jsonPath("$.hasNext").isBoolean());
    }

    @Test
    void getMovieById_shouldReturnMovie_whenIdExists() throws Exception {

        mockMvc.perform(
                get(endPoint + "/{id}", "tt0278823")
                        .session(session))

                // 1. CONNECTION
                .andExpect(status().isOk())

                // 2. CONTENT TYPE
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))

                // 3. RESPONSE KEYS EXIST
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").exists())
                .andExpect(jsonPath("$.year").exists())
                .andExpect(jsonPath("$.director").exists())
                .andExpect(jsonPath("$.rating").exists())
                .andExpect(jsonPath("$.genres").exists())
                .andExpect(jsonPath("$.stars").exists())

                // 4. TYPES
                .andExpect(jsonPath("$.id").isString())
                .andExpect(jsonPath("$.title").isString())
                .andExpect(jsonPath("$.year").isNumber())
                .andExpect(jsonPath("$.director").isString())
                .andExpect(jsonPath("$.rating").isNumber())
                .andExpect(jsonPath("$.genres").isArray())
                .andExpect(jsonPath("$.stars").isArray());
    }

    @Test
    void autocompleteTitles_shouldReturnObjectsWithIdAndTitle() throws Exception {

        mockMvc.perform(
                get(endPoint + "/autocomplete")
                        .param("query", "mel")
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
     * Movie endpoint should reject unauthorized requests
     */
    @Test
    void getMovieById_shouldReturn401_whenUnauthorized()
            throws Exception {

        mockMvc.perform(
                get(endPoint + "/{id}", "tt0278823"))

                .andExpect(status().isUnauthorized());
    }
}