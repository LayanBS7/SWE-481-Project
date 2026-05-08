package com.swe481.backend.ControllerIntegrationTesting;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@SpringBootTest
@AutoConfigureMockMvc
class CartControllerIntegrationTesting {

    @Autowired
    private MockMvc mockMvc;
    private MockHttpSession session;

        @BeforeEach
        public void setup() throws Exception {
        // Create a fresh session for each test — ensures isolation
        session = new MockHttpSession();
        session.setAttribute("customerId", 135002);

        String addJson = """
                {
                        "movieId": "tt0438097",
                        "title": "Ice Age",
                        "quantity": 1
                }
                """;

        mockMvc.perform(post("/api/cart/addItem")
                .contentType(MediaType.APPLICATION_JSON)
                .content(addJson)
                .session(session))
                .andExpect(status().isOk());
        }

        //Helper
        private RequestPostProcessor withSession() {
        return request -> {
                request.setSession(session);
                return request;
        };
        }

    // ─── getCart ───────────────────────────────────────────────
    @Test
    public void testGetCart_shouldReturn200() throws Exception {
        mockMvc.perform(
                get("/api/cart")
                .with(withSession())) 

                // 1. CONNECTION
                .andExpect(status().isOk())

                // 2. CONTENT TYPE
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))

                // 3. RESPONSE KEYS
                .andExpect(jsonPath("$.items").exists())
                .andExpect(jsonPath("$.totalQuantity").exists())

                // 4. TYPES
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.totalQuantity").isNumber());    }

    // ─── addItem ───────────────────────────────────────────────

    @Test
    public void testAddItem_shouldReturn200() throws Exception {
        String itemJson = """
                {
                    "movieId": "tt0413172", 
                    "title": "Puritan",
                    "quantity": 1
                }
                """; 

        mockMvc.perform(
                post("/api/cart/addItem")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(itemJson)
                        .with(withSession()))
                // 1. CONNECTION
                .andExpect(status().isOk())

                // 2. CONTENT TYPE
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))

                // 3. ROOT KEYS
                .andExpect(jsonPath("$.items").exists())
                .andExpect(jsonPath("$.totalQuantity").exists())

                // 4. TYPES
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.totalQuantity").isNumber())

                // 5. CART ITEM KEYS EXIST
                // items[0] was added in @BeforeEach, items[1] was just added
                .andExpect(jsonPath("$.items[1].movieId").exists())
                .andExpect(jsonPath("$.items[1].title").exists())
                .andExpect(jsonPath("$.items[1].quantity").exists())

                // 6. CART ITEM TYPES
                .andExpect(jsonPath("$.items[1].movieId").isString())
                .andExpect(jsonPath("$.items[1].title").isString())
                .andExpect(jsonPath("$.items[1].quantity").isNumber());
        }

    // ─── updateItem ────────────────────────────────────────────
    @Test
    public void testUpdateItem_shouldReturn200() throws Exception {
        String updateJson = """
                {
                    "movieId": "tt0332260",
                    "title": "Camel(s)",
                    "quantity": 3
                }
                """;

        mockMvc.perform(
                patch("/api/cart/updateItem/tt123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson)
                        .with(withSession()))

                // 1. CONNECTION
                .andExpect(status().isOk())

                // 2. CONTENT TYPE
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))

                // 3. ROOT KEYS
                .andExpect(jsonPath("$.items").exists())
                .andExpect(jsonPath("$.totalQuantity").exists())

                // 4. TYPES
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.totalQuantity").isNumber())

                // 5. CART ITEM KEYS EXIST
                .andExpect(jsonPath("$.items[0].movieId").exists())
                .andExpect(jsonPath("$.items[0].title").exists())
                .andExpect(jsonPath("$.items[0].quantity").exists())

                // 6. CART ITEM TYPES
                .andExpect(jsonPath("$.items[0].movieId").isString())
                .andExpect(jsonPath("$.items[0].title").isString())
                .andExpect(jsonPath("$.items[0].quantity").isNumber());
        
        }


    // ─── deleteItem ────────────────────────────────────────────
    @Test
    void deleteItem() throws Exception {
        mockMvc.perform(
                delete("/api/cart/deleteItem/tt0438097")
                        .with(withSession()))
                // 1. CONNECTION
                .andExpect(status().isOk())

                // 2. CONTENT TYPE
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))

                // 3. ROOT KEYS
                .andExpect(jsonPath("$.items").exists())
                .andExpect(jsonPath("$.totalQuantity").exists())

                // 4. TYPES
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.totalQuantity").isNumber());    
        
        }

        @Test
        void checkoutShouldReturn401WhenUnauthorized() throws Exception {
                String requestJson = """
        {
          "firstName": "Janet",
          "lastName": "Trink",
          "cardNumber": "1354895485215896548",
          "expiration": "2004-03-25"
        }
    """;
    mockMvc.perform(
            post("/api/checkout")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestJson))

            .andExpect(status().isUnauthorized());
}

}