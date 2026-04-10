package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 更新评分标准模板请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateGradingRubricTemplateRequest {
    private String name;
    private String description;
    private String rubricContent;
    private Integer totalScore;
    private Boolean isPublic;
    private String courseType;
}
