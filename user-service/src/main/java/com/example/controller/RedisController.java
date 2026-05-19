package com.example.controller;

import com.example.common.api.ApiResponse;
import com.example.service.RedisService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/redis")
public class RedisController {

    private final RedisService redisService;

    public RedisController(RedisService redisService) {
        this.redisService = redisService;
    }

    @GetMapping("/ping")
    public ResponseEntity<ApiResponse<String>> ping(HttpServletRequest request) {
        String result = redisService.ping();
        return ResponseEntity.ok(ApiResponse.success("Redis 连接测试成功", result, request.getRequestURI()));
    }

    @PostMapping("/set")
    public ResponseEntity<ApiResponse<String>> set(@RequestParam String key, @RequestParam String value, HttpServletRequest request) {
        redisService.set(key, value);
        return ResponseEntity.ok(ApiResponse.success("设置成功", "OK", request.getRequestURI()));
    }

    @GetMapping("/get")
    public ResponseEntity<ApiResponse<Object>> get(@RequestParam String key, HttpServletRequest request) {
        Object value = redisService.get(key);
        return ResponseEntity.ok(ApiResponse.success("获取成功", value, request.getRequestURI()));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<ApiResponse<Boolean>> delete(@RequestParam String key, HttpServletRequest request) {
        boolean deleted = redisService.delete(key);
        String message = deleted ? "删除成功" : "键不存在";
        return ResponseEntity.ok(ApiResponse.success(message, deleted, request.getRequestURI()));
    }
}
