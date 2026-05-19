package com.example.controller;

import com.example.common.api.ApiStatus;
import com.example.service.HealthCheckService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 健康检查控制器
 * 提供自定义的健康检查端点
 */
@RestController
@RequestMapping("/api/health")
public class HealthCheckController {

    @Autowired
    private HealthCheckService healthCheckService;

    /**
     * 完整健康检查
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = healthCheckService.performFullHealthCheck();
        boolean healthy = (Boolean) response.get("healthy");
        
        ApiStatus status = healthy ? ApiStatus.SUCCESS : ApiStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status.httpStatus()).body(response);
    }

    /**
     * 仅检查数据库
     */
    @GetMapping("/db")
    public ResponseEntity<Map<String, Object>> checkDatabase() {
        Map<String, Object> dbStatus = healthCheckService.checkDatabase();
        boolean healthy = (Boolean) dbStatus.get("healthy");
        
        ApiStatus status = healthy ? ApiStatus.SUCCESS : ApiStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status.httpStatus()).body(dbStatus);
    }

    /**
     * 仅检查 Redis
     */
    @GetMapping("/redis")
    public ResponseEntity<Map<String, Object>> checkRedis() {
        Map<String, Object> redisStatus = healthCheckService.checkRedis();
        boolean healthy = (Boolean) redisStatus.get("healthy");
        
        ApiStatus status = healthy ? ApiStatus.SUCCESS : ApiStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status.httpStatus()).body(redisStatus);
    }

    /**
     * 简单的存活检查（用于负载均衡器）
     */
    @GetMapping("/alive")
    public ResponseEntity<Map<String, String>> alive() {
        return ResponseEntity.ok(healthCheckService.checkAlive());
    }

    /**
     * 就绪检查（检查所有依赖服务）
     */
    @GetMapping("/ready")
    public ResponseEntity<Map<String, Object>> ready() {
        Map<String, Object> response = healthCheckService.checkReadiness();
        boolean ready = (Boolean) response.get("ready");
        
        ApiStatus status = ready ? ApiStatus.SUCCESS : ApiStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status.httpStatus()).body(response);
    }
}
