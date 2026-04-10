package com.learning.platform.repository;

import com.learning.platform.entity.Notification;
import com.learning.platform.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 通知数据访问接口
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, String> {

    /**
     * 根据用户ID查找通知(按创建时间倒序)
     */
    Page<Notification> findByUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);

    /**
     * 根据用户ID查找未读通知
     */
    List<Notification> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(String userId);

    /**
     * 根据用户ID统计未读通知数量
     */
    long countByUserIdAndIsReadFalse(String userId);

    /**
     * 根据用户ID和通知类型查找通知
     */
    Page<Notification> findByUserIdAndNotificationType(String userId, NotificationType notificationType, Pageable pageable);

    /**
     * 标记用户所有通知为已读
     */
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = CURRENT_TIMESTAMP WHERE n.userId = :userId AND n.isRead = false")
    int markAllAsRead(@Param("userId") String userId);

    /**
     * 标记指定通知为已读
     */
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = CURRENT_TIMESTAMP WHERE n.id = :notificationId")
    int markAsRead(@Param("notificationId") String notificationId);

    /**
     * 删除用户的所有已读通知
     */
    @Modifying
    @Query("DELETE FROM Notification n WHERE n.userId = :userId AND n.isRead = true")
    int deleteReadNotifications(@Param("userId") String userId);
}
