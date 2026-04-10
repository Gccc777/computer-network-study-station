package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 模块进度
 * Module Progress
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModuleProgress {
    /**
     * 模块名称
     */
    private String moduleName;
    
    /**
     * 完成度（0-100）
     */
    private Double completionPercentage;
    
    /**
     * 已完成的章节数
     */
    private Integer completedChapters;
    
    /**
     * 总章节数
     */
    private Integer totalChapters;
    
    /**
     * 平均得分
     */
    private Double averageScore;
    
    /**
     * 学习时长（小时）
     */
    private Double timeSpent;
}
