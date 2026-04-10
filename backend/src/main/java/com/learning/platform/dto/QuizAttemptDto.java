package com.learning.platform.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 测验答题记录DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuizAttemptDto {
    private String id;
    private String userId;
    private String quizId;
    private String quizTitle;
    private Integer score;
    private Integer totalScore;
    private Boolean passed;
    private Integer timeSpent;
    private LocalDateTime startedAt;
    private LocalDateTime submittedAt;
    private Integer attemptNumber;
    private Integer correctCount;
    private Integer totalQuestions;
    private List<QuestionAnswerDto> answers;
    private LocalDateTime createdAt;
}
