package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 教师端章节阶段测试看板数据
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChapterQuizOverviewDto {
    private String chapterId;
    private String chapterTitle;
    private Integer attemptCount;
    private Integer participantCount;
    private Double averageScore;
    private Double passRate;
    private Integer lowScoreCount;
    private LocalDateTime latestSubmitAt;
}