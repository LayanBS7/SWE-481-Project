package com.swe481.backend.service.serviceImp;

import jakarta.servlet.http.HttpSession;
import com.swe481.backend.Dto.Cart;
import com.swe481.backend.Dto.Cart.CartItem;
import com.swe481.backend.service.serviceInterface.CartService;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CartServiceImpl implements CartService {
    
    private static final String CART_SESSION_KEY = "cart";

    private HttpSession httpSession;

    @Autowired
    public CartServiceImpl(HttpSession httpSession) {
        this.httpSession = httpSession;
    }

    private Cart getCartFromSession() {
        Cart cart = (Cart) httpSession.getAttribute(CART_SESSION_KEY);
        if (cart == null) {
            cart = new Cart(new ArrayList<>(), 0);
            httpSession.setAttribute(CART_SESSION_KEY, cart);
        }
        return cart;
    }

    private Cart saveCart(Cart cart) {
        int total = cart.getItems().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
        cart.setTotalQuantity(total);
        httpSession.setAttribute(CART_SESSION_KEY, cart);
        return cart;
    }

    /**
     * Get current cart
     *
     * Logic:
     * - Retrieves the cart from the session
     * - If no cart exists, creates and returns a new empty cart
     *
     * @return {
     *         "items": [],
     *         "totalQuantity": 0
     *         }
     */

    @Override
    public Cart getCart() {
        return getCartFromSession();
    }

    /**
     * Add item to cart
     *
     * Logic:
     * - Receives: CartItem (movieId, title, quantity)
     *
     * 1) Retrieve cart from session
     * 2) If item already exists in cart → increase its quantity
     * 3) If item does not exist → add it as a new item
     * 4) Recalculate total quantity and save cart to session
     * 5) Return updated cart
     *
     * @param request {
     *                "movieId": "tt0378947",
     *                "title": "Melinda and Melinda",
     *                "quantity": 1
     *                }
     *
     * @return {
     *         "items": [
     *           { "movieId": "tt0378947", "title": "Melinda and Melinda", "quantity": 1 }
     *         ],
     *         "totalQuantity": 1
     *         }
     */
    @Override
    public Cart addItem(CartItem request) {
        Cart cart = getCartFromSession();
        List<CartItem> items = cart.getItems();

        for (CartItem item : items) {
            if (item.getMovieId().equals(request.getMovieId())) {
                item.setQuantity(item.getQuantity() + request.getQuantity());
                return saveCart(cart);
            }
        }

        items.add(new CartItem(request.getMovieId(), request.getTitle(), request.getQuantity()));
        return saveCart(cart);
    }

    /**
     * Update item quantity in cart
     *
     * Logic:
     * - Receives: movieId (String), quantity (int)
     *
     * 1) Retrieve cart from session
     * 2) If quantity is 0 → delegate to deleteItem to remove the item
     * 3) If quantity > 0 → find item by movieId and update its quantity
     * 4) Recalculate total quantity and save cart to session
     * 5) Return updated cart
     *
     * @param movieId  "tt0378947"
     * @param quantity 3
     *
     * @return {
     *         "items": [
     *           { "movieId": "tt0378947", "title": "Melinda and Melinda", "quantity": 3 }
     *         ],
     *         "totalQuantity": 3
     *         }
     */

    @Override
    public Cart updateItem(String movieId, int quantity) {
        Cart cart = getCartFromSession();
        List<CartItem> items = cart.getItems();

        if (quantity == 0) {
            return deleteItem(movieId);
        } else {
            for (CartItem item : items) {
                if (item.getMovieId().equals(movieId)) {
                    item.setQuantity(quantity);
                    break;
                }
            }
        }

        return saveCart(cart);
    }

    /**
     * Delete item from cart
     *
     * Logic:
     * - Receives: movieId (String)
     *
     * 1) Retrieve cart from session
     * 2) Remove item matching movieId from items list
     * 3) Recalculate total quantity and save cart to session
     * 4) Return updated cart
     * 5) If movieId does not exist → cart remains unchanged
     *
     * @param movieId "tt0378947"
     *
     * @return {
     *         "items": [],
     *         "totalQuantity": 0
     *         }
     */
    @Override
    public Cart deleteItem(String movieId) {
        Cart cart = getCartFromSession();
        List<CartItem> items = cart.getItems();

        items.removeIf(item -> item.getMovieId().equals(movieId));

        return saveCart(cart);
    }
}