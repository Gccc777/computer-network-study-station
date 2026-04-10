package com.learning.platform.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * 教师复查评分请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherReviewRequest {
    
    @NotNull(message = "最终评分不能为空")
    @Min(value = 0, message = "评分不能小于0")
    @Max(value = 100, message = "评分不能大于100")
    private Double finalScore;
    
    private String teacherFeedback;
    
    /**
     * 调整原因(可选)
     */
    private String reason;
}
