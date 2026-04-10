package com.learning.platform.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.ThreadMXBean;
import java.util.HashMap;
import java.util.Map;

/**
 * 性能监控服务
 * 监控系统性能指标并记录日志
 */
@Slf4j
@Service
public class PerformanceMonitoringService {

    private final CacheManager cacheManager;
    private final MemoryMXBean memoryMXBean;
    private final ThreadMXBean threadMXBean;

    public PerformanceMonitoringService(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
        this.memoryMXBean = ManagementFactory.getMemoryMXBean();
        this.threadMXBean = ManagementFactory.getThreadMXBean();
    }

    /**
     * 定期监控系统性能（每5分钟）
     */
    @Scheduled(fixedRate = 300000) // 5分钟
    public void monitorPerformance() {
        Map<String, Object> metrics = collectMetrics();
        logMetrics(metrics);
        
        // 检查是否需要告警
        checkThresholds(metrics);
    }

    /**
     * 收集性能指标
     */
    public Map<String, Object> collectMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        
        // 内存使用情况
        long heapMemoryUsed = memoryMXBean.getHeapMemoryUsage().getUsed();
        long heapMemoryMax = memoryMXBean.getHeapMemoryUsage().getMax();
        double heapMemoryUsagePercent = (double) heapMemoryUsed / heapMemoryMax * 100;
        
        metrics.put("heapMemoryUsed", heapMemoryUsed / (1024 * 1024)); // MB
        metrics.put("heapMemoryMax", heapMemoryMax / (1024 * 1024)); // MB
        metrics.put("heapMemoryUsagePercent", heapMemoryUsagePercent);
        
        // 线程信息
        int threadCount = threadMXBean.getThreadCount();
        int peakThreadCount = threadMXBean.getPeakThreadCount();
        
        metrics.put("threadCount", threadCount);
        metrics.put("peakThreadCount", peakThreadCount);
        
        // 缓存统计
        Map<String, Object> cacheStats = collectCacheStatistics();
        metrics.put("cacheStats", cacheStats);
        
        return metrics;
    }

    /**
     * 收集缓存统计信息
     */
    private Map<String, Object> collectCacheStatistics() {
        Map<String, Object> cacheStats = new HashMap<>();
        
        cacheManager.getCacheNames().forEach(cacheName -> {
            var cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                // 这里可以添加更详细的缓存统计
                cacheStats.put(cacheName, "active");
            }
        });
        
        return cacheStats;
    }

    /**
     * 记录性能指标日志
     */
    private void logMetrics(Map<String, Object> metrics) {
        log.info("=== 性能监控报告 ===");
        log.info("堆内存使用: {} MB / {} MB ({} %)",
            metrics.get("heapMemoryUsed"),
            metrics.get("heapMemoryMax"),
            String.format("%.2f", metrics.get("heapMemoryUsagePercent")));
        log.info("线程数: {} (峰值: {})",
            metrics.get("threadCount"),
            metrics.get("peakThreadCount"));
        log.info("活跃缓存数: {}", 
            ((Map<?, ?>) metrics.get("cacheStats")).size());
        log.info("==================");
    }

    /**
     * 检查性能阈值并告警
     */
    private void checkThresholds(Map<String, Object> metrics) {
        double heapUsagePercent = (double) metrics.get("heapMemoryUsagePercent");
        int threadCount = (int) metrics.get("threadCount");
        
        // 内存使用超过80%告警
        if (heapUsagePercent > 80) {
            log.warn("⚠️ 内存使用率过高: {}%", String.format("%.2f", heapUsagePercent));
        }
        
        // 线程数超过100告警
        if (threadCount > 100) {
            log.warn("⚠️ 线程数过多: {}", threadCount);
        }
    }

    /**
     * 获取缓存命中率统计
     */
    public Map<String, Double> getCacheHitRates() {
        Map<String, Double> hitRates = new HashMap<>();
        
        // 这里需要根据实际的缓存实现来获取命中率
        // Spring Cache本身不提供命中率统计，需要使用具体的缓存实现（如Caffeine）
        
        cacheManager.getCacheNames().forEach(cacheName -> {
            // 占位符，实际需要根据缓存实现获取
            hitRates.put(cacheName, 0.0);
        });
        
        return hitRates;
    }

    /**
     * 获取系统健康状态
     */
    public Map<String, Object> getHealthStatus() {
        Map<String, Object> health = new HashMap<>();
        Map<String, Object> metrics = collectMetrics();
        
        double heapUsagePercent = (double) metrics.get("heapMemoryUsagePercent");
        int threadCount = (int) metrics.get("threadCount");
        
        // 判断系统健康状态
        String status;
        if (heapUsagePercent > 90 || threadCount > 150) {
            status = "CRITICAL";
        } else if (heapUsagePercent > 80 || threadCount > 100) {
            status = "WARNING";
        } else {
            status = "HEALTHY";
        }
        
        health.put("status", status);
        health.put("metrics", metrics);
        health.put("timestamp", System.currentTimeMillis());
        
        return health;
    }
}
