package com.example.controller;

import com.example.common.api.ApiResponse;
import com.example.dto.CreateUserRequest;
import com.example.dto.LoginRequest;
import com.example.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request) {
        return authService.login(loginRequest, request);
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<?>> register(@Valid @RequestBody CreateUserRequest createUserRequest,
                                                   HttpServletRequest request) {
        return authService.register(createUserRequest, request);
    }

    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<?>> validateToken(@RequestHeader("Authorization") String token,
                                                        HttpServletRequest request) {
        return authService.validateToken(token, request);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<?>> logout(HttpServletRequest request) {
        return authService.logout(request);
    }
}
