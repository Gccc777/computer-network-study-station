package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 雷达图数据
 * Radar Chart Data
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RadarChartData {
    /**
     * 维度名称列表
     */
    private List<String> dimensions;
    
    /**
     * 每个维度的得分（0-100）
     */
    private List<Double> scores;
    
    /**
     * 最大值（通常为100）
     */
    private Double maxValue;
}
