package com.example.gateway.security;

import com.example.common.web.RequestIdConstants;
import com.example.gateway.config.GatewaySecurityProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class GatewayAuthenticationFilterTest {

    @Test
    void whitelistedPathSkipsAuthentication() throws Exception {
        GatewaySecurityProperties properties = new GatewaySecurityProperties();
        properties.setWhitelist(List.of("/api/auth/login"));
        GatewayErrorResponseWriter writer = new GatewayErrorResponseWriter(new ObjectMapper());
        AuthValidationClient client = mock(AuthValidationClient.class);
        GatewayAuthenticationFilter filter = new GatewayAuthenticationFilter(properties, writer, client);

        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/auth/login");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (req, resp) -> ((MockHttpServletResponse) resp).setStatus(204);

        filter.doFilter(request, response, chain);

        assertEquals(204, response.getStatus());
        verifyNoInteractions(client);
    }

    @Test
    void missingAuthorizationReturnsUnauthorized() throws Exception {
        GatewayAuthenticationFilter filter = createFilter(mock(AuthValidationClient.class));

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/users/stats");
        request.setAttribute(RequestIdConstants.REQUEST_ID_ATTR, "req-1");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, noopChain());

        assertEquals(401, response.getStatus());
    }

    @Test
    void invalidTokenReturnsUnauthorized() throws Exception {
        AuthValidationClient client = mock(AuthValidationClient.class);
        when(client.validate("Bearer bad")).thenReturn(AuthValidationResult.invalid());
        GatewayAuthenticationFilter filter = createFilter(client);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/users/stats");
        request.addHeader("Authorization", "Bearer bad");
        request.setAttribute(RequestIdConstants.REQUEST_ID_ATTR, "req-2");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, noopChain());

        assertEquals(401, response.getStatus());
    }

    @Test
    void unavailableAuthServiceReturnsBadGateway() throws Exception {
        AuthValidationClient client = mock(AuthValidationClient.class);
        when(client.validate("Bearer token")).thenReturn(AuthValidationResult.unavailable("timeout"));
        GatewayAuthenticationFilter filter = createFilter(client);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/users/stats");
        request.addHeader("Authorization", "Bearer token");
        request.setAttribute(RequestIdConstants.REQUEST_ID_ATTR, "req-3");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, noopChain());

        assertEquals(502, response.getStatus());
    }

    @Test
    void validTokenPassesThrough() throws Exception {
        AuthValidationClient client = mock(AuthValidationClient.class);
        when(client.validate("Bearer ok")).thenReturn(AuthValidationResult.valid("alice"));
        GatewayAuthenticationFilter filter = createFilter(client);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/users/stats");
        request.addHeader("Authorization", "Bearer ok");
        request.setAttribute(RequestIdConstants.REQUEST_ID_ATTR, "req-4");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (req, resp) -> ((MockHttpServletResponse) resp).setStatus(204);

        filter.doFilter(request, response, chain);

        assertEquals(204, response.getStatus());
        assertNull(response.getHeader("X-Authenticated-User"));
    }

    private GatewayAuthenticationFilter createFilter(AuthValidationClient client) {
        GatewaySecurityProperties properties = new GatewaySecurityProperties();
        properties.setWhitelist(List.of("/api/auth/login", "/api/auth/register", "/api/gateway/info", "/actuator/**"));
        return new GatewayAuthenticationFilter(properties,
            new GatewayErrorResponseWriter(new ObjectMapper()), client);
    }

    private FilterChain noopChain() {
        return (request, response) -> {
            throw new IOException("filter chain should not be invoked");
        };
    }
}
