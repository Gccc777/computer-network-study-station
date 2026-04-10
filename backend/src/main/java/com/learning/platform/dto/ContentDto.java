package com.learning.platform.dto;

import com.learning.platform.enums.ContentType;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 内容DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentDto {
    private String id;
    private String title;
    private ContentType contentType;
    private String chapterId;
    private String textContent;
    private String mediaUrl;
    private String mediaOriginalName;
    private Long mediaSize;
    private String mediaMimeType;
    private String description;
    private Integer orderIndex;
    private Integer durationMinutes;
    private Boolean required;
    private String metadata;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
