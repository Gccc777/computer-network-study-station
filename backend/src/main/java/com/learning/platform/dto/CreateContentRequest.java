package com.learning.platform.dto;

import com.learning.platform.enums.ContentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

/**
 * 创建内容请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateContentRequest {
    
    @NotBlank(message = "内容标题不能为空")
    private String title;
    
    @NotNull(message = "内容类型不能为空")
    private ContentType contentType;
    
    private String textContent;
    
    private String mediaUrl;
    
    private String mediaOriginalName;
    
    private Long mediaSize;
    
    private String mediaMimeType;
    
    private String description;
    
    private Integer orderIndex;
    
    @Positive(message = "时长必须为正数")
    private Integer durationMinutes;
    
    private Boolean required;
    
    private String metadata;
}
