package com.learning.platform.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * API限流配置
 * 使用令牌桶算法实现接口限流
 */
@Slf4j
@Configuration
@EnableCaching
public class RateLimitConfig {

    /**
     * 存储每个用户的令牌桶
     */
    private final Map<String, Bucket> cache = new ConcurrentHashMap<>();

    /**
     * 为用户创建或获取令牌桶
     * 默认配置：每分钟100个请求
     */
    public Bucket resolveBucket(String key) {
        return cache.computeIfAbsent(key, k -> createNewBucket());
    }

    /**
     * 创建新的令牌桶
     * 容量：100个令牌
     * 补充速率：每分钟100个令牌
     */
    private Bucket createNewBucket() {
        Bandwidth limit = Bandwidth.classic(100, Refill.intervally(100, Duration.ofMinutes(1)));
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    /**
     * 为AI评测创建专用令牌桶
     * 容量：10个令牌
     * 补充速率：每分钟10个令牌（AI调用较慢）
     */
    public Bucket resolveAIBucket(String key) {
        return cache.computeIfAbsent("ai:" + key, k -> createAIBucket());
    }

    private Bucket createAIBucket() {
        Bandwidth limit = Bandwidth.classic(10, Refill.intervally(10, Duration.ofMinutes(1)));
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
}
