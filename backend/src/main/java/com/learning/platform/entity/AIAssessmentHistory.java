package com.learning.platform.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * AI评测历史记录实体
 * 用于记录每次AI评测的详细信息，支持审计和追溯
 */
@Entity
@Table(name = "ai_assessment_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIAssessmentHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 关联的提交ID
     */
    @Column(name = "submission_id", nullable = false)
    private String submissionId;

    /**
     * 实验ID
     */
    @Column(name = "experiment_id", nullable = false)
    private String experimentId;

    /**
     * 学生ID
     */
    @Column(name = "student_id", nullable = false)
    private String studentId;

    /**
     * AI服务名称
     */
    @Column(name = "ai_service_name")
    private String aiServiceName;

    /**
     * AI模型名称
     */
    @Column(name = "ai_model_name")
    private String aiModelName;

    /**
     * 评测是否成功
     */
    @Column(name = "is_success")
    private Boolean isSuccess;

    /**
     * AI评分
     */
    @Column(name = "score")
    private Double score;

    /**
     * AI反馈
     */
    @Column(name = "feedback", columnDefinition = "TEXT")
    private String feedback;

    /**
     * AI建议(JSON格式)
     */
    @Column(name = "suggestions", columnDefinition = "TEXT")
    private String suggestions;

    /**
     * 各项评分(JSON格式)
     */
    @Column(name = "rubric_scores", columnDefinition = "TEXT")
    private String rubricScores;

    /**
     * 薄弱点(JSON格式)
     */
    @Column(name = "weak_points", columnDefinition = "TEXT")
    private String weakPoints;

    /**
     * 优点(JSON格式)
     */
    @Column(name = "strengths", columnDefinition = "TEXT")
    private String strengths;

    /**
     * 错误信息(如果评测失败)
     */
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    /**
     * 原始AI响应(用于调试)
     */
    @Column(name = "raw_response", columnDefinition = "LONGTEXT")
    private String rawResponse;

    /**
     * 请求提示词(用于调试)
     */
    @Column(name = "request_prompt", columnDefinition = "LONGTEXT")
    private String requestPrompt;

    /**
     * 评测耗时(毫秒)
     */
    @Column(name = "processing_time_ms")
    private Long processingTimeMs;

    /**
     * 评测时间
     */
    @CreationTimestamp
    @Column(name = "assessed_at", updatable = false)
    private LocalDateTime assessedAt;
}
