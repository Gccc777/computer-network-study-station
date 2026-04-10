package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 学习分析数据传输对象
 * Learning Analysis Data Transfer Object
 * 
 * 用于返回用户学习数据的分析结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LearningAnalysisDto {
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 总学习时长（小时）
     */
    private Double totalLearningHours;
    
    /**
     * 平均完成度（0-100）
     */
    private Double averageCompletion;
    
    /**
     * 活跃度分数（0-100）
     */
    private Double activityLevel;
    
    /**
     * 学习模式
     */
    private String learningPattern;
    
    /**
     * 行为分布（资源类型 -> 行为数量）
     */
    private Map<String, Long> behaviorDistribution;
    
    /**
     * 各资源类型的平均得分
     */
    private Map<String, Double> averageScores;
    
    /**
     * 失败行为数量
     */
    private Integer failedBehaviorCount;
}
