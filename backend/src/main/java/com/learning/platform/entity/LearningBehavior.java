package com.learning.platform.entity;

import com.learning.platform.enums.ActivityType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 学习行为实体类 (Learning Behavior Entity)
 * 
 * 该类用于记录学生的详细学习行为数据，支持个性化学习分析和推荐。
 * 与UserActivityLog不同，LearningBehavior专注于学习相关的行为数据采集，
 * 包含更多学习分析所需的字段。
 * 
 * This class records detailed student learning behavior data to support
 * personalized learning analysis and recommendations.
 * 
 * 功能说明 (Features):
 * - 记录学习行为的详细信息（时长、完成度等）
 * - 支持会话级别的行为追踪
 * - 存储行为相关的元数据用于分析
 * - 用于个性化推荐和薄弱点识别
 * 
 * 验证: 需求 6.1, 6.2
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Entity
@Table(name = "learning_behaviors", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_session_id", columnList = "session_id"),
    @Index(name = "idx_action_type", columnList = "action_type"),
    @Index(name = "idx_timestamp", columnList = "timestamp"),
    @Index(name = "idx_resource_id", columnList = "resource_id")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LearningBehavior {

    /**
     * 行为记录唯一标识符 (Behavior record unique identifier)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 用户ID (User ID)
     * 关联到执行该行为的用户
     * Links to the user who performed this behavior
     */
    @Column(name = "user_id", nullable = false)
    private String userId;

    /**
     * 会话ID (Session ID)
     * 用于追踪同一学习会话中的多个行为
     * Used to track multiple behaviors within the same learning session
     */
    @Column(name = "session_id")
    private String sessionId;

    /**
     * 行为类型 (Action type)
     * 定义学习行为的类型（查看内容、完成测验、提交实验等）
     * Defines the type of learning behavior (view content, complete quiz, submit experiment, etc.)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false)
    private ActivityType actionType;

    /**
     * 资源类型 (Resource type)
     * 行为涉及的资源类型（章节、测验、实验、知识节点等）
     * Type of resource involved in the behavior (chapter, quiz, experiment, knowledge node, etc.)
     */
    @Column(name = "resource_type")
    private String resourceType;

    /**
     * 资源ID (Resource ID)
     * 行为涉及的具体资源标识符
     * Specific resource identifier involved in the behavior
     */
    @Column(name = "resource_id")
    private String resourceId;

    /**
     * 行为发生时间 (Behavior timestamp)
     * 记录行为发生的精确时间
     * Records the exact time when the behavior occurred
     */
    @Column(nullable = false)
    private LocalDateTime timestamp;

    /**
     * 行为持续时长 (Duration in seconds)
     * 记录该行为持续的时间（秒），用于分析学习投入度
     * Records how long the behavior lasted (in seconds), used to analyze learning engagement
     */
    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    /**
     * 完成度 (Completion percentage)
     * 记录行为的完成程度（0-100），例如视频观看进度、章节阅读进度等
     * Records the completion percentage (0-100), e.g., video watch progress, chapter reading progress
     */
    @Column(name = "completion_percentage")
    private Integer completionPercentage;

    /**
     * 得分 (Score)
     * 如果行为涉及评分（如测验、实验），记录获得的分数
     * If the behavior involves scoring (e.g., quiz, experiment), records the score obtained
     */
    private Double score;

    /**
     * 是否成功 (Success flag)
     * 标记行为是否成功完成（例如测验是否通过）
     * Marks whether the behavior was successfully completed (e.g., quiz passed)
     */
    @Column(name = "is_success")
    private Boolean isSuccess;

    /**
     * 元数据 (Metadata)
     * 存储额外的行为相关信息（JSON格式），用于灵活扩展
     * Stores additional behavior-related information (JSON format) for flexible extension
     */
    @Column(columnDefinition = "TEXT")
    private String metadata;

    /**
     * 设备类型 (Device type)
     * 记录用户使用的设备类型（PC、Mobile、Tablet等）
     * Records the device type used by the user (PC, Mobile, Tablet, etc.)
     */
    @Column(name = "device_type")
    private String deviceType;

    /**
     * IP地址 (IP address)
     * 记录用户的IP地址，用于地理位置分析
     * Records user's IP address for geographic analysis
     */
    @Column(name = "ip_address")
    private String ipAddress;

    /**
     * 创建时间 (Creation timestamp)
     * 记录该记录创建的时间，自动生成
     * Records when this record was created, auto-generated
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
