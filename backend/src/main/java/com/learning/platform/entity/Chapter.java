package com.learning.platform.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 章节实体类 (Chapter Entity)
 * 
 * 该类表示课程中的章节，包含章节的基本信息、学习内容列表，
 * 以及与知识图谱节点的关联。
 * 
 * This class represents chapters in a course, containing basic chapter
 * information, learning content list, and association with knowledge
 * graph nodes.
 * 
 * 功能说明 (Features):
 * - 存储章节基本信息（标题、描述等）
 * - 管理章节下的学习内容
 * - 关联知识图谱节点
 * - 支持章节顺序控制
 * - 支持前置章节依赖
 * 
 * 验证: 需求 2.1 - 章节内容展示
 * Validation: Requirement 2.1 - Chapter Content Display
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Entity
@Table(name = "chapters")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Chapter {

    /**
     * 章节唯一标识符 (Chapter unique identifier)
     * 使用UUID自动生成
     * Auto-generated UUID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 章节标题 (Chapter title)
     * 章节的名称，用于显示和导航
     * Name of chapter for display and navigation
     */
    @Column(nullable = false, length = 255)
    private String title;

    /**
     * 章节描述 (Chapter description)
     * 章节内容的简要说明
     * Brief description of chapter content
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * 所属课程 (Associated course)
     * 多对一关系，一个课程包含多个章节
     * Many-to-one relationship, one course contains multiple chapters
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Course course;

    /**
     * 章节内容列表 (Chapter content list)
     * 一对多关系，按排序索引升序排列
     * One-to-many relationship, ordered by order index ascending
     */
    @OneToMany(mappedBy = "chapter", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderIndex ASC")
    @Builder.Default
    private List<Content> contents = new ArrayList<>();

    /**
     * 关联的知识节点ID (Associated knowledge node ID)
     * 关联到知识图谱中的知识点
     * References knowledge point in knowledge graph
     */
    @Column(name = "knowledge_node_id")
    private String knowledgeNodeId;

    /**
     * 排序顺序 (Order index)
     * 章节在课程中的显示顺序
     * Display order of chapter in course
     */
    @Column(name = "order_index")
    @Builder.Default
    private Integer orderIndex = 0;

    /**
     * 预计学习时长 (Estimated learning time)
     * 学习该章节预计需要的时间（分钟）
     * Estimated time needed to learn this chapter (minutes)
     */
    @Column(name = "estimated_minutes")
    private Integer estimatedMinutes;

    /**
     * 是否需要完成前置章节 (Requires previous chapter)
     * true表示必须完成前一章节才能学习本章节
     * true means previous chapter must be completed before learning this one
     */
    @Column(name = "requires_previous")
    @Builder.Default
    private Boolean requiresPrevious = true;

    /**
     * 创建时间 (Creation timestamp)
     * 记录章节创建的时间
     * Records when chapter was created
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间 (Update timestamp)
     * 记录章节最后更新的时间
     * Records when chapter was last updated
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ==================== 辅助方法 (Helper Methods) ====================

    /**
     * 添加内容 (Add content)
     * 
     * 向章节添加学习内容，并建立双向关联。
     * Adds learning content to chapter and establishes bidirectional relationship.
     * 
     * @param content 要添加的内容 (Content to add)
     */
    public void addContent(Content content) {
        contents.add(content);
        content.setChapter(this);
    }

    /**
     * 移除内容 (Remove content)
     * 
     * 从章节移除学习内容，并解除双向关联。
     * Removes learning content from chapter and breaks bidirectional relationship.
     * 
     * @param content 要移除的内容 (Content to remove)
     */
    public void removeContent(Content content) {
        contents.remove(content);
        content.setChapter(null);
    }
}
