package com.swe481.backend;

import com.swe481.backend.model.Cart;
import com.swe481.backend.model.Cart.CartItem;
import com.swe481.backend.service.serviceImp.CartServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)

public class CartServiceImplUnitTest {

    CartServiceImpl cartService;

    @BeforeEach
    public void setup() {
        cartService = new CartServiceImpl();
    }

    // ─── getCart ───────────────────────────────────────────────

    @Test
    public void testGetCart_returnsCart() {
        Cart cart = cartService.getCart();
        assertNotNull(cart);
    }

    @Test
    public void testGetCart_initiallyEmpty() {
        Cart cart = cartService.getCart();
        assertNotNull(cart.getItems());
        assertEquals(0, cart.getTotalQuantity());
    }

    // ─── addItem ───────────────────────────────────────────────

    @Test
    public void testAddItem_returnsCart() {
        CartItem item = new CartItem("tt123", "Inception", 1);
        Cart cart = cartService.addItem(item);
        assertNotNull(cart);
    }

    @Test
    public void testAddItem_withValidItem_doesNotReturnNull() {
        CartItem item = new CartItem("tt456", "Interstellar", 2);
        Cart result = cartService.addItem(item);
        assertNotNull(result);
    }

    // ─── updateItem ────────────────────────────────────────────

    @Test
    public void testUpdateItem_returnsCart() {
        Cart result = cartService.updateItem("tt123", 3);
        assertNotNull(result);
    }

    @Test
    public void testUpdateItem_withZeroQuantity_returnsCart() {
        Cart result = cartService.updateItem("tt123", 0);
        assertNotNull(result);
    }

}
