package com.learning.platform.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * 创建讨论帖请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateDiscussionRequest {
    
    @NotBlank(message = "标题不能为空")
    private String title;
    
    @NotBlank(message = "内容不能为空")
    private String content;
    
    private String knowledgeNodeId;
    
    private String tags;  // JSON格式
}
