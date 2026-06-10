package com.duytranth28_38.ShopApp.configuration;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Slf4j
public class SepayConfig  extends OncePerRequestFilter {

    @Value("${app.sepay.apiKey}")
    private String sepaySecretKey;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();
        if (path.startsWith("/payment/sepay/webhooks")) {

            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.equals(" ")) {
                log.warn("Missing or malformed Authorization header");
                sendUnauthorizedResponse(response,"Missing or malformed Authorization header");
                return;
            }

            String key = authHeader.substring(authHeader.lastIndexOf(" ") + 1);
            if (!key.equals(sepaySecretKey)) {
                log.warn("Invalid API Key: {}", key);
                sendUnauthorizedResponse(response, "Invalid API Key");
                return;
            }
        }
        filterChain.doFilter(request, response);

    }

    private void sendUnauthorizedResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\": \"" + message + "\"}");
    }
}
