package com.learning.platform.repository;

import com.learning.platform.entity.LearningBehavior;
import com.learning.platform.enums.ActivityType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 学习行为数据访问层 (Learning Behavior Repository)
 * 
 * 提供学习行为数据的CRUD操作和复杂查询功能
 * Provides CRUD operations and complex queries for learning behavior data
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Repository
public interface LearningBehaviorRepository extends JpaRepository<LearningBehavior, String> {

    /**
     * 根据用户ID查询学习行为
     * Find learning behaviors by user ID
     */
    List<LearningBehavior> findByUserId(String userId);

    /**
     * 根据用户ID和时间范围查询学习行为
     * Find learning behaviors by user ID and time range
     */
    List<LearningBehavior> findByUserIdAndTimestampBetween(
            String userId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据用户ID和行为类型查询学习行为
     * Find learning behaviors by user ID and action type
     */
    List<LearningBehavior> findByUserIdAndActionType(String userId, ActivityType actionType);

    /**
     * 根据行为类型查询学习行为
     */
    List<LearningBehavior> findByActionType(ActivityType actionType);

    /**
     * 根据行为类型和时间范围查询学习行为
     */
    List<LearningBehavior> findByActionTypeAndTimestampBetween(
           ActivityType actionType, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据会话ID查询学习行为
     * Find learning behaviors by session ID
     */
    List<LearningBehavior> findBySessionId(String sessionId);

    /**
     * 根据资源ID查询学习行为
     * Find learning behaviors by resource ID
     */
    List<LearningBehavior> findByResourceId(String resourceId);

    /**
     * 查询用户在特定资源上的学习行为
     * Find user's learning behaviors on a specific resource
     */
    List<LearningBehavior> findByUserIdAndResourceId(String userId, String resourceId);

    /**
     * 统计用户的总学习时长（秒）
     * Calculate total learning duration for a user (in seconds)
     */
    @Query("SELECT COALESCE(SUM(lb.durationSeconds), 0) FROM LearningBehavior lb WHERE lb.userId = :userId")
    Long calculateTotalLearningDuration(@Param("userId") String userId);

    /**
     * 统计用户在特定时间范围内的学习时长
     * Calculate learning duration for a user within a time range
     */
    @Query("SELECT COALESCE(SUM(lb.durationSeconds), 0) FROM LearningBehavior lb " +
           "WHERE lb.userId = :userId AND lb.timestamp BETWEEN :startTime AND :endTime")
    Long calculateLearningDurationInRange(
            @Param("userId") String userId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 查询用户最近的学习行为
     * Find user's recent learning behaviors
     */
    @Query("SELECT lb FROM LearningBehavior lb WHERE lb.userId = :userId " +
           "ORDER BY lb.timestamp DESC")
    List<LearningBehavior> findRecentBehaviors(@Param("userId") String userId);

    /**
     * 统计用户在特定资源类型上的行为次数
     * Count user's behaviors on a specific resource type
     */
    @Query("SELECT COUNT(lb) FROM LearningBehavior lb " +
           "WHERE lb.userId = :userId AND lb.resourceType = :resourceType")
    Long countByUserIdAndResourceType(
            @Param("userId") String userId,
            @Param("resourceType") String resourceType);

    /**
     * 查询用户的平均完成度
     * Calculate user's average completion percentage
     */
    @Query("SELECT AVG(lb.completionPercentage) FROM LearningBehavior lb " +
           "WHERE lb.userId = :userId AND lb.completionPercentage IS NOT NULL")
    Double calculateAverageCompletion(@Param("userId") String userId);

    /**
     * 查询用户在特定资源类型上的平均得分
     * Calculate user's average score on a specific resource type
     */
    @Query("SELECT AVG(lb.score) FROM LearningBehavior lb " +
           "WHERE lb.userId = :userId AND lb.resourceType = :resourceType AND lb.score IS NOT NULL")
    Double calculateAverageScoreByResourceType(
            @Param("userId") String userId,
            @Param("resourceType") String resourceType);

    /**
     * 查询用户失败的学习行为（用于识别薄弱点）
     * Find user's failed learning behaviors (for identifying weak points)
     */
    @Query("SELECT lb FROM LearningBehavior lb " +
           "WHERE lb.userId = :userId AND lb.isSuccess = false " +
           "ORDER BY lb.timestamp DESC")
    List<LearningBehavior> findFailedBehaviors(@Param("userId") String userId);

    /**
     * 按资源类型分组统计用户的学习行为数量
     * Count user's learning behaviors grouped by resource type
     */
    @Query("SELECT lb.resourceType, COUNT(lb) FROM LearningBehavior lb " +
           "WHERE lb.userId = :userId " +
           "GROUP BY lb.resourceType")
    List<Object[]> countBehaviorsByResourceType(@Param("userId") String userId);
}
