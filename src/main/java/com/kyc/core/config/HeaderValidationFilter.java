package com.kyc.core.config;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.kyc.core.utils.CodecUtils;
import com.kyc.model.api.WebResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class HeaderValidationFilter extends OncePerRequestFilter {

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        String path = request.getRequestURI();

        // Only allow filter for /web/**, skip everything else
        return pathMatcher.match(buildFullPath(contextPath, "/web/loadKycMode"), path) ||
                pathMatcher.match(buildFullPath(contextPath, "/web/documentDownload"), path) ||
                !pathMatcher.match(buildFullPath(contextPath, "/web/**"), path);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, FilterChain filterChain)
            throws ServletException, IOException {
        Gson gson = new Gson();
        WebResponse response = new WebResponse();
        try {
            String transactionNumber = httpServletRequest.getHeader("Authorization");

            // Check if Authorization header is present
            if (transactionNumber == null || transactionNumber.trim().isEmpty()) {
                response.setStatus(false);
                response.setErrorCode("API-998");
                response.setMessage("Authorization header is missing.");
                httpServletResponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                httpServletResponse.setContentType("application/json");
                httpServletResponse.getWriter().write(gson.toJson(response));
                return;
            }

            String encToken = transactionNumber.replaceFirst("(?i)^Bearer\\s+", "");
            String token = CodecUtils.AesDecrypt(encToken, AppProperties.masProps().getAES_KEY());

            if (token == null || token.trim().isEmpty()) {
                response.setStatus(false);
                response.setErrorCode("API-999");
                response.setMessage("Failed to decrypt authorization token.");
                httpServletResponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                httpServletResponse.setContentType("application/json");
                httpServletResponse.getWriter().write(gson.toJson(response));
                return;
            }

            JsonObject obj = JsonParser.parseString(token).getAsJsonObject();
            String txnValue = obj.has("rawTxn") && !obj.get("rawTxn").isJsonNull()
                    ? obj.get("rawTxn").getAsString()
                    : "";
            String mobileNumber = obj.has("mobileNumber") && !obj.get("mobileNumber").isJsonNull()
                    ? obj.get("mobileNumber").getAsString().trim()
                    : "";
            httpServletRequest.setAttribute("Authorization", txnValue);
            httpServletRequest.setAttribute("mobileNumber", mobileNumber);
        } catch (Exception ex) {
            response.setStatus(false);
            response.setErrorCode("API-997");
            response.setMessage("Invalid header: " + ex.getMessage());

            httpServletResponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            httpServletResponse.setContentType("application/json");
            httpServletResponse.getWriter().write(gson.toJson(response));
            return;
        }
        filterChain.doFilter(httpServletRequest, httpServletResponse);
    }

    private String buildFullPath(String contextPath, String subPath) {
        if (contextPath == null || contextPath.isEmpty() || "/".equals(contextPath)) {
            return subPath.startsWith("/") ? subPath : "/" + subPath;
        }
        return contextPath.endsWith("/")
                ? contextPath + (subPath.startsWith("/") ? subPath.substring(1) : subPath)
                : contextPath + (subPath.startsWith("/") ? subPath : "/" + subPath);
    }

}