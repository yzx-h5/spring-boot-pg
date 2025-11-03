package controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import dto.LoginRequest;
import dto.CreateUserRequest;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  @Autowired
  private service.AuthService authService;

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