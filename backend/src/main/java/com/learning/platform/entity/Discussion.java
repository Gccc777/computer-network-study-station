package com.learning.platform.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 讨论区帖子实体类 (Discussion Entity)
 * 
 * 该类表示讨论区中的帖子，包含帖子的基本信息、评论列表、
 * 状态管理（置顶、已解决、关闭）等功能。
 * 
 * This class represents posts in discussion forum, containing basic
 * post information, comment list, and status management (pinned,
 * resolved, closed).
 * 
 * 功能说明 (Features):
 * - 存储帖子基本信息（标题、内容等）
 * - 管理帖子评论列表
 * - 支持置顶、已解决、关闭状态
 * - 关联知识点和标签
 * - 统计浏览次数
 * 
 * 验证: 需求 6.1 - 讨论区功能
 * Validation: Requirement 6.1 - Discussion Forum Feature
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Entity
@Table(name = "discussions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Discussion {

    /**
     * 帖子唯一标识符 (Discussion unique identifier)
     * 使用UUID自动生成
     * Auto-generated UUID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 帖子标题 (Post title)
     * 帖子的标题，用于显示和搜索
     * Title of post for display and search
     */
    @Column(nullable = false, length = 255)
    private String title;

    /**
     * 帖子内容 (Post content)
     * 帖子的正文内容
     * Body content of the post
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    /**
     * 关联的章节ID (Associated chapter ID)
     * 帖子所属的章节
     * Chapter that this post belongs to
     */
    @Column(name = "chapter_id", nullable = false)
    private String chapterId;

    /**
     * 发帖用户ID (Author user ID)
     * 创建帖子的用户ID
     * ID of user who created the post
     */
    @Column(name = "author_id", nullable = false)
    private String authorId;

    /**
     * 评论列表 (Comment list)
     * 一对多关系，按创建时间升序排列
     * One-to-many relationship, ordered by creation time ascending
     */
    @OneToMany(mappedBy = "discussion", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt ASC")
    @Builder.Default
    private List<Comment> comments = new ArrayList<>();

    // ==================== 状态字段 (Status Fields) ====================

    /**
     * 浏览次数 (View count)
     * 帖子被查看的次数
     * Number of times the post has been viewed
     */
    @Column(name = "view_count")
    @Builder.Default
    private Integer viewCount = 0;

    /**
     * 是否置顶 (Pinned status)
     * true表示帖子置顶显示在列表顶部
     * true means post is pinned to top of list
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean pinned = false;

    /**
     * 是否已解决 (Resolved status)
     * 针对问题类帖子，true表示问题已解决
     * For question posts, true means question is resolved
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean resolved = false;

    /**
     * 是否关闭 (Closed status)
     * true表示帖子已关闭，不允许新评论
     * true means post is closed, no new comments allowed
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean closed = false;

    // ==================== 关联字段 (Association Fields) ====================

    /**
     * 关联的知识点ID (Associated knowledge node ID)
     * 帖子讨论的知识点
     * Knowledge point that this post discusses
     */
    @Column(name = "knowledge_node_id")
    private String knowledgeNodeId;

    /**
     * 标签 (Tags)
     * JSON格式存储的标签列表，用于分类和搜索
     * Tag list stored in JSON format for categorization and search
     */
    @Column(columnDefinition = "JSON")
    private String tags;

    // ==================== 时间戳 (Timestamps) ====================

    /**
     * 创建时间 (Creation timestamp)
     * 记录帖子创建的时间
     * Records when post was created
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间 (Update timestamp)
     * 记录帖子最后更新的时间
     * Records when post was last updated
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ==================== 辅助方法 (Helper Methods) ====================

    /**
     * 添加评论 (Add comment)
     * 
     * 向帖子添加评论，并建立双向关联。
     * Adds comment to post and establishes bidirectional relationship.
     * 
     * @param comment 要添加的评论 (Comment to add)
     */
    public void addComment(Comment comment) {
        comments.add(comment);
        comment.setDiscussion(this);
    }

    /**
     * 移除评论 (Remove comment)
     * 
     * 从帖子移除评论，并解除双向关联。
     * Removes comment from post and breaks bidirectional relationship.
     * 
     * @param comment 要移除的评论 (Comment to remove)
     */
    public void removeComment(Comment comment) {
        comments.remove(comment);
        comment.setDiscussion(null);
    }

    /**
     * 增加浏览次数 (Increment view count)
     * 
     * 每次查看帖子时调用，增加浏览计数。
     * Called each time post is viewed, increments view counter.
     */
    public void incrementViewCount() {
        this.viewCount++;
    }
}
