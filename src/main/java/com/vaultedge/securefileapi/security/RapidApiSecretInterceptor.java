package com.vaultedge.securefileapi.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Interceptor to validate that requests are coming from RapidAPI.
 * It checks for the presence and correctness of the 'X-RapidAPI-Proxy-Secret' header.
 */
@Component
public class RapidApiSecretInterceptor implements HandlerInterceptor {

    private static final String RAPID_API_PROXY_SECRET_HEADER = "X-RapidAPI-Proxy-Secret";

    @Value("${rapidapi.proxy.secret}")
    private String configuredSecret;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // Allow OPTIONS requests (CORS preflight) to pass through without validation
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // Allow health check requests to pass through without validation
        if ("/health".equals(request.getRequestURI())) {
            return true;
        }

        String requestSecret = request.getHeader(RAPID_API_PROXY_SECRET_HEADER);

        if (configuredSecret == null || !configuredSecret.equals(requestSecret)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("Access Denied: Missing or invalid RapidAPI Proxy Secret.");
            return false;
        }

        return true;
    }
}
