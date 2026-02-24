package com.swe481.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@SpringBootTest // loads the full application
@AutoConfigureMockMvc // adds MockMvc on top

public class CartControllerTest {

    @Autowired
    private MockMvc mockMvc; // just sends HTTP requests, real service runs behind it

    // ─── getCart ───────────────────────────────────────────────

    @Test
    public void testGetCart_shouldReturn200() throws Exception {
        MvcResult result = mockMvc.perform(
                get("/api/cart") // simulate GET /api/cart
        ).andReturn();

        assertEquals(200, result.getResponse().getStatus()); // expect HTTP 200
    }

    // ─── addItem ───────────────────────────────────────────────

    @Test
    public void testAddItem_shouldReturn200() throws Exception {
        String itemJson = """
                {
                    "movieId": "tt123",
                    "title": "Inception",
                    "quantity": 1
                }
                """; // JSON body to send

        MvcResult result = mockMvc.perform(
                post("/api/cart/addItem") // simulate POST /api/cart/addItem
                        .contentType(MediaType.APPLICATION_JSON) // tell server we're sending JSON
                        .content(itemJson) // send the JSON body
        ).andReturn();

        assertEquals(200, result.getResponse().getStatus()); // expect HTTP 200
    }

    // ─── updateItem ────────────────────────────────────────────

    @Test
    public void testUpdateItem_shouldReturn200() throws Exception {
        String updateJson = """
                {
                    "movieId": "tt123",
                    "title": "Inception",
                    "quantity": 3
                }
                """; // new quantity is 3

        MvcResult result = mockMvc.perform(
                patch("/api/cart/updateItem/tt123") // simulate PATCH /api/cart/updateItem/tt123
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andReturn();

        assertEquals(200, result.getResponse().getStatus()); // expect HTTP 200
    }

    @Test
    public void testUpdateItem_withZeroQuantity_shouldReturn200() throws Exception {
        String updateJson = """
                {
                    "movieId": "tt123",
                    "title": "Inception",
                    "quantity": 0
                }
                """; // quantity 0 means remove later

        MvcResult result = mockMvc.perform(
                patch("/api/cart/updateItem/tt123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andReturn();

        assertEquals(200, result.getResponse().getStatus()); // expect HTTP 200
    }
}
