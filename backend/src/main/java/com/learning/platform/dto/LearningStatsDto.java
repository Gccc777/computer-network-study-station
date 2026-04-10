package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 学习统计DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LearningStatsDto {
    
    /**
     * 学习课程总数
     */
    private Integer totalCourses;
    
    /**
     * 已完成章节数
     */
    private Integer completedChapters;
    
    /**
     * 总学习时长(秒)
     */
    private Integer totalLearningTime;
    
    /**
     * 平均分数
     */
    private Double averageScore;
}
