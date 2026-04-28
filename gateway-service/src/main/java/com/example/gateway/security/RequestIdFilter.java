package com.example.gateway.security;

import com.example.common.web.RequestIdConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Locale;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestIdFilter extends OncePerRequestFilter {

    private static final String EXPOSE_HEADERS = "Access-Control-Expose-Headers";
    private static final String TOKEN_HEADER = "x-token";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String requestId = request.getHeader(RequestIdConstants.REQUEST_ID_HEADER);
        if (requestId == null || requestId.isBlank()) {
            requestId = UUID.randomUUID().toString();
        }
        request.setAttribute(RequestIdConstants.REQUEST_ID_ATTR, requestId);
        response.setHeader(RequestIdConstants.REQUEST_ID_HEADER, requestId);
        exposeHeaders(response);
        MDC.put(RequestIdConstants.MDC_KEY, requestId);

        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(RequestIdConstants.MDC_KEY);
        }
    }

    private void exposeHeaders(HttpServletResponse response) {
        String current = response.getHeader(EXPOSE_HEADERS);
        if (current == null || current.isBlank()) {
            response.setHeader(EXPOSE_HEADERS, RequestIdConstants.REQUEST_ID_HEADER + "," + TOKEN_HEADER);
            return;
        }

        String normalized = current.toLowerCase(Locale.ROOT);
        boolean missingRequestId = !normalized.contains(RequestIdConstants.REQUEST_ID_HEADER.toLowerCase(Locale.ROOT));
        boolean missingToken = !normalized.contains(TOKEN_HEADER);
        if (!missingRequestId && !missingToken) {
            return;
        }

        StringBuilder updated = new StringBuilder(current);
        if (missingRequestId) {
            updated.append(", ").append(RequestIdConstants.REQUEST_ID_HEADER);
        }
        if (missingToken) {
            updated.append(", ").append(TOKEN_HEADER);
        }
        response.setHeader(EXPOSE_HEADERS, updated.toString());
    }
}
