package com.learning.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建评分标准模板请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateGradingRubricTemplateRequest {

    @NotBlank(message = "模板名称不能为空")
    private String name;

    private String description;

    @NotNull(message = "评分标准内容不能为空")
    private String rubricContent;

    private Integer totalScore;

    private Boolean isPublic;

    private String courseType;
}
