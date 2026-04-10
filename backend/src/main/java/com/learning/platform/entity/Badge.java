package com.learning.platform.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 徽章定义实体类 (Badge Definition Entity)
 * 
 * 该类定义系统中可获得的各种徽章，作为成就系统的模板
 * This class defines various badges available in the system as templates for the achievement system
 * 
 * 功能说明 (Features):
 * - 定义徽章的基本信息和获取条件
 * - 作为成就系统的模板
 * - 支持多种徽章类型和等级
 * 
 * 验证: 需求 6.5
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Entity
@Table(name = "badges", indexes = {
    @Index(name = "idx_badge_type", columnList = "badge_type"),
    @Index(name = "idx_badge_level", columnList = "badge_level"),
    @Index(name = "idx_active", columnList = "active")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Badge {

    /**
     * 徽章唯一标识符 (Badge unique identifier)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 徽章代码 (Badge code)
     * 用于程序中引用徽章的唯一代码
     * Unique code used to reference the badge in code
     */
    @Column(unique = true, nullable = false, length = 50)
    private String code;

    /**
     * 徽章名称 (Badge name)
     */
    @Column(nullable = false)
    private String name;

    /**
     * 徽章描述 (Badge description)
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * 徽章类型 (Badge type)
     * 例如：LEARNING_STREAK（连续学习）、QUIZ_MASTER（测验大师）、
     * EXPERIMENT_EXPERT（实验专家）、KNOWLEDGE_EXPLORER（知识探索者）、
     * SOCIAL_BUTTERFLY（社交达人）、EARLY_BIRD（早起鸟）等
     */
    @Column(name = "badge_type", nullable = false)
    private String badgeType;

    /**
     * 徽章等级 (Badge level)
     * 例如：BRONZE（铜）、SILVER（银）、GOLD（金）、PLATINUM（白金）、DIAMOND（钻石）
     */
    @Column(name = "badge_level")
    private String badgeLevel;

    /**
     * 获取条件 (Unlock criteria)
     * 描述获得该徽章的条件
     */
    @Column(name = "unlock_criteria", columnDefinition = "TEXT")
    private String unlockCriteria;

    /**
     * 目标值 (Target value)
     * 达成徽章所需的目标数值（例如：连续学习7天、完成10个测验等）
     */
    @Column(name = "target_value")
    private Integer targetValue;

    /**
     * 奖励积分 (Reward points)
     * 获得该徽章可获得的积分奖励
     */
    @Column(name = "reward_points")
    @Builder.Default
    private Integer rewardPoints = 0;

    /**
     * 图标URL (Icon URL)
     * 徽章图标的存储路径或URL
     */
    @Column(name = "icon_url")
    private String iconUrl;

    /**
     * 颜色代码 (Color code)
     * 徽章的主题颜色（十六进制颜色代码）
     */
    @Column(name = "color_code")
    private String colorCode;

    /**
     * 稀有度 (Rarity)
     * 徽章的稀有程度：COMMON（普通）、RARE（稀有）、EPIC（史诗）、LEGENDARY（传说）
     */
    private String rarity;

    /**
     * 排序顺序 (Sort order)
     * 用于控制徽章的显示顺序
     */
    @Column(name = "sort_order")
    @Builder.Default
    private Integer sortOrder = 0;

    /**
     * 是否激活 (Is active)
     * 控制徽章是否在系统中激活
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    /**
     * 是否隐藏 (Is hidden)
     * 隐藏徽章在达成前不会显示给用户
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean hidden = false;

    /**
     * 创建时间 (Creation timestamp)
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间 (Update timestamp)
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * 获取徽章的完整显示名称
     * Get full display name of the badge
     * 
     * @return 完整显示名称
     */
    public String getFullDisplayName() {
        if (badgeLevel != null && !badgeLevel.isEmpty()) {
            return name + " - " + badgeLevel;
        }
        return name;
    }

    /**
     * 检查徽章是否可见
     * Check if badge is visible to users
     * 
     * @param unlocked 用户是否已解锁该徽章
     * @return true表示可见
     */
    public boolean isVisibleToUser(boolean unlocked) {
        return active && (!hidden || unlocked);
    }
}
