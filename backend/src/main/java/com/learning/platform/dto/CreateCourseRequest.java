package com.learning.platform.dto;

import com.learning.platform.enums.ModuleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

/**
 * 创建课程请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCourseRequest {
    
    @NotBlank(message = "课程标题不能为空")
    private String title;
    
    private String description;
    
    private String coverImage;
    
    @NotNull(message = "模块类型不能为空")
    private ModuleType moduleType;
    
    @Positive(message = "预计学习时长必须为正数")
    private Integer estimatedHours;
    
    private Integer orderIndex;
}
