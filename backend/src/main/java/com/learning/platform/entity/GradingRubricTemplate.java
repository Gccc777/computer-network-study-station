package com.learning.platform.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 评分标准模板实体
 * 用于存储可复用的评分标准模板
 */
@Entity
@Table(name = "grading_rubric_templates")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GradingRubricTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 模板名称
     */
    @Column(nullable = false)
    private String name;

    /**
     * 模板描述
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * 评分标准内容(JSON格式)
     */
    @Column(name = "rubric_content", columnDefinition = "TEXT", nullable = false)
    private String rubricContent;

    /**
     * 总分
     */
    @Column(name = "total_score")
    @Builder.Default
    private Integer totalScore = 100;

    /**
     * 创建者ID
     */
    @Column(name = "creator_id", nullable = false)
    private String creatorId;

    /**
     * 是否为系统默认模板
     */
    @Column(name = "is_system_default")
    @Builder.Default
    private Boolean isSystemDefault = false;

    /**
     * 是否公开(其他教师可见)
     */
    @Column(name = "is_public")
    @Builder.Default
    private Boolean isPublic = false;

    /**
     * 使用次数
     */
    @Column(name = "usage_count")
    @Builder.Default
    private Integer usageCount = 0;

    /**
     * 适用课程类型(可选)
     */
    @Column(name = "course_type")
    private String courseType;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * 增加使用次数
     */
    public void incrementUsageCount() {
        this.usageCount = (this.usageCount == null ? 0 : this.usageCount) + 1;
    }
}
