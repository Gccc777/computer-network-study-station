package com.learning.platform.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentDto {
    private String id;
    private String content;
    private String discussionId;
    private String authorId;
    private String authorName;
    private String authorAvatar;
    private String authorRole;
    private String parentId;
    private Integer likeCount;
    private Boolean isBestAnswer;
    private Boolean teacherApproved;
    private List<CommentDto> replies;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
