package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChapterMasteryCheckinResultDto {
    private Integer score;
    private Double averageLevel;
    private String attemptId;
    private String masteryStatus;
    private Boolean weak;
    private Integer consecutivePassCount;
    private Integer attemptCount;
    private List<UnlockedBadgeDto> unlockedBadges;
    private List<String> suggestions;
}
