package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnlockedBadgeDto {
    private String badgeId;
    private String badgeCode;
    private String badgeName;
    private String badgeType;
    private String badgeLevel;
    private Integer rewardPoints;
    private String colorCode;
    private String iconUrl;
}
