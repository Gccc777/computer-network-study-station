package com.learning.platform.dto;

import com.learning.platform.enums.QuestionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

/**
 * 创建题目请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateQuestionRequest {
    
    @NotNull(message = "题目类型不能为空")
    private QuestionType questionType;
    
    @NotBlank(message = "题目内容不能为空")
    private String questionText;
    
    private String options;  // JSON格式
    
    @NotBlank(message = "正确答案不能为空")
    private String correctAnswer;
    
    private String explanation;
    
    @Positive(message = "分值必须为正数")
    private Integer score;
    
    private Integer orderIndex;
    
    private String knowledgeNodeId;
    
    private Integer difficultyLevel;
}
