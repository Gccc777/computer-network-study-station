package com.learning.platform.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 评论实体类
 */
@Entity
@Table(name = "comments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 评论内容
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    /**
     * 所属讨论帖
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "discussion_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Discussion discussion;

    /**
     * 评论作者ID
     */
    @Column(name = "author_id", nullable = false)
    private String authorId;

    /**
     * 父评论ID(用于回复功能)
     */
    @Column(name = "parent_id")
    private String parentId;

    /**
     * 子评论列表
     */
    @OneToMany(mappedBy = "parentId", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Comment> replies = new ArrayList<>();

    /**
     * 点赞数
     */
    @Column(name = "like_count")
    @Builder.Default
    private Integer likeCount = 0;

    /**
     * 是否为最佳答案
     */
    @Column(name = "is_best_answer")
    @Builder.Default
    private Boolean isBestAnswer = false;

    /**
     * 是否被教师认可
     */
    @Column(name = "teacher_approved")
    @Builder.Default
    private Boolean teacherApproved = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
