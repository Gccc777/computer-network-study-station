package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 评分标准模板DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GradingRubricTemplateDto {
    private String id;
    private String name;
    private String description;
    private String rubricContent;
    private Integer totalScore;
    private String creatorId;
    private String creatorName;
    private Boolean isSystemDefault;
    private Boolean isPublic;
    private Integer usageCount;
    private String courseType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
