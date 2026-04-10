package com.learning.platform.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 错题本实体类
 */
@Entity
@Table(name = "wrong_questions", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "question_id"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WrongQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private String userId;

    /**
     * 题目ID
     */
    @Column(name = "question_id", nullable = false)
    private String questionId;

    /**
     * 测验ID
     */
    @Column(name = "quiz_id", nullable = false)
    private String quizId;

    /**
     * 最近一次错误答案
     */
    @Column(name = "last_wrong_answer", columnDefinition = "TEXT")
    private String lastWrongAnswer;

    /**
     * 错误次数
     */
    @Column(name = "wrong_count")
    @Builder.Default
    private Integer wrongCount = 1;

    /**
     * 是否已掌握(重新答对后标记)
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean mastered = false;

    /**
     * 用户笔记
     */
    @Column(columnDefinition = "TEXT")
    private String notes;

    /**
     * 最后错误时间
     */
    @Column(name = "last_wrong_at")
    private LocalDateTime lastWrongAt;

    /**
     * 掌握时间
     */
    @Column(name = "mastered_at")
    private LocalDateTime masteredAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
