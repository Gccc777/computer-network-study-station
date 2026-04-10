package com.learning.platform.service;

import com.learning.platform.dto.NotificationDto;
import com.learning.platform.entity.Notification;
import com.learning.platform.entity.User;
import com.learning.platform.enums.NotificationType;
import com.learning.platform.exception.BusinessException;
import com.learning.platform.repository.NotificationRepository;
import com.learning.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 通知服务类
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    /**
     * 发送通知
     */
    @Transactional
    public NotificationDto sendNotification(String userId, String senderId, NotificationType type,
                                            String title, String content, String resourceId, String resourceType) {
        Notification notification = Notification.builder()
                .userId(userId)
                .senderId(senderId)
                .notificationType(type)
                .title(title)
                .content(content)
                .resourceId(resourceId)
                .resourceType(resourceType)
                .isRead(false)
                .build();

        Notification saved = notificationRepository.save(notification);
        log.info("Sent notification to user: {}, type: {}", userId, type);
        return convertToNotificationDto(saved);
    }

    /**
     * 获取用户的通知列表
     */
    @Transactional(readOnly = true)
    public Page<NotificationDto> getUserNotifications(String userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::convertToNotificationDto);
    }

    /**
     * 获取用户的未读通知
     */
    @Transactional(readOnly = true)
    public List<NotificationDto> getUnreadNotifications(String userId) {
        return notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::convertToNotificationDto)
                .collect(Collectors.toList());
    }

    /**
     * 获取未读通知数量
     */
    @Transactional(readOnly = true)
    public long getUnreadCount(String userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    /**
     * 标记通知为已读
     */
    @Transactional
    public void markAsRead(String notificationId) {
        notificationRepository.markAsRead(notificationId);
        log.info("Marked notification as read: {}", notificationId);
    }

    /**
     * 标记所有通知为已读
     */
    @Transactional
    public int markAllAsRead(String userId) {
        int count = notificationRepository.markAllAsRead(userId);
        log.info("Marked {} notifications as read for user: {}", count, userId);
        return count;
    }

    /**
     * 删除已读通知
     */
    @Transactional
    public int deleteReadNotifications(String userId) {
        int count = notificationRepository.deleteReadNotifications(userId);
        log.info("Deleted {} read notifications for user: {}", count, userId);
        return count;
    }

    /**
     * 转换为NotificationDto
     */
    private NotificationDto convertToNotificationDto(Notification notification) {
        String senderName = null;
        if (notification.getSenderId() != null) {
            User sender = userRepository.findByUsername(notification.getSenderId()).orElse(null);
            if (sender != null) {
                senderName = sender.getFirstName() + " " + sender.getLastName();
            }
        }

        return NotificationDto.builder()
                .id(notification.getId())
                .userId(notification.getUserId())
                .notificationType(notification.getNotificationType())
                .title(notification.getTitle())
                .content(notification.getContent())
                .resourceId(notification.getResourceId())
                .resourceType(notification.getResourceType())
                .isRead(notification.getIsRead())
                .readAt(notification.getReadAt())
                .senderId(notification.getSenderId())
                .senderName(senderName)
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
