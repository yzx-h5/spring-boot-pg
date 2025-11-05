package com.example.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

  @Value("${app.jwt.secret:change-this-secret-to-a-very-long-random-string}")
  private String secret;

  @Value("${app.jwt.expiration-ms:86400000}") // 默认 1 天
  private long expirationMs;

  private SecretKey getSigningKey() {
    // jjwt 0.12.x 推荐使用至少 256-bit 的 key
    return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
  }

  public String generateToken(String username) {
    Date now = new Date();
    Date expiry = new Date(now.getTime() + expirationMs);

    return Jwts.builder()
        .subject(username)
        .issuedAt(now)
        .expiration(expiry)
        .signWith(getSigningKey())
        .compact();
  }

  public boolean validateToken(String token) {
    try {
      Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token);
      return true;
    } catch (Exception ex) {
      return false;
    }
  }

  public String getUsernameFromToken(String token) {
    Claims claims = Jwts.parser().verifyWith(getSigningKey()).build()
        .parseSignedClaims(token)
        .getPayload();
    return claims.getSubject();
  }

  public long getExpirationMillis(String token) {
    Claims claims = Jwts.parser().verifyWith(getSigningKey()).build()
        .parseSignedClaims(token)
        .getPayload();
    Date exp = claims.getExpiration();
    return (exp != null) ? exp.getTime() - System.currentTimeMillis() : 0L;
  }
}
