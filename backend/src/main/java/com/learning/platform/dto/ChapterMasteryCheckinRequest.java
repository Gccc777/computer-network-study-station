package com.learning.platform.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChapterMasteryCheckinRequest {

    @NotBlank(message = "课程ID不能为空")
    private String courseId;

    @NotBlank(message = "章节ID不能为空")
    private String chapterId;

    private String chapterTitle;

    @NotEmpty(message = "知识点自评列表不能为空")
    @Valid
    private List<KnowledgeSelfAssessmentItem> assessments;

    private Integer timeSpent;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KnowledgeSelfAssessmentItem {
        @NotBlank(message = "知识点不能为空")
        private String knowledgePoint;

        @Min(value = 1, message = "掌握程度最小为1")
        @Max(value = 4, message = "掌握程度最大为4")
        private Integer masteryLevel;
    }
}
