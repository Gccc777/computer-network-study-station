package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 章节阶段测试提交结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChapterQuizSubmitResultDto {
    private Integer totalQuestions;
    private Integer correctCount;
    private Integer score;
    private String attemptId;
    private String masteryStatus;
    private Boolean weak;
    private Integer consecutivePassCount;
    private Integer attemptCount;
    private List<UnlockedBadgeDto> unlockedBadges;
    private List<QuestionResult> questionResults;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QuestionResult {
        private String questionId;
        private String userAnswer;
        private String correctAnswer;
        private Boolean correct;
    }
}
