package com.learning.platform.common;

import com.learning.platform.service.SystemMonitoringService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 请求日志拦截器
 * 记录所有HTTP请求的详细信息和性能指标
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RequestLoggingInterceptor implements HandlerInterceptor {

    private final SystemMonitoringService monitoringService;
    
    private static final String START_TIME_ATTRIBUTE = "startTime";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 记录请求开始时间
        request.setAttribute(START_TIME_ATTRIBUTE, System.currentTimeMillis());
        
        // 记录请求信息
        log.debug("收到请求: {} {} from {}", 
            request.getMethod(), 
            request.getRequestURI(), 
            getClientIp(request));
        
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, 
                                Object handler, Exception ex) {
        // 计算请求处理时间
        Long startTime = (Long) request.getAttribute(START_TIME_ATTRIBUTE);
        if (startTime != null) {
            long duration = System.currentTimeMillis() - startTime;
            
            String endpoint = request.getMethod() + " " + request.getRequestURI();
            boolean success = response.getStatus() < 400;
            
            // 记录到监控服务
            monitoringService.recordRequest(endpoint, duration, success);
            
            // 记录日志
            if (success) {
                log.info("请求完成: {} - 状态: {} - 耗时: {} ms", 
                    endpoint, response.getStatus(), duration);
            } else {
                log.warn("请求失败: {} - 状态: {} - 耗时: {} ms", 
                    endpoint, response.getStatus(), duration);
                
                // 记录错误
                monitoringService.recordError("HTTP_" + response.getStatus());
            }
            
            // 记录异常
            if (ex != null) {
                log.error("请求异常: {} - 异常: {}", endpoint, ex.getMessage());
                monitoringService.recordError(ex.getClass().getSimpleName());
            }
        }
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
