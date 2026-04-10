package com.learning.platform.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * AI评测结果DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIAssessmentResult {

    /**
     * 是否评测成功
     */
    private boolean success;

    /**
     * 总分(0-100)
     */
    private Double score;

    /**
     * 整体评价/反馈
     */
    private String feedback;

    /**
     * 改进建议列表
     */
    private List<String> suggestions;

    /**
     * 各评分项得分(JSON格式)
     * 例如: {"purpose": 20, "procedure": 25, "analysis": 30, "conclusion": 15}
     */
    private Map<String, Double> rubricScores;

    /**
     * 薄弱点分析
     */
    private List<String> weakPoints;

    /**
     * 优点分析
     */
    private List<String> strengths;

    /**
     * 评测时间
     */
    private LocalDateTime assessmentTime;

    /**
     * 错误信息(如果评测失败)
     */
    private String errorMessage;

    /**
     * AI模型名称
     */
    private String modelName;

    /**
     * 原始响应(用于调试)
     */
    private String rawResponse;

    /**
     * 创建失败结果
     */
    public static AIAssessmentResult failure(String errorMessage) {
        return AIAssessmentResult.builder()
                .success(false)
                .errorMessage(errorMessage)
                .assessmentTime(LocalDateTime.now())
                .build();
    }

    /**
     * 创建成功结果
     */
    public static AIAssessmentResult success(Double score, String feedback, List<String> suggestions) {
        return AIAssessmentResult.builder()
                .success(true)
                .score(score)
                .feedback(feedback)
                .suggestions(suggestions)
                .assessmentTime(LocalDateTime.now())
                .build();
    }
}
