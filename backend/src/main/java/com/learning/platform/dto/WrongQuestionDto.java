package com.learning.platform.dto;

import com.learning.platform.enums.QuestionType;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 错题本DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WrongQuestionDto {
    private String id;
    private String userId;
    private String questionId;
    private String quizId;
    private String quizTitle;
    private QuestionType questionType;
    private String questionText;
    private String options;
    private String correctAnswer;
    private String explanation;
    private String lastWrongAnswer;
    private Integer wrongCount;
    private Boolean mastered;
    private String notes;
    private LocalDateTime lastWrongAt;
    private LocalDateTime masteredAt;
    private LocalDateTime createdAt;
}
