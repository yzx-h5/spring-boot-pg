package com.example.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RedisService {

    private static final Logger logger = LoggerFactory.getLogger(RedisService.class);

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 设置键值对
     */
    public void set(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
            logger.info("Redis SET 成功: {} = {}", key, value);
        } catch (Exception e) {
            logger.error("Redis SET 失败: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * 设置键值对（带过期时间）
     */
    public void setWithExpire(String key, Object value, long seconds) {
        try {
            redisTemplate.opsForValue().set(key, value, Duration.ofSeconds(seconds));
            logger.info("Redis SET 成功（{}秒后过期）: {} = {}", seconds, key, value);
        } catch (Exception e) {
            logger.error("Redis SET 失败: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * 获取值
     */
    public Object get(String key) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            logger.info("Redis GET: {} = {}", key, value);
            return value;
        } catch (Exception e) {
            logger.error("Redis GET 失败: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * 删除键
     */
    public boolean delete(String key) {
        try {
            Boolean result = redisTemplate.delete(key);
            logger.info("Redis DELETE: {} = {}", key, result);
            return result != null && result;
        } catch (Exception e) {
            logger.error("Redis DELETE 失败: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * 检查键是否存在
     */
    public boolean exists(String key) {
        try {
            Boolean result = redisTemplate.hasKey(key);
            logger.info("Redis EXISTS: {} = {}", key, result);
            return result != null && result;
        } catch (Exception e) {
            logger.error("Redis EXISTS 失败: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * 测试 Redis 连接
     */
    public String ping() {
        try {
            set("ping_test", "pong");
            Object value = get("ping_test");
            delete("ping_test");
            logger.info("Redis PING 测试成功");
            return value != null ? value.toString() : "null";
        } catch (Exception e) {
            logger.error("Redis PING 测试失败: {}", e.getMessage());
            throw e;
        }
    }
}

