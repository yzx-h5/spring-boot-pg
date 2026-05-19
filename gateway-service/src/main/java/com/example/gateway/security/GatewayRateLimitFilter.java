package com.example.gateway.security;

import com.example.common.api.ApiStatus;
import com.example.gateway.config.GatewayRateLimitProperties;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(3)
public class GatewayRateLimitFilter extends OncePerRequestFilter {

    private static final String AUTHENTICATED_USER_ATTR = "gatewayAuthenticatedUser";
    private static final String REMAINING_HEADER = "X-RateLimit-Remaining";
    private static final String RETRY_AFTER_HEADER = "Retry-After";

    private final GatewayRateLimitProperties properties;
    private final GatewayErrorResponseWriter errorResponseWriter;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private final Cache<String, Bucket> buckets = Caffeine.newBuilder()
        .expireAfterAccess(30, TimeUnit.MINUTES)
        .maximumSize(50_000)
        .build();

    public GatewayRateLimitFilter(GatewayRateLimitProperties properties,
                                  GatewayErrorResponseWriter errorResponseWriter) {
        this.properties = properties;
        this.errorResponseWriter = errorResponseWriter;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String key = resolveKey(request);
        Bucket bucket = buckets.get(key, k -> newBucket(request));
        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);

        response.setHeader(REMAINING_HEADER, Long.toString(Math.max(0, probe.getRemainingTokens())));
        if (!probe.isConsumed()) {
            response.setHeader(RETRY_AFTER_HEADER,
                Long.toString(TimeUnit.NANOSECONDS.toSeconds(probe.getNanosToWaitForRefill()) + 1));
            errorResponseWriter.write(request, response, ApiStatus.TOO_MANY_REQUESTS, "Rate limit exceeded");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private Bucket newBucket(HttpServletRequest request) {
        int capacity = isAuthEndpoint(request.getRequestURI())
            ? properties.getAuthRequestsPerMinute()
            : properties.getDefaultRequestsPerMinute();
        Bandwidth bandwidth = Bandwidth.classic(capacity, Refill.greedy(capacity, Duration.ofMinutes(1)));
        return Bucket.builder().addLimit(bandwidth).build();
    }

    private boolean isAuthEndpoint(String path) {
        return pathMatcher.match("/api/auth/login", path) || pathMatcher.match("/api/auth/register", path);
    }

    private String resolveKey(HttpServletRequest request) {
        Object username = request.getAttribute(AUTHENTICATED_USER_ATTR);
        if (username instanceof String user && !user.isBlank()) {
            return request.getMethod() + ":" + request.getRequestURI() + ":user:" + user;
        }
        String clientIp = request.getHeader("X-Forwarded-For");
        if (clientIp == null || clientIp.isBlank()) {
            clientIp = request.getRemoteAddr();
        } else if (clientIp.contains(",")) {
            clientIp = clientIp.split(",")[0].trim();
        }
        return request.getMethod() + ":" + request.getRequestURI() + ":ip:" + clientIp;
    }
}
