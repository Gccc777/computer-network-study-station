package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 仪表板数据
 * Dashboard Data
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardData {
    /**
     * 本周学习时长（小时）
     */
    private Double weeklyHours;
    
    /**
     * 本月学习时长（小时）
     */
    private Double monthlyHours;
    
    /**
     * 连续学习天数
     */
    private Integer streakDays;
    
    /**
     * 完成的测验数量
     */
    private Integer completedQuizzes;
    
    /**
     * 完成的实验数量
     */
    private Integer completedExperiments;
    
    /**
     * 平均测验得分
     */
    private Double averageQuizScore;
    
    /**
     * 平均实验得分
     */
    private Double averageExperimentScore;
    
    /**
     * 排名（如果有）
     */
    private Integer ranking;
    
    /**
     * 总用户数
     */
    private Integer totalUsers;
}
