package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentChapterMasteryDto {
    private String userId;
    private String username;
    private String courseId;
    private String chapterId;
    private String chapterTitle;
    private Integer latestScore;
    private Integer bestScore;
    private Integer attemptCount;
    private Integer consecutivePassCount;
    private Integer consecutiveFailCount;
    private String masteryStatus;
    private Boolean weak;
    private Integer passThreshold;
    private LocalDateTime lastAttemptAt;
    private LocalDateTime firstWeakAt;
    private LocalDateTime weakResolvedAt;
    private Boolean reachedByRetest;
}
