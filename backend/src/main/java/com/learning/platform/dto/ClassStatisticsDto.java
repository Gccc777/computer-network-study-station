package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 班级统计数据传输对象
 * Class Statistics Data Transfer Object
 * 
 * 用于传输班级整体学习数据统计信息
 * Used to transfer class-wide learning statistics
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassStatisticsDto {
    
    /**
     * 班级ID
     */
    private String classId;
    
    /**
     * 班级名称
     */
    private String className;
    
    /**
     * 学生总数
     */
    private Integer totalStudents;
    
    /**
     * 活跃学生数
     */
    private Integer activeStudents;
    
    /**
     * 平均学习进度（0-100）
     */
    private Double averageProgress;
    
    /**
     * 平均学习时长（小时）
     */
    private Double averageLearningHours;
    
    /**
     * 平均测验得分
     */
    private Double averageQuizScore;
    
    /**
     * 平均实验得分
     */
    private Double averageExperimentScore;
    
    /**
     * 完成率（完成学生数/总学生数）
     */
    private Double completionRate;
    
    /**
     * 知识点掌握度分布
     * Map<知识点ID, 掌握度百分比>
     */
    private Map<String, Double> knowledgePointMastery;
    
    /**
     * 学习进度分布
     * Map<进度区间, 学生数量>
     * 例如: {"0-20": 5, "20-40": 10, "40-60": 15, "60-80": 20, "80-100": 10}
     */
    private Map<String, Integer> progressDistribution;
    
    /**
     * 问题学生列表
     */
    private List<StudentIssueDto> problematicStudents;
    
    /**
     * 优秀学生列表
     */
    private List<StudentPerformanceDto> topPerformers;
    
    /**
     * 统计时间范围
     */
    private String timeRange;
}
