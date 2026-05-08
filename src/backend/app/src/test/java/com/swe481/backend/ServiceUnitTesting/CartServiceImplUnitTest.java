package com.swe481.backend.ServiceUnitTesting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.swe481.backend.Dto.Cart;
import com.swe481.backend.Dto.Cart.CartItem;
import com.swe481.backend.service.serviceImp.CartServiceImpl;

import jakarta.servlet.http.HttpSession;

public class CartServiceImplUnitTest {

    private CartServiceImpl cartService;
    private HttpSession mockSession;
    private Map<String, Object> sessionStore;

    @BeforeEach
    public void setup() {
        sessionStore = new HashMap<>();
        mockSession = Mockito.mock(HttpSession.class);

        Mockito.when(mockSession.getAttribute(Mockito.anyString()))
            .thenAnswer(i -> sessionStore.get(i.getArgument(0)));

        Mockito.doAnswer(i -> {
            sessionStore.put(i.getArgument(0), i.getArgument(1));
            return null;
        }).when(mockSession).setAttribute(Mockito.anyString(), Mockito.any());

        cartService = new CartServiceImpl(mockSession);

         // Pre-add one item so tests have real data to work with
        cartService.addItem(new CartItem("tt0332260", "Camel(s)", 2));
    }
     

    // ─── getCart ───────────────────────────────────────────────
    @Test
    public void testGetCart_returnsCart() {
        // Act
        Cart cart = cartService.getCart();

        // Assert — cart exists and contains the item added in setup
        assertNotNull(cart);
        assertEquals(1, cart.getItems().size());
        assertEquals(2, cart.getTotalQuantity());
        assertEquals("tt0332260", cart.getItems().get(0).getMovieId());
        assertEquals("Camel(s)", cart.getItems().get(0).getTitle());
        assertEquals(2, cart.getItems().get(0).getQuantity());
    }

    @Test
    public void getCart_emptyCart_returnsEmptyCart() {
        // Create a fresh service with no items — not using setup
        CartServiceImpl freshService = new CartServiceImpl(mockSession);

        // Clear the session store to simulate empty cart
        sessionStore.clear();

        // Act
        Cart cart = freshService.getCart();

        // Assert — empty cart
        assertNotNull(cart);
        assertEquals(0, cart.getTotalQuantity());
        assertEquals(0, cart.getItems().size());
    }

    // ─── addItem ───────────────────────────────────────────────
    @Test
    public void testAddItem_newItem_appearsInCart() {
        // Act — add a new item
        CartItem item = new CartItem("tt0421974", "Sky Fighters", 1);
        Cart cart = cartService.addItem(item);

        // Assert — cart is not null 
        assertNotNull(cart);
        
        // Assert sizes — setup has Camel(s) x2, now adding Fighters x1
        assertEquals(2, cart.getItems().size()); // Camel(s) + Fighters
        assertEquals(3, cart.getTotalQuantity()); // 2 + 1

        // Verify Fighters values are correct
        CartItem addedItem = cart.getItems().stream()
                .filter(i -> i.getMovieId().equals("tt0421974"))
                .findFirst()
                .orElse(null);
        assertNotNull(addedItem);
        assertEquals("tt0421974", addedItem.getMovieId());
        assertEquals("Sky Fighters", addedItem.getTitle());
        assertEquals(1, addedItem.getQuantity());
    }

    @Test
    public void testAddItem_existingItem_increasesQuantity() {
        // Act — add the same item in setup again
        cartService.addItem(new CartItem("tt0332260", "Camel(s)", 1));


        Cart result = cartService.getCart();

        // Assert sizes
        assertEquals(1, result.getItems().size());
        assertEquals(3, result.getTotalQuantity());

        // Verify Camel(s) quantity is 3 (added twice)
        CartItem camel = result.getItems().stream()
                .filter(i -> i.getMovieId().equals("tt0332260"))
                .findFirst()
                .orElse(null);
        assertNotNull(camel);
        assertEquals("tt0332260", camel.getMovieId());
        assertEquals("Camel(s)", camel.getTitle());
        assertEquals(3, camel.getQuantity());
    }

    @Test
    public void testAddItem_multipleItems_totalQuantityCorrect() {
        // Act — add two more items
        cartService.addItem(new CartItem("tt0421974", "Sky Fighters", 1));
        cartService.addItem(new CartItem("tt0278823", "Hollywood Ending", 2));

        Cart result = cartService.getCart();

        // Assert sizes
        assertEquals(3, result.getItems().size());
        assertEquals(5, result.getTotalQuantity());

        // Verify Sky Fighters values
        CartItem skyFighters = result.getItems().stream()
                .filter(i -> i.getMovieId().equals("tt0421974"))
                .findFirst()
                .orElse(null);
        assertNotNull(skyFighters);
        assertEquals("tt0421974", skyFighters.getMovieId());
        assertEquals("Sky Fighters", skyFighters.getTitle());
        assertEquals(1, skyFighters.getQuantity());

        // Verify Hollywood Ending values
        CartItem hollywoodEnding = result.getItems().stream()
                .filter(i -> i.getMovieId().equals("tt0278823"))
                .findFirst()
                .orElse(null);
        assertNotNull(hollywoodEnding);
        assertEquals("tt0278823", hollywoodEnding.getMovieId());
        assertEquals("Hollywood Ending", hollywoodEnding.getTitle());
        assertEquals(2, hollywoodEnding.getQuantity());
    }

    // ─── updateItem ────────────────────────────────────────────
    @Test
    public void testUpdateItem_withZeroQuantity_returnsCart_and_removesItem() {
        // Act — update item with 0 
        Cart result = cartService.updateItem("tt0332260", 0);

        // Assert 
        assertNotNull(result);
        assertEquals(0, result.getItems().size());
        assertEquals(0, result.getTotalQuantity());

        // Verify Camel(s) is gone
        assertFalse(result.getItems().stream()
                .anyMatch(i -> i.getMovieId().equals("tt0332260")));
    }

    @Test
    public void testUpdateItem_changesQuantity() {
        //Act
        Cart result = cartService.updateItem("tt0332260", 5);

        // Assert sizes
        assertEquals(1, result.getItems().size());
        assertEquals(5, result.getTotalQuantity());

        // Verify A Very Long Engagement quantity was updated to 5
        CartItem updated = result.getItems().stream()
                .filter(i -> i.getMovieId().equals("tt0332260"))
                .findFirst()
                .orElse(null);
        assertNotNull(updated);
        assertEquals("tt0332260", updated.getMovieId());
        assertEquals("Camel(s)", updated.getTitle());
        assertEquals(5, updated.getQuantity());
    }

    // ─── deleteItem ────────────────────────────────────────────

    @Test
    void deleteItemWhenQuantityIsOne_removesItemCompletely() {
        // Arrange — add a second item alongside setup Camel(s) (because camel(s) is quantity 2)
        cartService.addItem(new CartItem("tt0378947", "Melinda and Melinda", 1));
        
        // Act — delete Melinda
        Cart updated = cartService.deleteItem("tt0378947");

        // Assert — Melinda removed, Camel(s) still there
        assertEquals(1, updated.getItems().size());
        assertEquals(2, updated.getTotalQuantity());

        // Verify Melinda is gone
        assertFalse(updated.getItems().stream()
                .anyMatch(i -> i.getMovieId().equals("tt0378947")));

        // Verify Camel(s) still there with correct values
        CartItem camel = updated.getItems().get(0);
        assertEquals("tt0332260", camel.getMovieId());
        assertEquals("Camel(s)", camel.getTitle());
        assertEquals(2, camel.getQuantity());
    }

    @Test
    void deleteItemWhenQuantityGreaterThanOne_whenNotOnlyItem_removesItemCompletely_and_UpdatesTotalQuantity() {
        // Arrange — add a second item with quantity > 1 alongside setup Camel(s)
        cartService.addItem(new CartItem("tt0278823", "Hollywood Ending", 3));

        // Act — delete Hollywood Ending (quantity 3)
        Cart updated = cartService.deleteItem("tt0278823");

        // Assert — Hollywood Ending removed, Camel(s) still there
        assertEquals(1, updated.getItems().size());
        assertEquals(2, updated.getTotalQuantity());

        // Verify Hollywood Ending is gone
        assertFalse(updated.getItems().stream()
                .anyMatch(i -> i.getMovieId().equals("tt0278823")));

        // Verify Camel(s) still there with correct values
        CartItem camel = updated.getItems().get(0);
        assertEquals("tt0332260", camel.getMovieId());
        assertEquals("Camel(s)", camel.getTitle());
        assertEquals(2, camel.getQuantity());
    }

    @Test
    void deleteItemWhenDeletingOnlyItem_resultsInEmptyCart() {
        // Arrange — delete the setup item (Camel(s) is the only item)
        // Act
        Cart updated = cartService.deleteItem("tt0332260");

        // Assert — cart is empty
        assertEquals(0, updated.getItems().size());
        assertEquals(0, updated.getTotalQuantity());

        // Verify Camel(s) is gone
        assertFalse(updated.getItems().stream()
                .anyMatch(i -> i.getMovieId().equals("tt0332260")));
    }

    @Test
    void deleteItemWhenMovieDoesNotExist_cartRemainsUnchanged() {
        // Arrange — only Camel(s) is in cart from setup
        int sizeBefore  = cartService.getCart().getItems().size();
        int totalBefore = cartService.getCart().getTotalQuantity();

        // Act — delete non-existent movieId
        Cart updated = cartService.deleteItem("tt0228333");

        // Assert — cart unchanged
        assertEquals(sizeBefore, updated.getItems().size());
        assertEquals(totalBefore, updated.getTotalQuantity());

        // Verify Camel(s) still there with correct values
        CartItem camel = updated.getItems().get(0);
        assertEquals("tt0332260", camel.getMovieId());
        assertEquals("Camel(s)", camel.getTitle());
        assertEquals(2, camel.getQuantity());
    }

    @Test
    void deleteItemWhenMovieIdIsNull_cartRemainsUnchanged() {
        // Arrange — only Camel(s) is in cart from setup
        int sizeBefore  = cartService.getCart().getItems().size();
        int totalBefore = cartService.getCart().getTotalQuantity();

        // Act — delete with null movieId
        Cart updated = cartService.deleteItem(null);

        // Assert — cart unchanged
        assertEquals(sizeBefore, updated.getItems().size());
        assertEquals(totalBefore, updated.getTotalQuantity());

        // Verify Camel(s) still there with correct values
        CartItem camel = updated.getItems().get(0);
        assertEquals("tt0332260", camel.getMovieId());
        assertEquals("Camel(s)", camel.getTitle());
        assertEquals(2, camel.getQuantity());
    }

    @Test
    void deleteItemWhenMovieIdIsBlank_cartRemainsUnchanged() {
        // Arrange — only Camel(s) is in cart from setup
        int sizeBefore  = cartService.getCart().getItems().size();
        int totalBefore = cartService.getCart().getTotalQuantity();

        // Act 
        Cart updated = cartService.deleteItem("   ");

        // Assert — cart unchanged
        assertEquals(sizeBefore, updated.getItems().size());
        assertEquals(totalBefore, updated.getTotalQuantity());

        // Verify Camel(s) still there with correct values
        CartItem camel = updated.getItems().get(0);
        assertEquals("tt0332260", camel.getMovieId());
        assertEquals("Camel(s)", camel.getTitle());
        assertEquals(2, camel.getQuantity());
    }


}
