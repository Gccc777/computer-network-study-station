package com.learning.platform.repository;

import com.learning.platform.entity.UserLearningProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 用户学习进度数据访问层
 */
@Repository
public interface UserLearningProgressRepository extends JpaRepository<UserLearningProgress, String> {

    /**
     * 根据用户ID和节点ID查找学习进度
     */
    Optional<UserLearningProgress> findByUserIdAndNodeId(String userId, String nodeId);

    /**
     * 根据用户ID查找所有学习进度
     */
    List<UserLearningProgress> findByUserId(String userId);

    /**
     * 根据用户ID查找已完成的学习进度
     */
    List<UserLearningProgress> findByUserIdAndCompletedTrue(String userId);

    /**
     * 根据用户ID和完成状态查找学习进度
     */
    List<UserLearningProgress> findByUserIdAndCompleted(String userId, Boolean completed);

    /**
     * 根据用户ID查找未完成的学习进度
     */
    List<UserLearningProgress> findByUserIdAndCompletedFalse(String userId);

    /**
     * 获取用户已完成的节点ID列表
     */
    @Query("SELECT p.nodeId FROM UserLearningProgress p WHERE p.userId = :userId AND p.completed = true")
    List<String> findCompletedNodeIdsByUserId(@Param("userId") String userId);

    /**
     * 获取用户的总学习时长
     */
    @Query("SELECT COALESCE(SUM(p.timeSpent), 0) FROM UserLearningProgress p WHERE p.userId = :userId")
    Integer getTotalTimeSpentByUserId(@Param("userId") String userId);

    /**
     * 获取用户的平均学习进度
     */
    @Query("SELECT COALESCE(AVG(p.progress), 0) FROM UserLearningProgress p WHERE p.userId = :userId")
    Double getAverageProgressByUserId(@Param("userId") String userId);

    /**
     * 检查用户是否已完成某节点
     */
    boolean existsByUserIdAndNodeIdAndCompletedTrue(String userId, String nodeId);

    /**
     * 删除用户的所有学习进度
     */
    void deleteByUserId(String userId);
}
