package com.kyc.core.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SimpleCorsFilter implements Filter {

    @Value("${cors.allowed.origins}")
    private String allowedOrigins;

    @Value("${cors.allowed.methods}")
    private String allowedMethods;

    @Value("${cors.allowed.headers}")
    private String allowedHeaders;

    @Value("${cors.max.age}")
    private String maxAge;

    @Value("${cors.allow.credentials}")
    private boolean allowCredentials;

    private Set<String> allowedOriginsSet;

    public SimpleCorsFilter() {
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Parse allowed origins into a Set for efficient lookup
        if (allowedOrigins != null && !allowedOrigins.isEmpty()) {
            allowedOriginsSet = new HashSet<>(Arrays.asList(allowedOrigins.split(",")));
        } else {
            allowedOriginsSet = new HashSet<>();
        }
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletResponse response = (HttpServletResponse) res;
        HttpServletRequest request = (HttpServletRequest) req;

        String requestOrigin = request.getHeader("Origin");

        // Validate origin against allowed list
        if (requestOrigin != null && allowedOriginsSet.contains(requestOrigin)) {
            // Set specific origin instead of wildcard (required for credentials)
            response.setHeader("Access-Control-Allow-Origin", requestOrigin);

            // Allow credentials only with specific origins
            if (allowCredentials) {
                response.setHeader("Access-Control-Allow-Credentials", "true");
            }

            // Removed DELETE per Issue 2 - Insecure HTTP Methods
            response.setHeader("Access-Control-Allow-Methods", allowedMethods);
            response.setHeader("Access-Control-Max-Age", maxAge);
            response.setHeader("Access-Control-Allow-Headers", allowedHeaders);

            // Expose only necessary headers
            response.setHeader("Access-Control-Expose-Headers", "Content-Type, Authorization");
        } else if (requestOrigin != null) {
            // Origin not in allowed list - log but don't set CORS headers
            // This will cause CORS errors in the browser for unauthorized origins
            System.out.println("CORS: Rejected origin: " + requestOrigin);
        }

        // Handle preflight requests - only allow if origin is valid
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            if (requestOrigin != null && allowedOriginsSet.contains(requestOrigin)) {
                response.setStatus(HttpServletResponse.SC_OK);
            } else {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            }
        } else {
            chain.doFilter(req, res);
        }
    }
}