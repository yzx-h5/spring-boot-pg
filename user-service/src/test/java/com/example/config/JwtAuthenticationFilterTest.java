package com.example.config;

import com.example.service.TokenBlacklistService;
import com.example.util.JwtUtil;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JwtAuthenticationFilterTest {

  private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter();
  private final JwtUtil jwtUtil = mock(JwtUtil.class);
  private final UserDetailsService userDetailsService = mock(UserDetailsService.class);
  private final TokenBlacklistService tokenBlacklistService = mock(TokenBlacklistService.class);

  JwtAuthenticationFilterTest() {
    ReflectionTestUtils.setField(filter, "jwtUtil", jwtUtil);
    ReflectionTestUtils.setField(filter, "userDetailsService", userDetailsService);
    ReflectionTestUtils.setField(filter, "tokenBlacklistService", tokenBlacklistService);
  }

  @AfterEach
  void clearSecurityContext() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void validTokenAuthenticatesRequestWithoutRefreshingToken() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader("Authorization", "Bearer jwt-token");
    MockHttpServletResponse response = new MockHttpServletResponse();
    FilterChain filterChain = mock(FilterChain.class);
    UserDetails userDetails = User.withUsername("alice").password("encoded").authorities("ROLE_USER").build();

    when(jwtUtil.resolveToken("Bearer jwt-token")).thenReturn("jwt-token");
    when(tokenBlacklistService.isBlacklisted("jwt-token")).thenReturn(false);
    when(jwtUtil.validateToken("jwt-token")).thenReturn(true);
    when(jwtUtil.getUsernameFromToken("jwt-token")).thenReturn("alice");
    when(userDetailsService.loadUserByUsername("alice")).thenReturn(userDetails);

    filter.doFilter(request, response, filterChain);

    assertNotNull(SecurityContextHolder.getContext().getAuthentication());
    assertNull(response.getHeader("x-token"));
    verify(filterChain).doFilter(request, response);
  }

  @Test
  void blacklistedTokenDoesNotAuthenticateRequest() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader("Authorization", "Bearer jwt-token");
    MockHttpServletResponse response = new MockHttpServletResponse();
    FilterChain filterChain = mock(FilterChain.class);

    when(jwtUtil.resolveToken("Bearer jwt-token")).thenReturn("jwt-token");
    when(tokenBlacklistService.isBlacklisted("jwt-token")).thenReturn(true);

    filter.doFilter(request, response, filterChain);

    assertNull(SecurityContextHolder.getContext().getAuthentication());
    verify(filterChain).doFilter(request, response);
  }
}
