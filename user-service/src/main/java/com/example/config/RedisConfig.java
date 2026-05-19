package com.example.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    private static final Logger logger = LoggerFactory.getLogger(RedisConfig.class);

    private final RedisConnectionFactory redisConnectionFactory;

    public RedisConfig(RedisConnectionFactory redisConnectionFactory) {
        this.redisConnectionFactory = redisConnectionFactory;
    }

    /**
     * 配置 RedisTemplate
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        StringRedisSerializer stringRedisSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringRedisSerializer);
        template.setHashKeySerializer(stringRedisSerializer);
        GenericJackson2JsonRedisSerializer jsonRedisSerializer = new GenericJackson2JsonRedisSerializer();
        template.setValueSerializer(jsonRedisSerializer);
        template.setHashValueSerializer(jsonRedisSerializer);

        template.afterPropertiesSet();
        return template;
    }

    /**
     * 应用启动时检查 Redis 连接状态
     */
    @Bean
    public CommandLineRunner checkRedisConnection() {
        return args -> {
            try {
                var connection = redisConnectionFactory.getConnection();
                String pong = connection.ping();
                logger.info("✅ Redis 连接成功！");
                logger.info("📡 PING 响应: {}", pong);
                logger.info("🔗 连接工厂类型: {}", redisConnectionFactory.getClass().getSimpleName());
                try {
                    var properties = connection.serverCommands().info();
                    if (properties != null && properties.getProperty("redis_version") != null) {
                        logger.info("🔧 Redis 版本: {}", properties.getProperty("redis_version"));
                        logger.info("💾 已使用内存: {}", properties.getProperty("used_memory_human"));
                        logger.info("👥 已连接客户端数: {}", properties.getProperty("connected_clients"));
                    }
                } catch (Exception e) {
                    logger.debug("获取 Redis 详细信息失败，可能是权限问题: {}", e.getMessage());
                }
                connection.close();
                
            } catch (Exception e) {
                logger.error("Redis 连接失败！请检查配置和 Redis 服务是否正常运行", e.getMessage());
            }
        };
    }
}
