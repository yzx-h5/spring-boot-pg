package com.example.service;

import com.example.common.api.ApiResponse;
import com.example.common.security.JwtUtil;
import com.example.common.security.TokenBlacklistService;
import com.example.dto.LoginTokenResponse;
import com.example.dto.LoginRequest;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private final AuthenticationManager authenticationManager = mock(AuthenticationManager.class);
    private final JwtUtil jwtUtil = mock(JwtUtil.class);
    private final AuthUserService authUserService = mock(AuthUserService.class);
    private final TokenBlacklistService tokenBlacklistService = mock(TokenBlacklistService.class);
    private final AuthService authService = new AuthService(
        authenticationManager, jwtUtil, authUserService, tokenBlacklistService);

    @Test
    void loginReturnsTokenInBodyWithoutExposingHeader() {
        LoginRequest loginRequest = new LoginRequest("alice", "password");
        HttpServletRequest request = mock(HttpServletRequest.class);
        Authentication authentication = mock(Authentication.class);

        when(request.getRequestURI()).thenReturn("/api/auth/login");
        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(authentication.getName()).thenReturn("alice");
        when(jwtUtil.generateToken("alice")).thenReturn("jwt-token");

        ResponseEntity<?> response = authService.login(loginRequest, request);

        assertEquals(200, response.getStatusCode().value());
        assertNull(response.getHeaders().getFirst("x-token"));
        assertEquals("no-store", response.getHeaders().getCacheControl());

        ApiResponse<?> body = assertInstanceOf(ApiResponse.class, response.getBody());
        assertEquals("登录成功", body.getMessage());
        LoginTokenResponse data = assertInstanceOf(LoginTokenResponse.class, body.getData());
        assertEquals("jwt-token", data.token());
    }

    @Test
    void loginReturnsUnauthorizedWhenCredentialsAreInvalid() {
        LoginRequest loginRequest = new LoginRequest("alice", "wrong");
        HttpServletRequest request = mock(HttpServletRequest.class);

        when(request.getRequestURI()).thenReturn("/api/auth/login");
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad credentials"));

        ResponseEntity<?> response = authService.login(loginRequest, request);

        assertEquals(401, response.getStatusCode().value());
        ApiResponse<?> body = assertInstanceOf(ApiResponse.class, response.getBody());
        assertEquals("用户名或密码错误", body.getMessage());
        assertNull(body.getData());
    }

    @Test
    void logoutBlacklistsCurrentTokenAndClearsHeader() {
        HttpServletRequest request = mock(HttpServletRequest.class);

        when(request.getRequestURI()).thenReturn("/api/auth/logout");
        when(request.getHeader("Authorization")).thenReturn("Bearer jwt-token");
        when(jwtUtil.resolveToken("Bearer jwt-token")).thenReturn("jwt-token");
        when(jwtUtil.validateToken("jwt-token")).thenReturn(true);
        when(jwtUtil.getExpirationMillis("jwt-token")).thenReturn(5_000L);

        ResponseEntity<?> response = authService.logout(request);

        verify(tokenBlacklistService).blacklistToken("jwt-token", 5_000L);
        assertEquals(200, response.getStatusCode().value());
        assertNull(response.getHeaders().getFirst("x-token"));
        assertEquals("no-store", response.getHeaders().getCacheControl());
    }
}
