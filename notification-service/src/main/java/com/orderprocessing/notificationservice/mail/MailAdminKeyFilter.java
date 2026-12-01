package com.orderprocessing.notificationservice.mail;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class MailAdminKeyFilter extends OncePerRequestFilter {
    static final String HEADER = "X-Internal-Api-Key";

    private final String expectedKey;

    public MailAdminKeyFilter(String expectedKey) {
        this.expectedKey = expectedKey == null ? "" : expectedKey;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (!InternalApiKey.matches(expectedKey, request.getHeader(HEADER))) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"unauthorized\"}");
            return;
        }
        filterChain.doFilter(request, response);
    }
}
