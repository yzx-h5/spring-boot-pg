package com.example.service;

import com.example.dto.ApiResponse;
import com.example.dto.CreateUserRequest;
import com.example.dto.LoginRequest;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import com.example.util.JwtUtil;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {
  private final AuthenticationManager authenticationManager;
  private final JwtUtil jwtUtil;
  private final UserService userService;
  private final TokenBlacklistService tokenBlacklistService;
  @Autowired
  public AuthService(AuthenticationManager authenticationManager,
                     JwtUtil jwtUtil,
                     UserService userService,
                     TokenBlacklistService tokenBlacklistService) {
    this.authenticationManager = authenticationManager;
    this.jwtUtil = jwtUtil;
    this.userService = userService;
    this.tokenBlacklistService = tokenBlacklistService;
  }
  public ResponseEntity<?> login(LoginRequest loginRequest, HttpServletRequest request) {
    try {
      Authentication authentication = authenticationManager.authenticate(
          new UsernamePasswordAuthenticationToken(
              loginRequest.getUsername(),
              loginRequest.getPassword()));

      String token = jwtUtil.generateToken(authentication.getName());

      Map<String, Object> data = new HashMap<>();
      data.put("token", token);

      ApiResponse<Map<String, Object>> resp = ApiResponse.success(
          "登录成功",
          data,
          request.getRequestURI());
      return ResponseEntity.ok()
          .header("x-token", token)
          .body(resp);
    } catch (AuthenticationException e) {
      ApiResponse<?> resp = ApiResponse.error(
          401,
          "用户名或密码错误",
          request.getRequestURI());
      return ResponseEntity.status(401).body(resp);
    }
  }

  public ResponseEntity<?> validateToken(String token, HttpServletRequest request) {
    try {
      if (token.startsWith("Bearer ")) {
        token = token.substring(7);
      }

      if (!tokenBlacklistService.isBlacklisted(token) && jwtUtil.validateToken(token)) {
        String username = jwtUtil.getUsernameFromToken(token);
        Map<String, Object> data = new HashMap<>();
        data.put("username", username);
        ApiResponse<Map<String, Object>> resp = ApiResponse.success(
            "Token有效",
            data,
            request.getRequestURI());
        return ResponseEntity.ok(resp);
      } else {
        ApiResponse<?> resp = ApiResponse.error(
            401,
            "Token无效或已过期",
            request.getRequestURI());
        return ResponseEntity.status(401).body(resp);
      }
    } catch (Exception e) {
      ApiResponse<?> resp = ApiResponse.error(
          401,
          "Token验证失败",
          request.getRequestURI());
      return ResponseEntity.status(401).body(resp);
    }
  }

  public ResponseEntity<?> register(CreateUserRequest createUserRequest, HttpServletRequest request) {
    var user = userService.createUser(createUserRequest);
    Map<String, Object> data = new HashMap<>();
    data.put("id", user.getId());
    data.put("username", user.getUsername());
    data.put("email", user.getEmail());

    ApiResponse<Map<String, Object>> resp = ApiResponse.success(
        "注册成功",
        data,
        request.getRequestURI());
    resp.setStatusCode(201);
    return ResponseEntity.status(201).body(resp);
  }

  public ResponseEntity<?> logout(HttpServletRequest request) {
    String auth = request.getHeader("Authorization");
    String rawToken = null;
    if (auth != null && auth.startsWith("Bearer ")) {
      rawToken = auth.substring(7);
    }

    if (rawToken != null && jwtUtil.validateToken(rawToken)) {
      long ttl = jwtUtil.getExpirationMillis(rawToken);
      tokenBlacklistService.blacklistToken(rawToken, ttl);
    }

    ApiResponse<?> resp = ApiResponse.success(
        "退出成功",
        null,
        request.getRequestURI());
    return ResponseEntity.ok()
        .header("x-token", "")
        .body(resp);
  }
}
