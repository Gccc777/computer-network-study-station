package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 徽章数据传输对象
 * Badge Data Transfer Object
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BadgeDto {
    
    private String id;
    private String code;
    private String name;
    private String description;
    private String badgeType;
    private String badgeLevel;
    private String unlockCriteria;
    private Integer targetValue;
    private Integer rewardPoints;
    private String iconUrl;
    private String colorCode;
    private String rarity;
    private Integer sortOrder;
    private Boolean active;
    private Boolean hidden;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
