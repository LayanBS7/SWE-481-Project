package com.swe481.backend.ServiceUnitTesting;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.swe481.backend.Dto.Cart;
import com.swe481.backend.Dto.CheckoutResult;
import com.swe481.backend.Dto.Repo.CheckoutRepository;
import com.swe481.backend.service.serviceImp.CheckoutServiceImpl;

import jakarta.servlet.http.HttpSession;

@ExtendWith(MockitoExtension.class)
public class CheckoutServiceImplUnitTest {

    @Mock
    private CheckoutRepository checkoutRepository;

    @Mock
    private HttpSession httpSession;

    private CheckoutServiceImpl checkoutService;

    @BeforeEach
    void setUp() {
        checkoutService = new CheckoutServiceImpl(checkoutRepository, httpSession);
    }


    @Test
    void processCheckout_blankFields_returnsMissingFields() {
        // Arrange — all fields blank
        // Act
        CheckoutResult result = checkoutService.processCheckout(
                "", "", "", "");

        // Assert
        assertFalse(result.isSuccess());
        assertEquals("MISSING_FIELDS", result.getCode());
        assertEquals("First name, last name, card number, and expiration are required.",
                result.getMessage());
    }

    @Test
    void processCheckout_nullFields_returnsMissingFields() {
        // Arrange — all fields null
        // Act
        CheckoutResult result = checkoutService.processCheckout(
                null, null, null, null);

        // Assert
        assertFalse(result.isSuccess());
        assertEquals("MISSING_FIELDS", result.getCode());
        assertEquals("First name, last name, card number, and expiration are required.",
                result.getMessage());
    }



    @Test
    void processCheckout_invalidCard_returnsInvalidCard() {
        // Arrange — card not found in database
        when(checkoutRepository.isValidCreditCard(
                eq("Janet"),
                eq("Trink"),
                eq("1354895485215896548"),
                eq(LocalDate.of(2004, 3, 25)))).thenReturn(false);

        // Act
        CheckoutResult result = checkoutService.processCheckout(
                "Janet",
                "Trink",
                "1354895485215896548",
                "2004-03-25");

        assertFalse(result.isSuccess());
        assertEquals("INVALID_CARD", result.getCode());
        assertEquals("The card information does not match our records.", result.getMessage());
    }

    @Test
    void processCheckout_customerNotFound_returnsCustomerNotFound() {
        // Arrange — card is valid but no customer linked to it
        when(checkoutRepository.isValidCreditCard(any(), any(), any(), any())).thenReturn(true);
        when(checkoutRepository.findCustomerId("Janet", "Trink", "1354895485215896548")).thenReturn(null);

        // Act
        CheckoutResult result = checkoutService.processCheckout(
                "Janet",
                "Trink",
                "1354895485215896548",
                "2004-03-25");

        // Assert
        assertFalse(result.isSuccess());
        assertEquals("CUSTOMER_NOT_FOUND", result.getCode());
        assertEquals("No customer account is linked to this card.", result.getMessage());
    }

    @Test
    void processCheckout_nullCart_returnsEmptyCart() {
        // Arrange — no cart in session at all
        when(checkoutRepository.isValidCreditCard(any(), any(), any(), any())).thenReturn(true);
        when(checkoutRepository.findCustomerId("Janet", "Trink", "1354895485215896548")).thenReturn(1);
      
        when(httpSession.getAttribute("cart")).thenReturn(null);
        when(httpSession.getAttribute("customerId")).thenReturn(1);

        // Act
        CheckoutResult result = checkoutService.processCheckout(
                "Janet",
                "Trink",
                "1354895485215896548",
                "2004-03-25");
        
        // Assert
        assertFalse(result.isSuccess());
        assertEquals("EMPTY_CART", result.getCode());
        assertEquals("Your cart is empty.", result.getMessage());
    }

    @Test
    void processCheckout_emptyItemsList_returnsEmptyCart() {
        // Arrange — cart exists but items list is empty
        Cart emptyCart = new Cart(new ArrayList<>(), 0);
        when(checkoutRepository.isValidCreditCard(any(), any(), any(), any()))
                .thenReturn(true);
        when(checkoutRepository.findCustomerId("Janet", "Trink", "1354895485215896548"))
                .thenReturn(1);
        when(httpSession.getAttribute("cart")).thenReturn(emptyCart);

        // Act
        CheckoutResult result = checkoutService.processCheckout(
                "Janet", "Trink",
                "1354895485215896548",
                "2004-03-25");

        // Assert
        assertFalse(result.isSuccess());
        assertEquals("EMPTY_CART", result.getCode());
        assertEquals("Your cart is empty.", result.getMessage());
    }

    @Test
    void processCheckout_validCardAndNonEmptyCart_returnsSuccess() {
        // Arrange — item with quantity 2 → insertSale called twice
        Cart.CartItem item = new Cart.CartItem("tt0461892", "15", 2);
        Cart cart = new Cart(new ArrayList<>(List.of(item)), 2);

        when(checkoutRepository.isValidCreditCard(any(), any(), any(), any())).thenReturn(true);
        when(checkoutRepository.findCustomerId("Janet", "Trink", "1354895485215896548")).thenReturn(1);
        when(httpSession.getAttribute("cart")).thenReturn(cart);
        
        // Act
        when(httpSession.getAttribute("customerId")).thenReturn(1);

        CheckoutResult result = checkoutService.processCheckout(
                "Janet",
                "Trink",
                "1354895485215896548",
                "2004-03-25");
        
        // Assert
        assertTrue(result.isSuccess());
        assertEquals("SUCCESS", result.getCode());
        assertEquals("Payment completed successfully.", result.getMessage());

        // Verify insertSale called twice (quantity = 2)
        verify(checkoutRepository, times(2))
                .insertSale(eq(1), eq("tt0461892"), any(LocalDate.class));
                
        // Verify cart is cleared from session after successful checkout
        verify(httpSession).removeAttribute("cart");
    }

@Test
void processCheckout_emptyItemsList_returnsEmptyCart() {
    Cart cart = new Cart(new ArrayList<>(), 0);

    when(checkoutRepository.isValidCreditCard(any(), any(), any(), any())).thenReturn(true);
    when(checkoutRepository.findCustomerId(any(), any(), any())).thenReturn(1);
    when(httpSession.getAttribute("customerId")).thenReturn(1);
    when(httpSession.getAttribute("cart")).thenReturn(cart);

    CheckoutResult result = checkoutService.processCheckout(
            "Janet",
            "Trink",
            "1354895485215896548",
            "2004-03-25");

    assertFalse(result.isSuccess());
    assertEquals("EMPTY_CART", result.getCode());
    assertEquals("Your cart is empty.", result.getMessage());
}

}