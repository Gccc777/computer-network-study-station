package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 课程进度DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseProgressDto {
    
    /**
     * 课程ID
     */
    private String courseId;
    
    /**
     * 课程名称
     */
    private String courseName;
    
    /**
     * 总进度 (0-100)
     */
    private Integer progress;
    
    /**
     * 已完成章节数
     */
    private Integer completedChapters;
    
    /**
     * 总章节数
     */
    private Integer totalChapters;
    
    /**
     * 学习时长(秒)
     */
    private Integer studyTime;
}
