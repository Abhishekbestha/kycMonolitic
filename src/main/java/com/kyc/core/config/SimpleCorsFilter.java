package com.kyc.core.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Set;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SimpleCorsFilter implements Filter {

    @Value("${cors.allowed.origins}")
    private String allowedOrigins;

    // Whitelist of allowed origins - Update this list based on your deployment
    private static final Set<String> ALLOWED_ORIGINS = Set.of(
            "https://lankapay.net",
            "https://www.lankapay.net",
            "https://bo.lankapay.net",
            "https://appra.emudhra.com",  // eMudhra LankaPay Digital
            "https://lankatrustauthuat.lankapay.net",  // eMudhra LankaPay Digital
            "http://localhost:3000",  // For local development
            "http://localhost:8080"   // For local development
    );

    @Value("${cors.allowed.methods}")
    private String allowedMethods;

    @Value("${cors.allowed.headers}")
    private String allowedHeaders;

    @Value("${cors.max.age}")
    private String maxAge;

    public SimpleCorsFilter() {
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException, ServletException {
        HttpServletResponse response = (HttpServletResponse) res;
        HttpServletRequest request = (HttpServletRequest) req;

        String origin = request.getHeader("Origin");

        // Only set CORS headers if origin is whitelisted
        if (origin != null && ALLOWED_ORIGINS.contains(origin)) {
            response.setHeader("Access-Control-Allow-Origin", origin);
            response.setHeader("Access-Control-Allow-Credentials", "true");
        }

        response.setHeader("Access-Control-Allow-Methods", allowedMethods);
        response.setHeader("Access-Control-Max-Age", maxAge);
        response.setHeader("Access-Control-Allow-Headers", allowedHeaders);

        // Removed conflicting Cache-Control header (handled by NoCacheFilter)
        // Removed wildcard Access-Control-Expose-Headers for security

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
        } else {
            chain.doFilter(req, res);
        }
    }
}
