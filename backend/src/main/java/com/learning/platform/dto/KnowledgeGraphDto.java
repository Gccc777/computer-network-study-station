package com.learning.platform.dto;

import lombok.*;

import java.util.List;

/**
 * 知识图谱DTO (用于前端可视化)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeGraphDto {

    /**
     * 课程ID
     */
    private String courseId;

    /**
     * 课程名称
     */
    private String courseName;

    /**
     * 所有节点
     */
    private List<GraphNodeDto> nodes;

    /**
     * 所有边(关系)
     */
    private List<GraphEdgeDto> edges;

    /**
     * 图谱节点DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GraphNodeDto {
        private String id;
        private String label;
        private String description;
        private String nodeType;
        private String moduleType;
        private String difficulty;
        private Integer estimatedTime;
        private Integer orderIndex;
        private Boolean completed;
        private Integer progress;
    }

    /**
     * 图谱边DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GraphEdgeDto {
        private String id;
        private String source;
        private String target;
        private String type;  // PREREQUISITE, RELATED, PART_OF
    }
}
