package com.example.util;

import com.example.common.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtUtilTest {

  @Test
  void validateConfigurationRejectsDefaultSecret() {
    JwtUtil jwtUtil = new JwtUtil();
    ReflectionTestUtils.setField(jwtUtil, "secret", JwtUtil.DEFAULT_SECRET);
    ReflectionTestUtils.setField(jwtUtil, "expirationMs", 1_000L);
    ReflectionTestUtils.setField(jwtUtil, "activeProfiles", "prod");

    IllegalStateException exception = assertThrows(IllegalStateException.class, jwtUtil::validateConfiguration);

    assertEquals("生产环境禁止使用默认 JWT 密钥", exception.getMessage());
  }

  @Test
  void generateAndValidateTokenWithSafeSecret() {
    JwtUtil jwtUtil = new JwtUtil();
    ReflectionTestUtils.setField(jwtUtil, "secret", "test-secret-with-at-least-32-chars");
    ReflectionTestUtils.setField(jwtUtil, "expirationMs", 60_000L);
    ReflectionTestUtils.setField(jwtUtil, "activeProfiles", "dev");

    jwtUtil.validateConfiguration();
    String token = jwtUtil.generateToken("alice");

    assertNotNull(token);
    assertTrue(jwtUtil.validateToken(token));
    assertEquals("alice", jwtUtil.getUsernameFromToken(token));
    assertEquals("token-value", jwtUtil.resolveToken("Bearer token-value"));
  }
}
