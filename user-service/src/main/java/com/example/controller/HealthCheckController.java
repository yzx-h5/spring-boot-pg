package com.example.controller;

import com.example.common.api.ApiResponse;
import com.example.common.api.ApiStatus;
import com.example.service.HealthCheckService;
import jakarta.servlet.http.HttpServletRequest;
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

    private final HealthCheckService healthCheckService;

    public HealthCheckController(HealthCheckService healthCheckService) {
        this.healthCheckService = healthCheckService;
    }

    /**
     * 完整健康检查
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> healthCheck(HttpServletRequest request) {
        Map<String, Object> response = healthCheckService.performFullHealthCheck();
        boolean healthy = (Boolean) response.get("healthy");
        
        ApiStatus status = healthy ? ApiStatus.SUCCESS : ApiStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status.httpStatus())
                .body(ApiResponse.of(status, status.defaultMessage(), response, request.getRequestURI()));
    }

    /**
     * 仅检查数据库
     */
    @GetMapping("/db")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkDatabase(HttpServletRequest request) {
        Map<String, Object> dbStatus = healthCheckService.checkDatabase();
        boolean healthy = (Boolean) dbStatus.get("healthy");
        
        ApiStatus status = healthy ? ApiStatus.SUCCESS : ApiStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status.httpStatus())
                .body(ApiResponse.of(status, status.defaultMessage(), dbStatus, request.getRequestURI()));
    }

    /**
     * 仅检查 Redis
     */
    @GetMapping("/redis")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkRedis(HttpServletRequest request) {
        Map<String, Object> redisStatus = healthCheckService.checkRedis();
        boolean healthy = (Boolean) redisStatus.get("healthy");
        
        ApiStatus status = healthy ? ApiStatus.SUCCESS : ApiStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status.httpStatus())
                .body(ApiResponse.of(status, status.defaultMessage(), redisStatus, request.getRequestURI()));
    }

    /**
     * 简单的存活检查（用于负载均衡器）
     */
    @GetMapping("/alive")
    public ResponseEntity<ApiResponse<Map<String, String>>> alive(HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success("存活检查通过", healthCheckService.checkAlive(), request.getRequestURI()));
    }

    /**
     * 就绪检查（检查所有依赖服务）
     */
    @GetMapping("/ready")
    public ResponseEntity<ApiResponse<Map<String, Object>>> ready(HttpServletRequest request) {
        Map<String, Object> response = healthCheckService.checkReadiness();
        boolean ready = (Boolean) response.get("ready");
        
        ApiStatus status = ready ? ApiStatus.SUCCESS : ApiStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status.httpStatus())
                .body(ApiResponse.of(status, status.defaultMessage(), response, request.getRequestURI()));
    }
}
