package com.learning.platform.dto;

import com.learning.platform.enums.NotificationType;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 通知DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {
    private String id;
    private String userId;
    private NotificationType notificationType;
    private String title;
    private String content;
    private String resourceId;
    private String resourceType;
    private Boolean isRead;
    private LocalDateTime readAt;
    private String senderId;
    private String senderName;
    private LocalDateTime createdAt;
}
