package com.learning.platform.repository;

import com.learning.platform.entity.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 成就数据访问层 (Achievement Repository)
 * 
 * 提供成就数据的CRUD操作和查询功能
 * Provides CRUD operations and queries for achievement data
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Repository
public interface AchievementRepository extends JpaRepository<Achievement, String> {

    /**
     * 根据用户ID查询所有成就
     * Find all achievements by user ID
     */
    List<Achievement> findByUserId(String userId);

    /**
     * 根据用户ID和徽章ID查询成就
     * Find achievement by user ID and badge ID
     */
    Optional<Achievement> findByUserIdAndBadgeId(String userId, String badgeId);

    /**
     * 根据用户ID查询已解锁的成就
     * Find unlocked achievements by user ID
     */
    List<Achievement> findByUserIdAndUnlockedTrue(String userId);

    /**
     * 根据用户ID查询未解锁的成就
     * Find locked achievements by user ID
     */
    List<Achievement> findByUserIdAndUnlockedFalse(String userId);

    /**
     * 根据用户ID和成就类型查询成就
     * Find achievements by user ID and achievement type
     */
    List<Achievement> findByUserIdAndAchievementType(String userId, String achievementType);

    /**
     * 根据用户ID和成就等级查询成就
     * Find achievements by user ID and achievement level
     */
    List<Achievement> findByUserIdAndAchievementLevel(String userId, String achievementLevel);

    /**
     * 统计用户已解锁的成就数量
     * Count unlocked achievements for a user
     */
    @Query("SELECT COUNT(a) FROM Achievement a WHERE a.userId = :userId AND a.unlocked = true")
    Long countUnlockedAchievements(@Param("userId") String userId);

    /**
     * 统计用户的总积分
     * Calculate total reward points for a user
     */
    @Query("SELECT COALESCE(SUM(a.rewardPoints), 0) FROM Achievement a " +
           "WHERE a.userId = :userId AND a.unlocked = true")
    Integer calculateTotalRewardPoints(@Param("userId") String userId);

    /**
     * 查询用户最近解锁的成就
     * Find recently unlocked achievements for a user
     */
    @Query("SELECT a FROM Achievement a WHERE a.userId = :userId AND a.unlocked = true " +
           "ORDER BY a.unlockedAt DESC")
    List<Achievement> findRecentlyUnlockedAchievements(@Param("userId") String userId);

    /**
     * 查询用户接近完成的成就（进度>=80%）
     * Find achievements close to completion for a user (progress >= 80%)
     */
    @Query("SELECT a FROM Achievement a WHERE a.userId = :userId AND a.unlocked = false " +
           "AND (a.currentProgress * 100.0 / a.targetProgress) >= 80 " +
           "ORDER BY a.currentProgress DESC")
    List<Achievement> findNearCompletionAchievements(@Param("userId") String userId);

    /**
     * 按成就类型统计用户的成就数量
     * Count achievements by type for a user
     */
    @Query("SELECT a.achievementType, COUNT(a) FROM Achievement a " +
           "WHERE a.userId = :userId AND a.unlocked = true " +
           "GROUP BY a.achievementType")
    List<Object[]> countAchievementsByType(@Param("userId") String userId);

    /**
     * 检查用户是否已拥有某个徽章的成就
     * Check if user has an achievement for a specific badge
     */
    boolean existsByUserIdAndBadgeId(String userId, String badgeId);

    /**
     * 删除用户的所有成就
     * Delete all achievements for a user
     */
    void deleteByUserId(String userId);
}
