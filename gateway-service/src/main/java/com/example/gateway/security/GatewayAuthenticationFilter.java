package com.example.gateway.security;

import com.example.common.api.ApiStatus;
import com.example.gateway.config.GatewaySecurityProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(2)
public class GatewayAuthenticationFilter extends OncePerRequestFilter {
    static final String AUTHENTICATED_USER_ATTR = "gatewayAuthenticatedUser";

    private final GatewaySecurityProperties securityProperties;
    private final GatewayErrorResponseWriter errorResponseWriter;
    private final AuthValidationClient authValidationClient;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public GatewayAuthenticationFilter(GatewaySecurityProperties securityProperties,
                                       GatewayErrorResponseWriter errorResponseWriter,
                                       AuthValidationClient authValidationClient) {
        this.securityProperties = securityProperties;
        this.errorResponseWriter = errorResponseWriter;
        this.authValidationClient = authValidationClient;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (isWhitelisted(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization == null || authorization.isBlank()) {
            errorResponseWriter.write(request, response, ApiStatus.UNAUTHORIZED, "Missing Authorization header");
            return;
        }

        AuthValidationResult validationResult = authValidationClient.validate(authorization);
        if (validationResult.serviceUnavailable()) {
            errorResponseWriter.write(request, response, ApiStatus.BAD_GATEWAY,
                "Authentication service unavailable");
            return;
        }
        if (!validationResult.valid()) {
            errorResponseWriter.write(request, response, ApiStatus.UNAUTHORIZED, "Invalid or expired token");
            return;
        }

        if (validationResult.username() != null && !validationResult.username().isBlank()) {
            request.setAttribute(AUTHENTICATED_USER_ATTR, validationResult.username());
            response.setHeader("X-Authenticated-User", validationResult.username());
        }
        filterChain.doFilter(request, response);
    }

    private boolean isWhitelisted(String path) {
        return securityProperties.getWhitelist().stream().anyMatch(pattern -> pathMatcher.match(pattern, path));
    }
}
