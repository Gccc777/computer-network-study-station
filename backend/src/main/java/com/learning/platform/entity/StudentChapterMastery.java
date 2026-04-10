package com.learning.platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 学生章节掌握状态（用于薄弱章节持久化与重测达标判断）
 */
@Entity
@Table(name = "student_chapter_mastery", indexes = {
        @Index(name = "idx_mastery_user", columnList = "user_id"),
        @Index(name = "idx_mastery_course", columnList = "course_id"),
        @Index(name = "idx_mastery_course_chapter", columnList = "course_id,chapter_id"),
        @Index(name = "idx_mastery_weak", columnList = "is_weak")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_mastery_user_course_chapter", columnNames = {"user_id", "course_id", "chapter_id"})
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentChapterMastery {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "username", nullable = false)
    private String username;

    @Column(name = "course_id", nullable = false)
    private String courseId;

    @Column(name = "chapter_id", nullable = false)
    private String chapterId;

    @Column(name = "chapter_title")
    private String chapterTitle;

    @Column(name = "latest_score", nullable = false)
    private Integer latestScore;

    @Column(name = "best_score", nullable = false)
    private Integer bestScore;

    @Column(name = "attempt_count", nullable = false)
    private Integer attemptCount;

    @Column(name = "consecutive_pass_count", nullable = false)
    private Integer consecutivePassCount;

    @Column(name = "consecutive_fail_count", nullable = false)
    private Integer consecutiveFailCount;

    /** WEAK / IMPROVING / MASTERED */
    @Column(name = "mastery_status", nullable = false)
    private String masteryStatus;

    @Column(name = "is_weak", nullable = false)
    private Boolean isWeak;

    @Column(name = "pass_threshold", nullable = false)
    private Integer passThreshold;

    @Column(name = "last_attempt_at", nullable = false)
    private LocalDateTime lastAttemptAt;

    @Column(name = "first_weak_at")
    private LocalDateTime firstWeakAt;

    @Column(name = "weak_resolved_at")
    private LocalDateTime weakResolvedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
