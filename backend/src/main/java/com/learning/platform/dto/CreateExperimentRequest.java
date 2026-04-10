package com.learning.platform.dto;

import com.learning.platform.enums.DifficultyLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 创建实验请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateExperimentRequest {
    
    @NotBlank(message = "实验标题不能为空")
    private String title;
    
    private String description;
    
    private String instructionContent;
    
    private String instructionAttachment;
    
    @NotBlank(message = "课程ID不能为空")
    private String courseId;
    
    private String chapterId;
    
    private DifficultyLevel difficultyLevel;
    
    private Integer estimatedMinutes;
    
    private Integer maxScore;
    
    private LocalDateTime deadline;
    
    private Boolean aiGradingEnabled;
    
    private String gradingRubric;
    
    private String templateContent;
    
    private Integer orderIndex;
}
