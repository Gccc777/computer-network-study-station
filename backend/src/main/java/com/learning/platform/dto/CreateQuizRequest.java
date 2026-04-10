package com.learning.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.*;

/**
 * 创建测验请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateQuizRequest {
    
    @NotBlank(message = "测验标题不能为空")
    private String title;
    
    private String description;
    
    @Positive(message = "时间限制必须为正数")
    private Integer timeLimit;
    
    private Integer passingScore;
    
    private Boolean allowRetry;
    
    @Positive(message = "最大尝试次数必须为正数")
    private Integer maxAttempts;
    
    private Boolean showAnswers;
}
