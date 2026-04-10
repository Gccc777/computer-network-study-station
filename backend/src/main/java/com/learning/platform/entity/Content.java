package com.learning.platform.entity;

import com.learning.platform.enums.ContentType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 内容实体类 - 支持富媒体内容存储
 */
@Entity
@Table(name = "contents")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Content {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 内容标题
     */
    @Column(nullable = false, length = 255)
    private String title;

    /**
     * 内容类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "content_type", nullable = false)
    private ContentType contentType;

    /**
     * 所属章节
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Chapter chapter;

    /**
     * 文本内容 (用于TEXT、CODE、FORMULA类型)
     */
    @Column(name = "text_content", columnDefinition = "LONGTEXT")
    private String textContent;

    /**
     * 媒体文件URL (用于PPT、IMAGE、VIDEO、AUDIO、PDF类型)
     */
    @Column(name = "media_url")
    private String mediaUrl;

    /**
     * 媒体文件原始名称
     */
    @Column(name = "media_original_name")
    private String mediaOriginalName;

    /**
     * 媒体文件大小(字节)
     */
    @Column(name = "media_size")
    private Long mediaSize;

    /**
     * 媒体文件MIME类型
     */
    @Column(name = "media_mime_type")
    private String mediaMimeType;

    /**
     * 内容描述/说明
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * 排序顺序
     */
    @Column(name = "order_index")
    @Builder.Default
    private Integer orderIndex = 0;

    /**
     * 预计阅读/观看时长(分钟)
     */
    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    /**
     * 是否必修内容
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean required = true;

    /**
     * 额外元数据(JSON格式)
     */
    @Column(columnDefinition = "JSON")
    private String metadata;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
