package com.learning.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

/**
 * 提交测验答案请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmitQuizRequest {
    
    @NotBlank(message = "测验ID不能为空")
    private String quizId;
    
    @NotNull(message = "答案列表不能为空")
    private List<AnswerItem> answers;
    
    private Integer timeSpent;  // 答题用时(秒)
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnswerItem {
        @NotBlank(message = "题目ID不能为空")
        private String questionId;
        
        private String answer;
        
        private Integer timeSpent;  // 单题用时(秒)
    }
}
