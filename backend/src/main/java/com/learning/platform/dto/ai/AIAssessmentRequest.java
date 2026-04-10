package com.learning.platform.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI评测请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIAssessmentRequest {

    /**
     * 提交ID
     */
    private String submissionId;

    /**
     * 实验ID
     */
    private String experimentId;

    /**
     * 实验标题
     */
    private String experimentTitle;

    /**
     * 实验描述/要求
     */
    private String experimentDescription;

    /**
     * 实验指导书内容
     */
    private String instructionContent;

    /**
     * 报告内容
     */
    private String reportContent;

    /**
     * 评分标准(JSON格式)
     */
    private String gradingRubric;

    /**
     * 最高分数
     */
    private Integer maxScore;

    /**
     * 学生ID
     */
    private String studentId;
}
