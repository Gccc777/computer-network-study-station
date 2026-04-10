package com.learning.platform.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 评分历史记录实体
 * 记录每次评分调整的详细信息
 */
@Entity
@Table(name = "score_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScoreHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 关联的提交ID
     */
    @Column(name = "submission_id", nullable = false)
    private String submissionId;

    /**
     * 操作类型: AI_GRADING, TEACHER_REVIEW, SCORE_ADJUSTMENT
     */
    @Column(name = "action_type", nullable = false)
    private String actionType;

    /**
     * 操作人ID(AI评分时为null)
     */
    @Column(name = "operator_id")
    private String operatorId;

    /**
     * 操作人名称
     */
    @Column(name = "operator_name")
    private String operatorName;

    /**
     * 调整前分数
     */
    @Column(name = "previous_score")
    private Double previousScore;

    /**
     * 调整后分数
     */
    @Column(name = "new_score")
    private Double newScore;

    /**
     * 调整前反馈
     */
    @Column(name = "previous_feedback", columnDefinition = "TEXT")
    private String previousFeedback;

    /**
     * 调整后反馈
     */
    @Column(name = "new_feedback", columnDefinition = "TEXT")
    private String newFeedback;

    /**
     * 调整原因/备注
     */
    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    /**
     * 操作时间
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * 创建AI评分历史记录
     */
    public static ScoreHistory createAIGradingRecord(String submissionId, Double score, String feedback) {
        return ScoreHistory.builder()
                .submissionId(submissionId)
                .actionType("AI_GRADING")
                .newScore(score)
                .newFeedback(feedback)
                .reason("AI自动评分")
                .build();
    }

    /**
     * 创建教师复查历史记录
     */
    public static ScoreHistory createTeacherReviewRecord(String submissionId, String teacherId, String teacherName,
                                                         Double previousScore, Double newScore,
                                                         String previousFeedback, String newFeedback,
                                                         String reason) {
        return ScoreHistory.builder()
                .submissionId(submissionId)
                .actionType("TEACHER_REVIEW")
                .operatorId(teacherId)
                .operatorName(teacherName)
                .previousScore(previousScore)
                .newScore(newScore)
                .previousFeedback(previousFeedback)
                .newFeedback(newFeedback)
                .reason(reason)
                .build();
    }

    /**
     * 创建分数调整历史记录
     */
    public static ScoreHistory createScoreAdjustmentRecord(String submissionId, String teacherId, String teacherName,
                                                           Double previousScore, Double newScore, String reason) {
        return ScoreHistory.builder()
                .submissionId(submissionId)
                .actionType("SCORE_ADJUSTMENT")
                .operatorId(teacherId)
                .operatorName(teacherName)
                .previousScore(previousScore)
                .newScore(newScore)
                .reason(reason)
                .build();
    }
}
