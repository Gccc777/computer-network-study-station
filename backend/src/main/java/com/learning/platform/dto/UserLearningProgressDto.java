package com.learning.platform.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 用户学习进度DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLearningProgressDto {

    private String id;

    @NotBlank(message = "用户ID不能为空")
    private String userId;

    @NotBlank(message = "节点ID不能为空")
    private String nodeId;

    @Min(value = 0, message = "进度不能小于0")
    @Max(value = 100, message = "进度不能大于100")
    private Integer progress;

    private Integer timeSpent;

    private Boolean completed;

    private LocalDateTime lastAccessed;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
