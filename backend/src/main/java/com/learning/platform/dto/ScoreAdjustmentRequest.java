package com.learning.platform.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分数调整请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScoreAdjustmentRequest {

    /**
     * 新分数
     */
    @NotNull(message = "分数不能为空")
    @Min(value = 0, message = "分数不能小于0")
    @Max(value = 100, message = "分数不能大于100")
    private Double newScore;

    /**
     * 调整原因
     */
    private String reason;

    /**
     * 新的反馈(可选)
     */
    private String newFeedback;
}
