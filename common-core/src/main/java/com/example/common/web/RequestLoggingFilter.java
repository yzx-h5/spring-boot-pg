package com.example.common.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);
    private static final long SLOW_REQUEST_THRESHOLD_MS = 1_000L;
    private static final long VERY_SLOW_REQUEST_THRESHOLD_MS = 3_000L;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        long start = System.currentTimeMillis();
        String uri = request.getRequestURI();

        if (shouldNotLog(uri)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            long cost = System.currentTimeMillis() - start;
            logRequest(
                request.getMethod(),
                uri,
                response.getStatus(),
                cost,
                RequestIdHolder.getCurrentRequestId()
            );
        }
    }

    private boolean shouldNotLog(String uri) {
        return uri.startsWith("/actuator/health")
            || uri.startsWith("/actuator/metrics")
            || "/favicon.ico".equals(uri);
    }

    private void logRequest(String method, String uri, int status, long cost, String requestId) {
        String message = String.format("%s %s -> %d (%d ms)", method, uri, status, cost);
        if (status >= 500) {
            log.error("[reqId={}] [SERVER_ERROR] {}", requestId, message);
            return;
        }
        if (status >= 400) {
            log.warn("[reqId={}] [CLIENT_ERROR] {}", requestId, message);
            return;
        }
        if (cost >= VERY_SLOW_REQUEST_THRESHOLD_MS) {
            log.warn("[reqId={}] [VERY_SLOW] {}", requestId, message);
            return;
        }
        if (cost >= SLOW_REQUEST_THRESHOLD_MS) {
            log.warn("[reqId={}] [SLOW] {}", requestId, message);
            return;
        }
        log.debug("[reqId={}] {}", requestId, message);
    }
}
