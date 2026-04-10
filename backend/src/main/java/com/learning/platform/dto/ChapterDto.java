package com.learning.platform.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 章节DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChapterDto {
    private String id;
    private String title;
    private String description;
    private String courseId;
    private String knowledgeNodeId;
    private Integer orderIndex;
    private Integer estimatedMinutes;
    private Boolean requiresPrevious;
    private Integer contentCount;
    private List<ContentDto> contents;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
