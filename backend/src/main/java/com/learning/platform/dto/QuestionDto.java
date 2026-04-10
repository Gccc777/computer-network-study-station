package com.learning.platform.dto;

import com.learning.platform.enums.QuestionType;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 题目DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionDto {
    private String id;
    private String quizId;
    private QuestionType questionType;
    private String questionText;
    private String options;
    private String correctAnswer;  // 仅在showAnswers为true时返回
    private String explanation;    // 仅在showAnswers为true时返回
    private Integer score;
    private Integer orderIndex;
    private String knowledgeNodeId;
    private Integer difficultyLevel;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
