package com.learning.platform.repository;

import com.learning.platform.entity.UserActivityLog;
import com.learning.platform.enums.ActivityType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户行为日志数据访问接口
 */
@Repository
public interface UserActivityLogRepository extends JpaRepository<UserActivityLog, String> {

    /**
     * 根据用户ID查找日志
     */
    Page<UserActivityLog> findByUserId(String userId, Pageable pageable);

    /**
     * 根据用户ID和活动类型查找日志
     */
    Page<UserActivityLog> findByUserIdAndActivityType(String userId, ActivityType activityType, Pageable pageable);

    /**
     * 根据活动类型查找日志
     */
    Page<UserActivityLog> findByActivityType(ActivityType activityType, Pageable pageable);

    /**
     * 根据时间范围查找日志
     */
    @Query("SELECT l FROM UserActivityLog l WHERE l.createdAt BETWEEN :startTime AND :endTime")
    Page<UserActivityLog> findByTimeRange(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);

    /**
     * 根据用户ID和时间范围查找日志
     */
    @Query("SELECT l FROM UserActivityLog l WHERE l.userId = :userId AND l.createdAt BETWEEN :startTime AND :endTime")
    List<UserActivityLog> findByUserIdAndTimeRange(
            @Param("userId") String userId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 统计用户活动次数
     */
    @Query("SELECT l.activityType, COUNT(l) FROM UserActivityLog l WHERE l.userId = :userId GROUP BY l.activityType")
    List<Object[]> countActivitiesByUserId(@Param("userId") String userId);

    /**
     * 查找最近的登录记录
     */
    @Query("SELECT l FROM UserActivityLog l WHERE l.userId = :userId AND l.activityType = 'LOGIN' ORDER BY l.createdAt DESC")
    List<UserActivityLog> findRecentLogins(@Param("userId") String userId, Pageable pageable);
}
