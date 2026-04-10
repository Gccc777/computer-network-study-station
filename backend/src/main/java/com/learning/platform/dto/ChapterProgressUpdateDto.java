package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 章节进度更新DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChapterProgressUpdateDto {
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 课程ID
     */
    private String courseId;
    
    /**
     * 章节ID
     */
    private String chapterId;
    
    /**
     * 进度 (0-100)
     */
    private Integer progress;
    
    /**
     * 是否完成
     */
    private Boolean completed;
}
