package com.learning.platform.dto;

import com.learning.platform.enums.DifficultyLevel;
import com.learning.platform.enums.ExperimentStatus;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 更新实验请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateExperimentRequest {
    
    private String title;
    
    private String description;
    
    private String instructionContent;
    
    private String instructionAttachment;
    
    private String chapterId;
    
    private DifficultyLevel difficultyLevel;
    
    private ExperimentStatus status;
    
    private Integer estimatedMinutes;
    
    private Integer maxScore;
    
    private LocalDateTime deadline;
    
    private Boolean aiGradingEnabled;
    
    private String gradingRubric;
    
    private String templateContent;
    
    private Integer orderIndex;
}
