package com.example.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;

/**
 * 自定义健康检查指示器
 * 提供应用整体健康状态的详细信息
 */
@Component("custom")
public class CustomHealthIndicator implements HealthIndicator {

    private static final Logger logger = LoggerFactory.getLogger(CustomHealthIndicator.class);

    private final DataSource dataSource;
    private final RedisConnectionFactory redisConnectionFactory;

    public CustomHealthIndicator(DataSource dataSource, RedisConnectionFactory redisConnectionFactory) {
        this.dataSource = dataSource;
        this.redisConnectionFactory = redisConnectionFactory;
    }

    @Override
    public Health health() {
        try {
            // 检查数据库连接
            boolean dbHealthy = checkDatabaseHealth();
            
            // 检查 Redis 连接
            boolean redisHealthy = checkRedisHealth();

            if (dbHealthy && redisHealthy) {
                return Health.up()
                        .withDetail("database", "PostgreSQL 连接正常")
                        .withDetail("redis", "Redis 连接正常")
                        .withDetail("status", "所有服务运行正常")
                        .build();
            } else {
                Health.Builder builder = Health.down();
                if (!dbHealthy) {
                    builder.withDetail("database", "PostgreSQL 连接失败");
                }
                if (!redisHealthy) {
                    builder.withDetail("redis", "Redis 连接失败");
                }
                return builder.build();
            }
        } catch (Exception e) {
            logger.error("健康检查失败: {}", e.getMessage());
            return Health.down()
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }

    private boolean checkDatabaseHealth() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.isValid(2); // 2秒超时
        } catch (Exception e) {
            logger.error("数据库健康检查失败: {}", e.getMessage());
            return false;
        }
    }

    private boolean checkRedisHealth() {
        try {
            var connection = redisConnectionFactory.getConnection();
            String pong = connection.ping();
            connection.close();
            return "PONG".equals(pong);
        } catch (Exception e) {
            logger.error("Redis 健康检查失败: {}", e.getMessage());
            return false;
        }
    }
}
