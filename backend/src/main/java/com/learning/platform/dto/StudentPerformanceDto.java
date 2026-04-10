package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 学生表现数据传输对象
 * Student Performance Data Transfer Object
 * 
 * 用于展示学生的学习表现和成绩
 * Used to display student learning performance and achievements
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentPerformanceDto {
    
    /**
     * 学生ID
     */
    private String studentId;
    
    /**
     * 学生姓名
     */
    private String studentName;
    
    /**
     * 学号
     */
    private String studentNumber;
    
    /**
     * 学习进度（0-100）
     */
    private Integer progress;
    
    /**
     * 平均得分
     */
    private Double averageScore;
    
    /**
     * 学习时长（小时）
     */
    private Double learningHours;
    
    /**
     * 完成的章节数
     */
    private Integer completedChapters;
    
    /**
     * 完成的测验数
     */
    private Integer completedQuizzes;
    
    /**
     * 完成的实验数
     */
    private Integer completedExperiments;
    
    /**
     * 排名
     */
    private Integer rank;
    
    /**
     * 活跃度分数（0-100）
     */
    private Double activityScore;
}
