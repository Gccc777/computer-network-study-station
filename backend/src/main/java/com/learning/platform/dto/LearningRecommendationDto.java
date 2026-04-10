package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 学习建议数据传输对象
 * Learning Recommendation Data Transfer Object
 * 
 * 用于表示个性化学习建议
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LearningRecommendationDto {
    
    /**
     * 建议ID
     */
    private String id;
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 建议类型
     * WEAK_POINT_REINFORCEMENT: 薄弱点补强
     * CONTINUE_LEARNING: 继续学习
     * NEXT_TOPIC: 下一个主题
     * PRACTICE_SUGGESTION: 练习建议
     * THEORY_SUGGESTION: 理论学习建议
     * BALANCED_LEARNING: 平衡学习建议
     */
    private String type;
    
    /**
     * 优先级（0-100，数值越大优先级越高）
     */
    private Integer priority;
    
    /**
     * 资源ID
     */
    private String resourceId;
    
    /**
     * 资源类型
     */
    private String resourceType;
    
    /**
     * 建议标题
     */
    private String title;
    
    /**
     * 建议描述
     */
    private String description;
    
    /**
     * 建议原因
     */
    private String reason;
    
    /**
     * 当前进度（如果适用）
     */
    private Integer currentProgress;
    
    /**
     * 预计学习时间（分钟）
     */
    private Integer estimatedTime;
    
    /**
     * 难度级别
     */
    private String difficultyLevel;
    
    /**
     * 是否已完成
     */
    private Boolean completed;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 过期时间
     */
    private LocalDateTime expiresAt;
}
