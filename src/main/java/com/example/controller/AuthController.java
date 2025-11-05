package com.example.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.dto.LoginRequest;
import com.example.dto.CreateUserRequest;
import com.example.service.AuthService;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private final AuthService authService;

  @Autowired
  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/login")
  public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request) {
    return authService.login(loginRequest, request);
  }

  @PostMapping("/register")
  public ResponseEntity<?> register(@Valid @RequestBody CreateUserRequest createUserRequest,
      HttpServletRequest request) {
    return authService.register(createUserRequest, request);
  }

  @PostMapping("/validate")
  public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String token, HttpServletRequest request) {
    return authService.validateToken(token, request);
  }

  @PostMapping("/logout")
  public ResponseEntity<?> logout(HttpServletRequest request) {
    return authService.logout(request);
  }
}