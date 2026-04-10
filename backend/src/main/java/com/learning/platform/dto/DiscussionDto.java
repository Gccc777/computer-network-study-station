package com.learning.platform.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 讨论帖DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiscussionDto {
    private String id;
    private String title;
    private String content;
    private String chapterId;
    private String authorId;
    private String authorName;
    private String authorAvatar;
    private Integer viewCount;
    private Boolean pinned;
    private Boolean resolved;
    private Boolean closed;
    private String knowledgeNodeId;
    private String tags;
    private Integer commentCount;
    private List<CommentDto> comments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
