package com.example.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.dto.LoginRequest;
import com.example.dto.CreateUserRequest;
import com.example.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证管理", description = "用户认证相关接口，包括登录、注册、token验证等")
public class AuthController {

  private final AuthService authService;

  @Autowired
  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/login")
  @Operation(summary = "用户登录", description = "使用用户名和密码登录，返回 JWT token")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "登录成功，返回 token"),
      @ApiResponse(responseCode = "401", description = "用户名或密码错误")
  })
  @SecurityRequirement(name = "") // 登录接口不需要认证
  public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request) {
    return authService.login(loginRequest, request);
  }

  @PostMapping("/register")
  @Operation(summary = "用户注册", description = "创建新用户账号")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "注册成功"),
      @ApiResponse(responseCode = "400", description = "用户名已存在或参数错误")
  })
  @SecurityRequirement(name = "") // 注册接口不需要认证
  public ResponseEntity<?> register(@Valid @RequestBody CreateUserRequest createUserRequest,
      HttpServletRequest request) {
    return authService.register(createUserRequest, request);
  }

  @PostMapping("/validate")
  @Operation(summary = "验证 Token", description = "验证 JWT token 是否有效")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Token 有效"),
      @ApiResponse(responseCode = "401", description = "Token 无效或已过期")
  })
  @SecurityRequirement(name = "") // Token 验证接口不需要认证（自己携带 token）
  public ResponseEntity<?> validateToken(
      @Parameter(description = "JWT token（格式：Bearer token）", required = true)
      @RequestHeader("Authorization") String token, 
      HttpServletRequest request) {
    return authService.validateToken(token, request);
  }

  @PostMapping("/logout")
  @Operation(summary = "用户登出", description = "登出当前用户")
  @ApiResponse(responseCode = "200", description = "登出成功")
  public ResponseEntity<?> logout(HttpServletRequest request) {
    return authService.logout(request);
  }
}