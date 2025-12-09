package com.kyc.core.config;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * HTTP Method Security Filter
 * Issue 2 - Insecure HTTP Methods
 */
@WebFilter(urlPatterns = "/*", filterName = "HttpMethodSecurityFilter")
public class HttpMethodSecurityFilter implements Filter {

    private static final Set<String> BLOCKED_METHODS = new HashSet<>(
        Arrays.asList("DELETE", "TRACE", "TRACK")
    );

    private static final Set<String> ALLOWED_METHODS = new HashSet<>(
        Arrays.asList("GET", "POST", "PUT", "HEAD")
    );

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String method = httpRequest.getMethod().toUpperCase();

        if (BLOCKED_METHODS.contains(method)) {
            httpResponse.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            httpResponse.setHeader("Allow", "GET, POST, PUT, OPTIONS, HEAD");
            httpResponse.setContentType("application/json");
            httpResponse.getWriter().write("{\"error\":\"Method " + method + " is not allowed\"}");
            return;
        }

        if ("OPTIONS".equals(method)) {
            String origin = httpRequest.getHeader("Origin");
            if (origin == null || origin.isEmpty()) {
                httpResponse.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                httpResponse.setHeader("Allow", "GET, POST, PUT, HEAD");
                httpResponse.setContentType("application/json");
                httpResponse.getWriter().write("{\"error\":\"OPTIONS method is only allowed for CORS preflight requests\"}");
                return;
            }
        }

        if (ALLOWED_METHODS.contains(method) || "OPTIONS".equals(method)) {
            chain.doFilter(request, response);
        } else {
            httpResponse.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            httpResponse.setHeader("Allow", "GET, POST, PUT, OPTIONS, HEAD");
            httpResponse.setContentType("application/json");
            httpResponse.getWriter().write("{\"error\":\"Method " + method + " is not allowed\"}");
        }
    }

    @Override
    public void destroy() {
    }
}
