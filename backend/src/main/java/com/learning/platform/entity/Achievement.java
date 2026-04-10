package com.learning.platform.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 成就实体类 (Achievement Entity)
 * 
 * 该类表示用户获得的成就记录，用于激励系统
 * This class represents user achievement records for the motivation system
 * 
 * 功能说明 (Features):
 * - 记录用户获得的各种成就
 * - 支持成就的解锁和进度追踪
 * - 用于激励用户持续学习
 * 
 * 验证: 需求 6.5
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Entity
@Table(name = "achievements", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_badge_id", columnList = "badge_id"),
    @Index(name = "idx_unlocked", columnList = "unlocked")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Achievement {

    /**
     * 成就记录唯一标识符 (Achievement record unique identifier)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 用户ID (User ID)
     * 关联到获得该成就的用户
     * Links to the user who earned this achievement
     */
    @Column(name = "user_id", nullable = false)
    private String userId;

    /**
     * 徽章ID (Badge ID)
     * 关联到对应的徽章定义
     * Links to the corresponding badge definition
     */
    @Column(name = "badge_id", nullable = false)
    private String badgeId;

    /**
     * 成就名称 (Achievement name)
     */
    @Column(nullable = false)
    private String name;

    /**
     * 成就描述 (Achievement description)
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * 成就类型 (Achievement type)
     * 例如：LEARNING_STREAK（连续学习）、QUIZ_MASTER（测验大师）、
     * EXPERIMENT_EXPERT（实验专家）、KNOWLEDGE_EXPLORER（知识探索者）等
     */
    @Column(name = "achievement_type")
    private String achievementType;

    /**
     * 成就等级 (Achievement level)
     * 例如：BRONZE（铜）、SILVER（银）、GOLD（金）、PLATINUM（白金）
     */
    @Column(name = "achievement_level")
    private String achievementLevel;

    /**
     * 当前进度 (Current progress)
     * 记录成就的完成进度（0-100）
     */
    @Column(name = "current_progress")
    @Builder.Default
    private Integer currentProgress = 0;

    /**
     * 目标进度 (Target progress)
     * 达成成就所需的目标进度（通常为100）
     */
    @Column(name = "target_progress")
    @Builder.Default
    private Integer targetProgress = 100;

    /**
     * 是否已解锁 (Is unlocked)
     * true表示成就已达成，false表示尚未达成
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean unlocked = false;

    /**
     * 解锁时间 (Unlock timestamp)
     * 记录成就达成的时间
     */
    @Column(name = "unlocked_at")
    private LocalDateTime unlockedAt;

    /**
     * 奖励积分 (Reward points)
     * 获得该成就可获得的积分奖励
     */
    @Column(name = "reward_points")
    private Integer rewardPoints;

    /**
     * 图标URL (Icon URL)
     * 成就图标的存储路径或URL
     */
    @Column(name = "icon_url")
    private String iconUrl;

    /**
     * 是否可见 (Is visible)
     * 控制成就是否对用户可见（某些隐藏成就可能不可见）
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean visible = true;

    /**
     * 创建时间 (Creation timestamp)
     * 记录该成就记录创建的时间
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间 (Update timestamp)
     * 记录成就进度最后更新的时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * 更新成就进度
     * Update achievement progress
     * 
     * @param progress 新的进度值
     */
    public void updateProgress(int progress) {
        this.currentProgress = Math.min(progress, this.targetProgress);
        this.updatedAt = LocalDateTime.now();
        
        // 如果达到目标进度，自动解锁
        if (this.currentProgress >= this.targetProgress && !this.unlocked) {
            unlock();
        }
    }

    /**
     * 增加成就进度
     * Increment achievement progress
     * 
     * @param increment 增加的进度值
     */
    public void incrementProgress(int increment) {
        updateProgress(this.currentProgress + increment);
    }

    /**
     * 解锁成就
     * Unlock achievement
     */
    public void unlock() {
        this.unlocked = true;
        this.unlockedAt = LocalDateTime.now();
        this.currentProgress = this.targetProgress;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 检查是否已解锁
     * Check if unlocked
     * 
     * @return true表示已解锁
     */
    public boolean isUnlocked() {
        return this.unlocked != null && this.unlocked;
    }

    /**
     * 检查是否已完成
     * Check if achievement is completed
     * 
     * @return true表示已完成
     */
    public boolean isCompleted() {
        return this.unlocked || this.currentProgress >= this.targetProgress;
    }

    /**
     * 获取完成百分比
     * Get completion percentage
     * 
     * @return 完成百分比（0-100）
     */
    public double getCompletionPercentage() {
        if (this.targetProgress == 0) {
            return 0.0;
        }
        return (double) this.currentProgress / this.targetProgress * 100;
    }
}
