package com.learning.platform.dto;

import com.learning.platform.enums.DifficultyLevel;
import com.learning.platform.enums.ExperimentStatus;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 实验DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExperimentDto {
    private String id;
    private String title;
    private String description;
    private String instructionContent;
    private String instructionAttachment;
    private String courseId;
    private String courseName;
    private String chapterId;
    private String chapterName;
    private String teacherId;
    private String teacherName;
    private DifficultyLevel difficultyLevel;
    private ExperimentStatus status;
    private Integer estimatedMinutes;
    private Integer maxScore;
    private LocalDateTime deadline;
    private Boolean aiGradingEnabled;
    private String gradingRubric;
    private String templateContent;
    private Integer orderIndex;
    private Integer submissionCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
