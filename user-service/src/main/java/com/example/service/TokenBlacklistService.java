package com.example.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class TokenBlacklistService {

  private static final String KEY_PREFIX = "jwt:blacklist:";

  @Autowired
  private StringRedisTemplate stringRedisTemplate;

  public void blacklistToken(String token, long ttlMillis) {
    if (token == null || token.isEmpty() || ttlMillis <= 0) {
      return;
    }
    stringRedisTemplate.opsForValue().set(KEY_PREFIX + token, "1", Duration.ofMillis(ttlMillis));
  }

  public boolean isBlacklisted(String token) {
    if (token == null || token.isEmpty()) {
      return false;
    }
    String val = stringRedisTemplate.opsForValue().get(KEY_PREFIX + token);
    return val != null;
  }
}
