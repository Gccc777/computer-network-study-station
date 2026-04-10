package com.learning.platform.dto;

import lombok.*;

import java.util.List;

/**
 * 学习路径DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LearningPathDto {

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 目标节点ID列表
     */
    private List<String> targetNodeIds;

    /**
     * 推荐的学习路径节点
     */
    private List<PathNodeDto> pathNodes;

    /**
     * 总预计学习时间(分钟)
     */
    private Integer totalEstimatedTime;

    /**
     * 路径节点数量
     */
    private Integer nodeCount;

    /**
     * 路径节点DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PathNodeDto {
        private String nodeId;
        private String title;
        private String description;
        private String difficulty;
        private Integer estimatedTime;
        private Integer orderInPath;
        private Boolean completed;
        private Integer progress;
        private Boolean isTarget;
    }
}
