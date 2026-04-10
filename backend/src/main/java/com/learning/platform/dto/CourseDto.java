package com.learning.platform.dto;

import com.learning.platform.enums.CourseStatus;
import com.learning.platform.enums.ModuleType;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 课程DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseDto {
    private String id;
    private String title;
    private String description;
    private String coverImage;
    private ModuleType moduleType;
    private CourseStatus status;
    private String instructorId;
    private String instructorName;
    private Integer estimatedHours;
    private Integer orderIndex;
    private Integer chapterCount;
    private List<ChapterDto> chapters;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
