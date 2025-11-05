package com.example.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.service.RedisService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/redis")
public class RedisController {

    @Autowired
    private RedisService redisService;

    /**
     * 测试 Redis 连接
     */
    @GetMapping("/ping")
    public Map<String, String> ping() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Redis 连接正常");
        response.put("test_result", redisService.ping());
        return response;
    }

    /**
     * 设置键值对
     */
    @PostMapping("/set")
    public Map<String, String> set(@RequestParam String key, @RequestParam String value) {
        redisService.set(key, value);
        
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "设置成功");
        return response;
    }

    /**
     * 获取值
     */
    @GetMapping("/get")
    public Map<String, Object> get(@RequestParam String key) {
        Object value = redisService.get(key);
        
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("key", key);
        response.put("value", value);
        return response;
    }

    /**
     * 删除键
     */
    @DeleteMapping("/delete")
    public Map<String, Object> delete(@RequestParam String key) {
        boolean deleted = redisService.delete(key);
        
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("deleted", deleted);
        return response;
    }
}

