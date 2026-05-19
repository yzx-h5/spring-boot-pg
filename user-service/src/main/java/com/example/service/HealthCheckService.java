package com.example.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查服务
 * 负责检查数据库和 Redis 的连接状态
 */
@Service
public class HealthCheckService {

    private static final Logger logger = LoggerFactory.getLogger(HealthCheckService.class);

    private final DataSource dataSource;
    private final RedisConnectionFactory redisConnectionFactory;

    public HealthCheckService(DataSource dataSource, RedisConnectionFactory redisConnectionFactory) {
        this.dataSource = dataSource;
        this.redisConnectionFactory = redisConnectionFactory;
    }

    /**
     * 完整健康检查
     */
    public Map<String, Object> performFullHealthCheck() {
        Map<String, Object> response = new HashMap<>();
        Map<String, Object> checks = new HashMap<>();
        
        boolean allHealthy = true;

        // 检查数据库
        Map<String, Object> dbStatus = checkDatabase();
        checks.put("database", dbStatus);
        if (!(Boolean) dbStatus.get("healthy")) {
            allHealthy = false;
        }

        // 检查 Redis
        Map<String, Object> redisStatus = checkRedis();
        checks.put("redis", redisStatus);
        if (!(Boolean) redisStatus.get("healthy")) {
            allHealthy = false;
        }

        // 组装响应
        response.put("status", allHealthy ? "UP" : "DOWN");
        response.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        response.put("checks", checks);
        response.put("healthy", allHealthy);

        return response;
    }

    /**
     * 检查数据库连接
     */
    public Map<String, Object> checkDatabase() {
        Map<String, Object> status = new HashMap<>();
        long startTime = System.currentTimeMillis();
        
        try (Connection connection = dataSource.getConnection()) {
            boolean isValid = connection.isValid(2);
            long responseTime = System.currentTimeMillis() - startTime;
            
            if (isValid) {
                status.put("healthy", true);
                status.put("status", "UP");
                status.put("type", "PostgreSQL");
                status.put("responseTime", responseTime + "ms");
                status.put("message", "数据库连接正常");
                
                // 获取数据库信息
                var metaData = connection.getMetaData();
                status.put("version", metaData.getDatabaseProductVersion());
                status.put("url", maskSensitiveUrl(metaData.getURL()));
                
                logger.debug("✅ 数据库健康检查通过 ({}ms)", responseTime);
            } else {
                status.put("healthy", false);
                status.put("status", "DOWN");
                status.put("message", "数据库连接无效");
                logger.warn("⚠️ 数据库健康检查失败：连接无效");
            }
        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            status.put("healthy", false);
            status.put("status", "DOWN");
            status.put("responseTime", responseTime + "ms");
            status.put("error", e.getMessage());
            status.put("message", "数据库连接失败");
            logger.error("❌ 数据库健康检查异常: {}", e.getMessage());
        }
        
        return status;
    }

    /**
     * 检查 Redis 连接
     */
    public Map<String, Object> checkRedis() {
        Map<String, Object> status = new HashMap<>();
        long startTime = System.currentTimeMillis();
        
        try {
            var connection = redisConnectionFactory.getConnection();
            String pong = connection.ping();
            long responseTime = System.currentTimeMillis() - startTime;
            
            if ("PONG".equals(pong)) {
                status.put("healthy", true);
                status.put("status", "UP");
                status.put("type", "Redis");
                status.put("responseTime", responseTime + "ms");
                status.put("message", "Redis 连接正常");
                status.put("ping", pong);
                
                // 获取 Redis 信息
                try {
                    var properties = connection.serverCommands().info();
                    if (properties != null) {
                        status.put("version", properties.getProperty("redis_version"));
                        status.put("mode", properties.getProperty("redis_mode"));
                        status.put("connectedClients", properties.getProperty("connected_clients"));
                    }
                } catch (Exception e) {
                    logger.debug("无法获取 Redis 详细信息: {}", e.getMessage());
                }
                
                connection.close();
                logger.debug("✅ Redis 健康检查通过 ({}ms)", responseTime);
            } else {
                status.put("healthy", false);
                status.put("status", "DOWN");
                status.put("message", "Redis PING 响应异常");
                logger.warn("⚠️ Redis 健康检查失败：PING 响应异常");
            }
        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            status.put("healthy", false);
            status.put("status", "DOWN");
            status.put("responseTime", responseTime + "ms");
            status.put("error", e.getMessage());
            status.put("message", "Redis 连接失败");
            logger.error("❌ Redis 健康检查异常: {}", e.getMessage());
        }
        
        return status;
    }

    /**
     * 就绪检查（检查所有依赖服务）
     */
    public Map<String, Object> checkReadiness() {
        Map<String, Object> response = new HashMap<>();
        
        boolean dbHealthy = (Boolean) checkDatabase().get("healthy");
        boolean redisHealthy = (Boolean) checkRedis().get("healthy");
        boolean ready = dbHealthy && redisHealthy;

        response.put("ready", ready);
        response.put("database", dbHealthy ? "ready" : "not ready");
        response.put("redis", redisHealthy ? "ready" : "not ready");
        response.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        return response;
    }

    /**
     * 存活检查
     */
    public Map<String, String> checkAlive() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "alive");
        response.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        return response;
    }

    /**
     * 隐藏 URL 中的敏感信息
     */
    private String maskSensitiveUrl(String url) {
        if (url == null) return null;
        // 隐藏密码部分
        return url.replaceAll("(password=)[^&]+", "$1***");
    }
}
