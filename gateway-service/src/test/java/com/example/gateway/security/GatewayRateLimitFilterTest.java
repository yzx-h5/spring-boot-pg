package com.example.gateway.security;

import com.example.common.web.RequestIdConstants;
import com.example.gateway.config.GatewayRateLimitProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GatewayRateLimitFilterTest {

    @Test
    void authEndpointGetsRateLimited() throws Exception {
        GatewayRateLimitProperties properties = new GatewayRateLimitProperties();
        properties.setAuthRequestsPerMinute(1);
        properties.setDefaultRequestsPerMinute(100);
        GatewayRateLimitFilter filter = new GatewayRateLimitFilter(
            properties, new GatewayErrorResponseWriter(new ObjectMapper()));

        MockHttpServletRequest first = new MockHttpServletRequest("POST", "/api/auth/login");
        first.setRemoteAddr("127.0.0.1");
        first.setAttribute(RequestIdConstants.REQUEST_ID_ATTR, "req-1");
        MockHttpServletResponse firstResponse = new MockHttpServletResponse();

        filter.doFilter(first, firstResponse, okChain());
        assertEquals(204, firstResponse.getStatus());

        MockHttpServletRequest second = new MockHttpServletRequest("POST", "/api/auth/login");
        second.setRemoteAddr("127.0.0.1");
        second.setAttribute(RequestIdConstants.REQUEST_ID_ATTR, "req-2");
        MockHttpServletResponse secondResponse = new MockHttpServletResponse();

        filter.doFilter(second, secondResponse, okChain());
        assertEquals(429, secondResponse.getStatus());
    }

    @Test
    void authenticatedUserUsesUserScopedBucket() throws Exception {
        GatewayRateLimitProperties properties = new GatewayRateLimitProperties();
        properties.setAuthRequestsPerMinute(10);
        properties.setDefaultRequestsPerMinute(1);
        GatewayRateLimitFilter filter = new GatewayRateLimitFilter(
            properties, new GatewayErrorResponseWriter(new ObjectMapper()));

        MockHttpServletRequest first = new MockHttpServletRequest("GET", "/api/users/stats");
        first.setAttribute(RequestIdConstants.REQUEST_ID_ATTR, "req-3");
        first.setAttribute(GatewayAuthenticationFilter.AUTHENTICATED_USER_ATTR, "alice");
        MockHttpServletResponse firstResponse = new MockHttpServletResponse();
        filter.doFilter(first, firstResponse, okChain());
        assertEquals(204, firstResponse.getStatus());

        MockHttpServletRequest second = new MockHttpServletRequest("GET", "/api/users/stats");
        second.setAttribute(RequestIdConstants.REQUEST_ID_ATTR, "req-4");
        second.setAttribute(GatewayAuthenticationFilter.AUTHENTICATED_USER_ATTR, "alice");
        MockHttpServletResponse secondResponse = new MockHttpServletResponse();
        filter.doFilter(second, secondResponse, okChain());
        assertEquals(429, secondResponse.getStatus());
    }

    private FilterChain okChain() {
        return (request, response) -> ((MockHttpServletResponse) response).setStatus(204);
    }
}
