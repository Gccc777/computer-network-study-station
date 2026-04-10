package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 评分历史DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScoreHistoryDto {
    private String id;
    private String submissionId;
    private String actionType;
    private String actionTypeDisplay;
    private String operatorId;
    private String operatorName;
    private Double previousScore;
    private Double newScore;
    private String previousFeedback;
    private String newFeedback;
    private String reason;
    private LocalDateTime createdAt;

    /**
     * 获取操作类型的显示名称
     */
    public String getActionTypeDisplay() {
        if (actionType == null) return "未知";
        return switch (actionType) {
            case "AI_GRADING" -> "AI评分";
            case "TEACHER_REVIEW" -> "教师复查";
            case "SCORE_ADJUSTMENT" -> "分数调整";
            default -> actionType;
        };
    }
}
