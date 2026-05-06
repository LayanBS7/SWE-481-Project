package com.swe481.backend.ServiceUnitTesting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jooq.swe481.generated.tables.records.CustomersRecord;
import com.swe481.backend.Dto.Auth.LoginRequest;
import com.swe481.backend.Dto.Auth.LoginResponse;
import com.swe481.backend.Dto.Auth.RegisterRequest;
import com.swe481.backend.Dto.Auth.RegisterResponse;
import com.swe481.backend.Dto.Repo.CustomerRepository;
import com.swe481.backend.service.serviceImp.AuthServiceImpl;

/**
 * Unit tests for AuthServiceImpl methods.
 * 
 */
@ExtendWith(MockitoExtension.class)
public class AuthServiceImplUnitTest {
    private CustomerRepository customerRepository;
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        customerRepository = mock(CustomerRepository.class);
        authService = new AuthServiceImpl(customerRepository);

    }

    /**
     * Tests the behavior of login(...)
     * 
     * The tested scenarios include:
     * - Valid credentials → login succeeds.
     * - Missing or empty input → validation error is returned.
     * - wrong email and passowrd → login fails.
     * - correct email wrong password → login fails.
     * - wrong email correct password → login fails.
     */
    @Test
    void login_validRequest_returnsSuccessTrueAndCorrectMessage() {
        // Arrange — mock the repository to return a valid user
        CustomersRecord mockUser = new CustomersRecord();
        mockUser.setEmail("ar@tilae.com");
        mockUser.setPassword("strike");
        mockUser.setId(150001);
        when(customerRepository.findByEmail(anyString())).thenReturn(mockUser);

        LoginRequest request = new LoginRequest("ar@tilae.com", "strike");

        // Act
        LoginResponse response = authService.login(request);

        System.out.println(response.getMessage());

        // Assert
        assertNotNull(response);
        assertEquals("Login successful", response.getMessage());
        assertTrue(response.isSuccess());
        assertEquals(150001, response.getCustomerId());

    }

    @Test
    void login_emptyEmailOrPassword_returnsFailure() {
        // Arrange — empty strings trigger the blank check
        LoginRequest request = new LoginRequest("", "");

        // Act
        LoginResponse response = authService.login(request);

        // Assert
        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals("Email and password required", response.getMessage());
        assertNull(response.getCustomerId());

    }

    @Test
    void login_invalidCredentials_returnsFailure() {
        // Arrange — repository returns null 
        when(customerRepository.findByEmail(anyString())).thenReturn(null);

        LoginRequest request = new LoginRequest("wrong@email.com", "wrong");

        // Act
        LoginResponse response = authService.login(request);

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals("Invalid email or password", response.getMessage());
        assertNull(response.getCustomerId());
    }

    @Test
    void login_validEmailWrongPassword_returnsFailure() {
        // Arrange — repository returns user but password does not match
        CustomersRecord mockUser = new CustomersRecord();
        mockUser.setEmail("Parker234@aol.com");
        mockUser.setPassword("test");
        when(customerRepository.findByEmail("Parker234@aol.com")).thenReturn(mockUser);

        LoginRequest request = new LoginRequest("Parker234@aol.com", "wrongPassword");

        // Act
        LoginResponse response = authService.login(request);

        // Assert
        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals("Invalid email or password", response.getMessage());
        assertNull(response.getCustomerId());
    }

    @Test
    void login_wrongEmailValidPassword_returnsFailure() {
        // Arrange — repository returns null since email not found
        when(customerRepository.findByEmail(anyString())).thenReturn(null);

        LoginRequest request = new LoginRequest("wrong@email.com", "test");

        // Act
        LoginResponse response = authService.login(request);

        // Assert
        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals("Invalid email or password", response.getMessage());
        assertNull(response.getCustomerId());
    }

    @Test
    void register_validRequest_returnsSuccessTrueAndCorrectMessage() {
        // Arrange — mock repository to allow registration
        when(customerRepository.emailExists("hailah@email.com")).thenReturn(false);
        when(customerRepository.creditCardExists(anyString())).thenReturn(false);
        when(customerRepository.insertCustomerWithCreditCard(any())).thenReturn(42);

        RegisterRequest request = new RegisterRequest(
                "Hailah",
                "Saad",
                "hailah@email.com",
                "1234",
                "Hittin",
                "0011 2233 4455 6677",
                "2026-12-31", "Hailah", "Saad");

        // Act
        RegisterResponse response = authService.register(request);

        // Assert
        assertNotNull(response);
        assertEquals("User registered successfully", response.getMessage());
        assertTrue(response.isSuccess());
        assertEquals(42, response.getCustomerId());
    }

    @Test
    void register_withEmptyEmail_shouldReturnFailure() {
        RegisterRequest rquest = new RegisterRequest(
                "Hailah",
                "Saad",
                "", // ← email empty
                "1234",
                "Hittin",
                "0011 2233 4455 6677",
                "2026-12-31", "Hailah", "Saad");

        // Act
        RegisterResponse response = authService.register(rquest);

        // Expect failure
        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals("All fields are required", response.getMessage());
        assertNull(response.getCustomerId());
    }

    @Test
    void register_withExpiredCard_returnsFailure() {
        // Arrange — card expiration is in the past
        // Service checks expiration.isBefore(LocalDate.now())
        RegisterRequest request = new RegisterRequest(
                "Hailah", "Saad",
                "hailah@email.com", "1234",
                "Riyadh",
                "0011223344556677",
                "2020-01-01", // ← expired
                "Hailah", "Saad");

        // Act
        RegisterResponse response = authService.register(request);

        // Assert
        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals("Credit card is expired", response.getMessage());
        assertNull(response.getCustomerId());
    }

    @Test
    void register_withEmailAlreadyTaken_returnsFailure() {
        // Arrange — mock repository to say email already exists
        when(customerRepository.emailExists("hailah@email.com")).thenReturn(true);

        RegisterRequest request = new RegisterRequest(
                "Hailah", "Saad",
                "hailah@email.com", "1234",
                "Riyadh",
                "0011223344556677",
                "2026-12-31",
                "Hailah", "Saad");

        // Act
        RegisterResponse response = authService.register(request);

        // Assert
        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals("Email already in use", response.getMessage());
        assertNull(response.getCustomerId());
    }

    @Test
    void register_withCreditCardAlreadyInUse_returnsFailure() {
        // Arrange — mock repository to say card already exists
        when(customerRepository.emailExists("hailah@email.com")).thenReturn(false);
        when(customerRepository.creditCardExists("0011223344556677")).thenReturn(true);

        RegisterRequest request = new RegisterRequest(
                "Hailah", "Saad",
                "hailah@email.com", "1234",
                "Riyadh",
                "0011223344556677",
                "2026-12-31",
                "Hailah", "Saad");

        // Act
        RegisterResponse response = authService.register(request);

        // Assert
        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals("Credit card already in use", response.getMessage());
        assertNull(response.getCustomerId());
}
}