package com.learning.platform.dto;

import com.learning.platform.enums.ActivityType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 学习行为数据传输对象
 * Learning Behavior Data Transfer Object
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LearningBehaviorDto {
    
    private String id;
    private String userId;
    private String sessionId;
    private ActivityType actionType;
    private String resourceType;
    private String resourceId;
    private LocalDateTime timestamp;
    private Integer durationSeconds;
    private Integer completionPercentage;
    private Double score;
    private Boolean isSuccess;
    private String metadata;
    private String deviceType;
    private String ipAddress;
    private LocalDateTime createdAt;
}
