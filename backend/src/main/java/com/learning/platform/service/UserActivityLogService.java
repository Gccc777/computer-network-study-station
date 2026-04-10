package com.learning.platform.service;

import com.learning.platform.entity.UserActivityLog;
import com.learning.platform.enums.ActivityType;
import com.learning.platform.repository.UserActivityLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户行为日志服务
 * 验证: 需求 1.5
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserActivityLogService {

    private final UserActivityLogRepository activityLogRepository;

    /**
     * 记录用户活动（异步）
     */
    @Async
    @Transactional
    public void logActivity(String userId, String username, ActivityType activityType,
                           String description, HttpServletRequest request) {
        try {
            UserActivityLog activityLog = UserActivityLog.builder()
                    .userId(userId)
                    .username(username)
                    .activityType(activityType)
                    .description(description)
                    .ipAddress(getClientIpAddress(request))
                    .userAgent(request != null ? request.getHeader("User-Agent") : null)
                    .requestPath(request != null ? request.getRequestURI() : null)
                    .requestMethod(request != null ? request.getMethod() : null)
                    .build();

            activityLogRepository.save(activityLog);
            log.debug("Activity logged: {} - {} - {}", userId, activityType, description);
        } catch (Exception e) {
            log.error("Failed to log activity: {}", e.getMessage());
        }
    }

    /**
     * 记录用户活动（带资源信息）
     */
    @Async
    @Transactional
    public void logActivity(String userId, String username, ActivityType activityType,
                           String resourceType, String resourceId, String description,
                           HttpServletRequest request) {
        try {
            UserActivityLog activityLog = UserActivityLog.builder()
                    .userId(userId)
                    .username(username)
                    .activityType(activityType)
                    .resourceType(resourceType)
                    .resourceId(resourceId)
                    .description(description)
                    .ipAddress(getClientIpAddress(request))
                    .userAgent(request != null ? request.getHeader("User-Agent") : null)
                    .requestPath(request != null ? request.getRequestURI() : null)
                    .requestMethod(request != null ? request.getMethod() : null)
                    .build();

            activityLogRepository.save(activityLog);
            log.debug("Activity logged: {} - {} - {} - {}", userId, activityType, resourceType, resourceId);
        } catch (Exception e) {
            log.error("Failed to log activity: {}", e.getMessage());
        }
    }

    /**
     * 记录数据变更（用于审计）
     */
    @Async
    @Transactional
    public void logDataChange(String userId, String username, ActivityType activityType,
                             String resourceType, String resourceId,
                             String oldValue, String newValue, HttpServletRequest request) {
        try {
            UserActivityLog activityLog = UserActivityLog.builder()
                    .userId(userId)
                    .username(username)
                    .activityType(activityType)
                    .resourceType(resourceType)
                    .resourceId(resourceId)
                    .oldValue(oldValue)
                    .newValue(newValue)
                    .description("Data changed from [" + oldValue + "] to [" + newValue + "]")
                    .ipAddress(getClientIpAddress(request))
                    .userAgent(request != null ? request.getHeader("User-Agent") : null)
                    .requestPath(request != null ? request.getRequestURI() : null)
                    .requestMethod(request != null ? request.getMethod() : null)
                    .build();

            activityLogRepository.save(activityLog);
            log.debug("Data change logged: {} - {} - {}", userId, resourceType, resourceId);
        } catch (Exception e) {
            log.error("Failed to log data change: {}", e.getMessage());
        }
    }

    /**
     * 获取用户活动日志
     */
    public Page<UserActivityLog> getUserActivityLogs(String userId, Pageable pageable) {
        return activityLogRepository.findByUserId(userId, pageable);
    }

    /**
     * 获取用户特定类型的活动日志
     */
    public Page<UserActivityLog> getUserActivityLogsByType(String userId, ActivityType activityType, Pageable pageable) {
        return activityLogRepository.findByUserIdAndActivityType(userId, activityType, pageable);
    }

    /**
     * 获取时间范围内的活动日志
     */
    public Page<UserActivityLog> getActivityLogsByTimeRange(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable) {
        return activityLogRepository.findByTimeRange(startTime, endTime, pageable);
    }

    /**
     * 获取用户在时间范围内的活动日志
     */
    public List<UserActivityLog> getUserActivityLogsByTimeRange(String userId, LocalDateTime startTime, LocalDateTime endTime) {
        return activityLogRepository.findByUserIdAndTimeRange(userId, startTime, endTime);
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}
