package com.learning.platform.dto;

import lombok.*;

import java.time.LocalDateTime;

/**
 * 题目答案记录DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionAnswerDto {
    private String id;
    private String questionId;
    private String questionText;
    private String options;
    private String userAnswer;
    private String correctAnswer;
    private String explanation;
    private Boolean correct;
    private Integer score;
    private Integer maxScore;
    private Integer timeSpent;
    private LocalDateTime createdAt;
}
