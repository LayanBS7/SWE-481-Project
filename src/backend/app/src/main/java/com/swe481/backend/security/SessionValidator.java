package com.swe481.backend.security;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public class SessionValidator {

    public static boolean isUnauthorized(HttpServletRequest request) {

        HttpSession session = request.getSession(false);
        return session == null || session.getAttribute("customerId") == null;}

}