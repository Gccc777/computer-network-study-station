package com.learning.platform.controller;

import com.learning.platform.common.ApiResponse;
import com.learning.platform.service.PerformanceMonitoringService;
import com.learning.platform.service.SystemMonitoringService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查和监控控制器
 */
@RestController
@RequestMapping("/health")
@Tag(name = "Health", description = "健康检查和监控接口")
@RequiredArgsConstructor
public class HealthController {

    private final SystemMonitoringService systemMonitoringService;
    private final PerformanceMonitoringService performanceMonitoringService;

    @GetMapping
    @Operation(summary = "基础健康检查", description = "检查服务是否正常运行")
    public ApiResponse<Map<String, Object>> health() {
        Map<String, Object> healthInfo = new HashMap<>();
        healthInfo.put("status", "UP");
        healthInfo.put("service", "Network Security Learning Platform");
        healthInfo.put("version", "1.0.0");
        healthInfo.put("timestamp", LocalDateTime.now());
        return ApiResponse.success(healthInfo);
    }

    @GetMapping("/detailed")
    @Operation(summary = "详细健康检查", description = "获取详细的系统健康状态")
    public ApiResponse<Map<String, Object>> detailedHealth() {
        Map<String, Object> health = performanceMonitoringService.getHealthStatus();
        health.put("systemHealthy", systemMonitoringService.isSystemHealthy());
        health.put("errorRate", systemMonitoringService.getErrorRate());
        return ApiResponse.success(health);
    }

    @GetMapping("/metrics")
    @Operation(summary = "性能指标", description = "获取系统性能指标")
    public ApiResponse<Map<String, Object>> metrics() {
        Map<String, Object> metrics = performanceMonitoringService.collectMetrics();
        return ApiResponse.success(metrics);
    }

    @GetMapping("/monitoring")
    @Operation(summary = "监控报告", description = "获取系统监控报告")
    public ApiResponse<Map<String, Object>> monitoring() {
        Map<String, Object> report = systemMonitoringService.getMonitoringReport();
        return ApiResponse.success(report);
    }

    @GetMapping("/stats")
    @Operation(summary = "统计信息", description = "获取请求统计信息")
    public ApiResponse<Map<String, Object>> stats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRequests", systemMonitoringService.getTotalRequests());
        stats.put("failedRequests", systemMonitoringService.getFailedRequests());
        stats.put("errorRate", systemMonitoringService.getErrorRate());
        stats.put("timestamp", LocalDateTime.now());
        return ApiResponse.success(stats);
    }
}

