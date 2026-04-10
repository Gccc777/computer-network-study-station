package com.learning.platform.dto;

import com.learning.platform.enums.DifficultyLevel;
import lombok.*;

/**
 * 实验模板DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExperimentTemplateDto {
    private String id;
    private String title;
    private String description;
    private String instructionContent;
    private DifficultyLevel difficultyLevel;
    private Integer estimatedMinutes;
    private String gradingRubric;
    private String templateContent;
    private String teacherId;
    private String teacherName;
}
