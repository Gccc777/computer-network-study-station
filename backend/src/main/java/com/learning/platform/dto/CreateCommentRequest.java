package com.learning.platform.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * 创建评论请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCommentRequest {
    
    @NotBlank(message = "评论内容不能为空")
    private String content;
    
    private String parentId;  // 回复的父评论ID(可选)
}
