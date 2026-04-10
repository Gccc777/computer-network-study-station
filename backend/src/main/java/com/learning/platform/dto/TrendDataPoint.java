package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 趋势数据点
 * Trend Data Point
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrendDataPoint {
    /**
     * 日期
     */
    private String date;
    
    /**
     * 学习时长（分钟）
     */
    private Integer learningMinutes;
    
    /**
     * 完成的活动数量
     */
    private Integer activitiesCompleted;
    
    /**
     * 平均得分
     */
    private Double averageScore;
}
