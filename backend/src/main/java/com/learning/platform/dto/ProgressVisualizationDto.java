package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 学习进度可视化数据传输对象
 * Progress Visualization Data Transfer Object
 * 
 * 用于前端展示学习进度的各种可视化图表
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProgressVisualizationDto {
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 总体进度（0-100）
     */
    private Double overallProgress;
    
    /**
     * 已完成的知识点数量
     */
    private Integer completedNodes;
    
    /**
     * 总知识点数量
     */
    private Integer totalNodes;
    
    /**
     * 总学习时长（小时）
     */
    private Double totalLearningHours;
    
    /**
     * 知识点雷达图数据
     * 每个维度代表一个知识领域的掌握程度（0-100）
     */
    private RadarChartData radarChart;
    
    /**
     * 进度仪表板数据
     */
    private DashboardData dashboard;
    
    /**
     * 学习趋势数据（按时间）
     */
    private List<TrendDataPoint> learningTrend;
    
    /**
     * 各模块完成度
     */
    private Map<String, ModuleProgress> moduleProgress;
    
    /**
     * 最近活动
     */
    private List<RecentActivityDto> recentActivities;
}
