package com.kyc.core.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CspFilter implements Filter {

    @Value("${security.csp.policy}")
    private String cspPolicy;

    @Value("${security.csp.enabled:true}")
    private boolean cspEnabled;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Add Content Security Policy header
        if (cspEnabled) {
            httpResponse.setHeader("Content-Security-Policy", cspPolicy);
        }

        // Add X-Content-Type-Options to prevent MIME-sniffing
        httpResponse.setHeader("X-Content-Type-Options", "nosniff");

        // Add X-Frame-Options to prevent clickjacking
        httpResponse.setHeader("X-Frame-Options", "DENY");

        // Add X-XSS-Protection header
        httpResponse.setHeader("X-XSS-Protection", "1; mode=block");

        // Add Referrer-Policy header
        httpResponse.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");

        // Add Strict-Transport-Security (HSTS) header for HTTPS
        httpResponse.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");

        chain.doFilter(request, response);
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Initialization logic if needed
    }

    @Override
    public void destroy() {
        // Cleanup logic if needed
    }
}
