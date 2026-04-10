package com.learning.platform.enums;

/**
 * 通知类型枚举
 */
public enum NotificationType {
    COMMENT_REPLY,          // 评论回复
    DISCUSSION_REPLY,       // 讨论帖回复
    BEST_ANSWER,            // 被选为最佳答案
    TEACHER_APPROVED,       // 教师认可
    QUIZ_GRADED,            // 测验批改完成
    EXPERIMENT_GRADED,      // 实验报告批改完成
    ACHIEVEMENT_UNLOCKED,   // 成就解锁
    SYSTEM_ANNOUNCEMENT     // 系统公告
}
