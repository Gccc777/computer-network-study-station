package com.learning.platform.dto;

import com.learning.platform.enums.DifficultyLevel;
import com.learning.platform.enums.ModuleType;
import com.learning.platform.enums.NodeType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.util.List;

/**
 * 知识节点DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeNodeDto {

    private Long id;

    @NotBlank(message = "节点ID不能为空")
    private String nodeId;

    @NotBlank(message = "标题不能为空")
    private String title;

    private String description;

    @NotNull(message = "节点类型不能为空")
    private NodeType nodeType;

    @NotBlank(message = "课程ID不能为空")
    private String courseId;

    @NotNull(message = "模块类型不能为空")
    private ModuleType moduleType;

    @NotNull(message = "难度级别不能为空")
    private DifficultyLevel difficulty;

    @Positive(message = "预计学习时间必须为正数")
    private Integer estimatedTime;

    private Integer orderIndex;

    private List<String> resourceUrls;

    private List<String> prerequisiteNodeIds;

    private List<String> relatedNodeIds;

    private String parentNodeId;
}
