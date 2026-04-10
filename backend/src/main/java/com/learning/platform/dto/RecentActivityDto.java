package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 最近活动
 * Recent Activity DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecentActivityDto {
    /**
     * 活动类型
     */
    private String activityType;
    
    /**
     * 活动描述
     */
    private String description;
    
    /**
     * 资源标题
     */
    private String resourceTitle;
    
    /**
     * 得分（如果有）
     */
    private Double score;
    
    /**
     * 时间戳
     */
    private String timestamp;
}
