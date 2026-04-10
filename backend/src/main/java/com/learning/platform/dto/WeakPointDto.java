package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 薄弱点数据传输对象
 * Weak Point Data Transfer Object
 * 
 * 用于表示用户学习中的薄弱知识点
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeakPointDto {
    
    /**
     * 资源ID（知识点ID、章节ID等）
     */
    private String resourceId;
    
    /**
     * 资源类型
     */
    private String resourceType;
    
    /**
     * 资源标题
     */
    private String title;
    
    /**
     * 失败次数
     */
    private Integer failureCount;
    
    /**
     * 失败率（0-1）
     */
    private Double failureRate;
    
    /**
     * 平均得分
     */
    private Double averageScore;
    
    /**
     * 学习进度（0-100）
     */
    private Integer progress;
    
    /**
     * 严重程度（HIGH, MEDIUM, LOW）
     */
    private String severity;
    
    /**
     * 最后失败时间
     */
    private LocalDateTime lastFailureTime;
    
    /**
     * 最后访问时间
     */
    private LocalDateTime lastAccessTime;
    
    /**
     * 原因描述
     */
    private String reason;
    
    /**
     * 建议
     */
    private String suggestion;
}
