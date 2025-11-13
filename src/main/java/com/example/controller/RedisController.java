package com.example.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.service.RedisService;
import com.example.dto.ApiResponse;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/redis")
public class RedisController {

    @Autowired
    private RedisService redisService;

    /**
     * 测试 Redis 连接
     */
    @GetMapping("/ping")
    public ResponseEntity<ApiResponse<String>> ping(HttpServletRequest request) {
        String result = redisService.ping();
        return ResponseEntity.ok(ApiResponse.success("Redis 连接测试成功", result, request.getRequestURI()));
    }

    /**
     * 设置键值对
     */
    @PostMapping("/set")
    public ResponseEntity<ApiResponse<String>> set(@RequestParam String key, @RequestParam String value, HttpServletRequest request) {
        redisService.set(key, value);
        return ResponseEntity.ok(ApiResponse.success("设置成功", "OK", request.getRequestURI()));
    }

    /**
     * 获取值
     */
    @GetMapping("/get")
    public ResponseEntity<ApiResponse<Object>> get(@RequestParam String key, HttpServletRequest request) {
        Object value = redisService.get(key);
        return ResponseEntity.ok(ApiResponse.success("获取成功", value, request.getRequestURI()));
    }

    /**
     * 删除键
     */
    @DeleteMapping("/delete")
    public ResponseEntity<ApiResponse<Boolean>> delete(@RequestParam String key, HttpServletRequest request) {
        boolean deleted = redisService.delete(key);
        String message = deleted ? "删除成功" : "键不存在";
        return ResponseEntity.ok(ApiResponse.success(message, deleted, request.getRequestURI()));
    }
}

