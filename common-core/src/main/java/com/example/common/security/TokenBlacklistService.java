package com.example.common.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

@Service
public class TokenBlacklistService {

    private static final String KEY_PREFIX = "jwt:blacklist:";

    private final StringRedisTemplate stringRedisTemplate;

    public TokenBlacklistService(@Nullable StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public void blacklistToken(String token, long ttlMillis) {
        if (stringRedisTemplate == null || token == null || token.isEmpty() || ttlMillis <= 0) {
            return;
        }
        stringRedisTemplate.opsForValue().set(KEY_PREFIX + tokenHash(token), "1", Duration.ofMillis(ttlMillis));
    }

    public boolean isBlacklisted(String token) {
        if (stringRedisTemplate == null || token == null || token.isEmpty()) {
            return false;
        }
        return stringRedisTemplate.opsForValue().get(KEY_PREFIX + tokenHash(token)) != null;
    }

    private String tokenHash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm is not available", ex);
        }
    }
}
