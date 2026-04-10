package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 成就数据传输对象
 * Achievement Data Transfer Object
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AchievementDto {
    
    private String id;
    private String userId;
    private String badgeId;
    private String name;
    private String description;
    private String achievementType;
    private String achievementLevel;
    private Integer currentProgress;
    private Integer targetProgress;
    private Boolean unlocked;
    private LocalDateTime unlockedAt;
    private Integer rewardPoints;
    private String iconUrl;
    private Boolean visible;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    /**
     * 完成百分比
     */
    private Double completionPercentage;
}
