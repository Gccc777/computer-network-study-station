package com.learning.platform.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 题目答案记录实体类
 */
@Entity
@Table(name = "question_answers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 所属答题记录
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_attempt_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private QuizAttempt quizAttempt;

    /**
     * 题目ID
     */
    @Column(name = "question_id", nullable = false)
    private String questionId;

    /**
     * 用户答案
     */
    @Column(name = "user_answer", columnDefinition = "TEXT")
    private String userAnswer;

    /**
     * 是否正确
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean correct = false;

    /**
     * 得分
     */
    @Column(nullable = false)
    @Builder.Default
    private Integer score = 0;

    /**
     * 答题用时(秒)
     */
    @Column(name = "time_spent")
    private Integer timeSpent;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
