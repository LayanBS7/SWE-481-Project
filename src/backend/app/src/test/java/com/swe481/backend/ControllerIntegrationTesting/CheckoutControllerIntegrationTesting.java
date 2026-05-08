package com.swe481.backend.ControllerIntegrationTesting;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest

@AutoConfigureMockMvc

public class CheckoutControllerIntegrationTesting {
    @Autowired
    private MockMvc mockMvc;
    private MockHttpSession session;
    
    @BeforeEach
    public void setup() throws Exception {
        // Create a fresh session for each test — ensures isolation
        session = new MockHttpSession();
        session.setAttribute("customerId", 135002);
}


    @Test
    void checkoutWhenMissingFieldsShouldReturn400() throws Exception {
        String requestJson = """
            { "firstName": "Janet" }
        """;

        mockMvc.perform(
                post("/api/checkout")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
        )
                // 1. CONNECTION — missing fields → 400
                .andExpect(status().isBadRequest())

                // 2. CONTENT TYPE
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))

                // 3. RESPONSE KEYS EXIST
                .andExpect(jsonPath("$.success").exists())
                .andExpect(jsonPath("$.message").exists())

                // 4. TYPES
                .andExpect(jsonPath("$.success").isBoolean())
                .andExpect(jsonPath("$.message").isString());
    }

    
    @Test
    void checkoutWhenValidDataAndCartExistsShouldReturn200() throws Exception {
        // Step 1 — add movie to cart
        String addToCartJson = """
            {
              "movieId": "tt0461892",
              "title": "15",
              "quantity": 1
            }
        """;

        mockMvc.perform(
                post("/api/cart/addItem")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addToCartJson))
                
                // 1. CONNECTION — cart add should succeed
                .andExpect(status().isOk())

                // 2. CONTENT TYPE
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))

                // 3. VERIFY CART HAS ITEM BEFORE CHECKOUT
                .andExpect(jsonPath("$.items").isNotEmpty())
                .andExpect(jsonPath("$.totalQuantity").isNumber());

        // Step 2 — submit checkout with valid card
        String checkoutJson = """
            {
              "firstName": "Janet",
              "lastName": "Trink",
              "cardNumber": "1354895485215896548",
              "expiration": "2004-03-25"
            }
        """;

        mockMvc.perform(
                post("/api/checkout")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(checkoutJson))
                
                // 1. CONNECTION — valid data → 200
                .andExpect(status().isOk())

                // 2. CONTENT TYPE
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))

                // 3. RESPONSE KEYS EXIST
                .andExpect(jsonPath("$.success").exists())
                .andExpect(jsonPath("$.message").exists())

                // 4. TYPES
                .andExpect(jsonPath("$.success").isBoolean())
                .andExpect(jsonPath("$.message").isString())
                .andDo(result -> System.out.println(
        result.getResponse().getContentAsString()
));;
    }  

    /*
 * Checkout endpoint should reject unauthorized requests
 */
@Test
void checkoutShouldReturn401WhenUnauthorized()
        throws Exception {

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
