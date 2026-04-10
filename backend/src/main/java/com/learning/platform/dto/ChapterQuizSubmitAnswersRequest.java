package com.learning.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 章节阶段测试答案提交请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChapterQuizSubmitAnswersRequest {

    @NotBlank(message = "课程ID不能为空")
    private String courseId;

    @NotBlank(message = "章节ID不能为空")
    private String chapterId;

    private String chapterTitle;

    @NotEmpty(message = "答案列表不能为空")
    private List<AnswerItem> answers;

    private Integer timeSpent;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnswerItem {
        @NotBlank(message = "题目ID不能为空")
        private String questionId;

        private String answer;
    }
}
