package com.learning.platform.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 系统监控服务
 * 监控系统运行状态、错误率、响应时间等指标
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SystemMonitoringService {

    // 错误计数器
    private final Map<String, AtomicInteger> errorCounters = new ConcurrentHashMap<>();
    
    // 请求计数器
    private final AtomicLong totalRequests = new AtomicLong(0);
    private final AtomicLong failedRequests = new AtomicLong(0);
    
    // 响应时间统计
    private final Map<String, List<Long>> responseTimesMap = new ConcurrentHashMap<>();
    
    // 告警阈值
    private static final int ERROR_THRESHOLD = 10; // 5分钟内错误次数阈值
    private static final double ERROR_RATE_THRESHOLD = 0.05; // 错误率阈值 5%
    private static final long SLOW_REQUEST_THRESHOLD = 3000; // 慢请求阈值 3秒

    /**
     * 记录请求
     */
    public void recordRequest(String endpoint, long responseTime, boolean success) {
        totalRequests.incrementAndGet();
        
        if (!success) {
            failedRequests.incrementAndGet();
        }
        
        // 记录响应时间
        responseTimesMap.computeIfAbsent(endpoint, k -> new ArrayList<>()).add(responseTime);
        
        // 检查慢请求
        if (responseTime > SLOW_REQUEST_THRESHOLD) {
            log.warn("⚠️ 慢请求检测: {} 耗时 {} ms", endpoint, responseTime);
        }
    }

    /**
     * 记录错误
     */
    public void recordError(String errorType) {
        errorCounters.computeIfAbsent(errorType, k -> new AtomicInteger(0)).incrementAndGet();
        
        // 检查错误阈值
        int errorCount = errorCounters.get(errorType).get();
        if (errorCount >= ERROR_THRESHOLD) {
            triggerAlert("错误频率过高", 
                String.format("错误类型 %s 在5分钟内发生了 %d 次", errorType, errorCount));
        }
    }

    /**
     * 定期监控系统状态（每5分钟）
     */
    @Scheduled(fixedRate = 300000) // 5分钟
    public void monitorSystemHealth() {
        log.info("=== 系统健康检查 ===");
        
        // 计算错误率
        long total = totalRequests.get();
        long failed = failedRequests.get();
        double errorRate = total > 0 ? (double) failed / total : 0;
        
        log.info("总请求数: {}", total);
        log.info("失败请求数: {}", failed);
        log.info("错误率: {}%", String.format("%.2f", errorRate * 100));
        
        // 检查错误率
        if (errorRate > ERROR_RATE_THRESHOLD) {
            triggerAlert("错误率过高", 
                String.format("当前错误率 %.2f%% 超过阈值 %.2f%%", 
                    errorRate * 100, ERROR_RATE_THRESHOLD * 100));
        }
        
        // 报告响应时间统计
        reportResponseTimeStats();
        
        // 报告错误统计
        reportErrorStats();
        
        // 重置计数器
        resetCounters();
        
        log.info("==================");
    }

    /**
     * 报告响应时间统计
     */
    private void reportResponseTimeStats() {
        log.info("--- 响应时间统计 ---");
        
        responseTimesMap.forEach((endpoint, times) -> {
            if (!times.isEmpty()) {
                long avg = times.stream().mapToLong(Long::longValue).sum() / times.size();
                long max = times.stream().mapToLong(Long::longValue).max().orElse(0);
                long min = times.stream().mapToLong(Long::longValue).min().orElse(0);
                
                log.info("端点: {} - 平均: {} ms, 最大: {} ms, 最小: {} ms, 请求数: {}",
                    endpoint, avg, max, min, times.size());
                
                // 检查平均响应时间
                if (avg > SLOW_REQUEST_THRESHOLD) {
                    log.warn("⚠️ 端点 {} 平均响应时间过长: {} ms", endpoint, avg);
                }
            }
        });
    }

    /**
     * 报告错误统计
     */
    private void reportErrorStats() {
        if (!errorCounters.isEmpty()) {
            log.info("--- 错误统计 ---");
            errorCounters.forEach((errorType, count) -> {
                log.info("错误类型: {} - 次数: {}", errorType, count.get());
            });
        }
    }

    /**
     * 重置计数器
     */
    private void resetCounters() {
        errorCounters.clear();
        responseTimesMap.clear();
        // 注意：不重置总请求数和失败请求数，这些是累计值
    }

    /**
     * 触发告警
     */
    private void triggerAlert(String alertType, String message) {
        log.error("🚨 系统告警 - {}: {}", alertType, message);
        log.error("告警时间: {}", LocalDateTime.now());
        
        // 这里可以集成邮件、短信、钉钉等告警通知
        // 例如：emailService.sendAlert(alertType, message);
        //      dingTalkService.sendAlert(alertType, message);
    }

    /**
     * 获取系统监控报告
     */
    public Map<String, Object> getMonitoringReport() {
        Map<String, Object> report = new HashMap<>();
        
        // 请求统计
        Map<String, Object> requestStats = new HashMap<>();
        requestStats.put("totalRequests", totalRequests.get());
        requestStats.put("failedRequests", failedRequests.get());
        requestStats.put("errorRate", totalRequests.get() > 0 
            ? (double) failedRequests.get() / totalRequests.get() : 0);
        report.put("requestStats", requestStats);
        
        // 响应时间统计
        Map<String, Map<String, Object>> responseTimeStats = new HashMap<>();
        responseTimesMap.forEach((endpoint, times) -> {
            if (!times.isEmpty()) {
                Map<String, Object> stats = new HashMap<>();
                stats.put("average", times.stream().mapToLong(Long::longValue).sum() / times.size());
                stats.put("max", times.stream().mapToLong(Long::longValue).max().orElse(0));
                stats.put("min", times.stream().mapToLong(Long::longValue).min().orElse(0));
                stats.put("count", times.size());
                responseTimeStats.put(endpoint, stats);
            }
        });
        report.put("responseTimeStats", responseTimeStats);
        
        // 错误统计
        Map<String, Integer> errorStats = new HashMap<>();
        errorCounters.forEach((errorType, count) -> {
            errorStats.put(errorType, count.get());
        });
        report.put("errorStats", errorStats);
        
        report.put("timestamp", LocalDateTime.now());
        
        return report;
    }

    /**
     * 检查系统健康状态
     */
    public boolean isSystemHealthy() {
        long total = totalRequests.get();
        long failed = failedRequests.get();
        double errorRate = total > 0 ? (double) failed / total : 0;
        
        return errorRate <= ERROR_RATE_THRESHOLD;
    }

    /**
     * 获取错误率
     */
    public double getErrorRate() {
        long total = totalRequests.get();
        long failed = failedRequests.get();
        return total > 0 ? (double) failed / total : 0;
    }

    /**
     * 获取总请求数
     */
    public long getTotalRequests() {
        return totalRequests.get();
    }

    /**
     * 获取失败请求数
     */
    public long getFailedRequests() {
        return failedRequests.get();
    }
}
