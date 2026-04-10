package com.learning.platform.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * 提交实验报告请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmitExperimentReportRequest {
    
    @NotBlank(message = "实验ID不能为空")
    private String experimentId;
    
    private String reportContent;
    
    /**
     * 是否为草稿保存
     */
    private Boolean isDraft;
}
