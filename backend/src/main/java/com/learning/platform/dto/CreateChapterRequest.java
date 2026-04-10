package com.learning.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.*;

/**
 * 创建章节请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateChapterRequest {
    
    @NotBlank(message = "章节标题不能为空")
    private String title;
    
    private String description;
    
    private String knowledgeNodeId;
    
    private Integer orderIndex;
    
    @Positive(message = "预计学习时长必须为正数")
    private Integer estimatedMinutes;
    
    private Boolean requiresPrevious;
}
