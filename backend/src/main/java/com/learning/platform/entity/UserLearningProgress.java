package com.learning.platform.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 用户学习进度实体类 (MySQL)
 */
@Entity
@Table(name = "user_learning_progress", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "node_id"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLearningProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private String userId;

    /**
     * 知识节点ID
     */
    @Column(name = "node_id", nullable = false)
    private String nodeId;

    /**
     * 学习进度 (0-100)
     */
    @Column(nullable = false)
    @Builder.Default
    private Integer progress = 0;

    /**
     * 学习时长(分钟)
     */
    @Column(name = "time_spent")
    @Builder.Default
    private Integer timeSpent = 0;

    /**
     * 是否已完成
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean completed = false;

    /**
     * 最后访问时间
     */
    @Column(name = "last_accessed")
    private LocalDateTime lastAccessed;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
