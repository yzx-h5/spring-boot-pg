package com.example.service;

import com.example.common.api.ApiResponse;
import com.example.common.api.ApiStatus;
import com.example.common.security.JwtUtil;
import com.example.common.security.TokenBlacklistService;
import com.example.dto.CreateUserRequest;
import com.example.dto.LoginRequest;
import com.example.dto.LoginTokenResponse;
import com.example.dto.RegisterResponse;
import com.example.dto.TokenValidationResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final AuthUserService authUserService;
    private final TokenBlacklistService tokenBlacklistService;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtUtil jwtUtil,
                       AuthUserService authUserService,
                       TokenBlacklistService tokenBlacklistService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.authUserService = authUserService;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    public ResponseEntity<ApiResponse<?>> login(LoginRequest loginRequest, HttpServletRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
            String token = jwtUtil.generateToken(authentication.getName());

            LoginTokenResponse data = new LoginTokenResponse(token);
            ApiResponse<?> resp = ApiResponse.success("登录成功", data, request.getRequestURI());
            return noStore(ResponseEntity.ok()).body(resp);
        } catch (AuthenticationException e) {
            ApiResponse<?> resp = ApiResponse.error(ApiStatus.UNAUTHORIZED, "用户名或密码错误", request.getRequestURI());
            return ResponseEntity.status(ApiStatus.UNAUTHORIZED.httpStatus()).body(resp);
        }
    }

    public ResponseEntity<ApiResponse<?>> validateToken(String token, HttpServletRequest request) {
        try {
            token = jwtUtil.resolveToken(token);
            if (token != null && !tokenBlacklistService.isBlacklisted(token) && jwtUtil.validateToken(token)) {
                TokenValidationResponse data = new TokenValidationResponse(jwtUtil.getUsernameFromToken(token));
                return ResponseEntity.ok(ApiResponse.success("Token有效", data, request.getRequestURI()));
            }
            return ResponseEntity.status(ApiStatus.UNAUTHORIZED.httpStatus())
                .body(ApiResponse.error(ApiStatus.UNAUTHORIZED, "Token无效或已过期", request.getRequestURI()));
        } catch (Exception e) {
            return ResponseEntity.status(ApiStatus.UNAUTHORIZED.httpStatus())
                .body(ApiResponse.error(ApiStatus.UNAUTHORIZED, "Token验证失败", request.getRequestURI()));
        }
    }

    public ResponseEntity<ApiResponse<?>> register(CreateUserRequest createUserRequest, HttpServletRequest request) {
        var user = authUserService.createUser(createUserRequest);
        RegisterResponse data = new RegisterResponse(user.getId(), user.getUsername(), user.getEmail());

        ApiResponse<?> resp = ApiResponse.success(
            ApiStatus.CREATED, "注册成功", data, request.getRequestURI());
        return ResponseEntity.status(ApiStatus.CREATED.httpStatus()).body(resp);
    }

    public ResponseEntity<ApiResponse<?>> logout(HttpServletRequest request) {
        String rawToken = jwtUtil.resolveToken(request.getHeader("Authorization"));
        if (rawToken != null && jwtUtil.validateToken(rawToken)) {
            tokenBlacklistService.blacklistToken(rawToken, jwtUtil.getExpirationMillis(rawToken));
        }
        return noStore(ResponseEntity.ok())
            .body(ApiResponse.success("退出成功", null, request.getRequestURI()));
    }

    private ResponseEntity.BodyBuilder noStore(ResponseEntity.BodyBuilder builder) {
        return builder
            .cacheControl(CacheControl.noStore())
            .header(HttpHeaders.PRAGMA, "no-cache");
    }
}
