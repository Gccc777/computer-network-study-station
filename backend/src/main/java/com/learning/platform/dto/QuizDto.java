package com.learning.platform.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 测验DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuizDto {
    private String id;
    private String title;
    private String description;
    private String chapterId;
    private Integer timeLimit;
    private Integer passingScore;
    private Integer totalScore;
    private Boolean allowRetry;
    private Integer maxAttempts;
    private Boolean showAnswers;
    private Boolean enabled;
    private Integer questionCount;
    private List<QuestionDto> questions;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
