package com.learning.platform.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 测验答题记录实体类
 */
@Entity
@Table(name = "quiz_attempts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuizAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private String userId;

    /**
     * 测验ID
     */
    @Column(name = "quiz_id", nullable = false)
    private String quizId;

    /**
     * 答题记录列表
     */
    @OneToMany(mappedBy = "quizAttempt", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<QuestionAnswer> answers = new ArrayList<>();

    /**
     * 得分
     */
    @Column(nullable = false)
    @Builder.Default
    private Integer score = 0;

    /**
     * 总分
     */
    @Column(name = "total_score", nullable = false)
    @Builder.Default
    private Integer totalScore = 100;

    /**
     * 是否通过
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean passed = false;

    /**
     * 答题用时(秒)
     */
    @Column(name = "time_spent")
    private Integer timeSpent;

    /**
     * 开始时间
     */
    @Column(name = "started_at")
    private LocalDateTime startedAt;

    /**
     * 提交时间
     */
    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    /**
     * 尝试次数
     */
    @Column(name = "attempt_number")
    @Builder.Default
    private Integer attemptNumber = 1;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * 添加答题记录
     */
    public void addAnswer(QuestionAnswer answer) {
        answers.add(answer);
        answer.setQuizAttempt(this);
    }
}
