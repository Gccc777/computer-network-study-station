package com.learning.platform.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 章节阶段测试提交请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChapterQuizSubmitRequest {

    @NotBlank(message = "课程ID不能为空")
    private String courseId;

    @NotBlank(message = "章节ID不能为空")
    private String chapterId;

    private String chapterTitle;

    @NotNull(message = "题目总数不能为空")
    @Min(value = 1, message = "题目总数至少为1")
    private Integer totalQuestions;

    @NotNull(message = "答对题数不能为空")
    @Min(value = 0, message = "答对题数不能为负")
    private Integer correctCount;

    @NotNull(message = "分数不能为空")
    @Min(value = 0, message = "分数不能小于0")
    @Max(value = 100, message = "分数不能大于100")
    private Integer score;

    @Min(value = 0, message = "答题用时不能为负")
    private Integer timeSpent;
}