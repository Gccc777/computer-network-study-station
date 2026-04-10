package com.learning.platform.controller;

import com.learning.platform.common.ApiResponse;
import com.learning.platform.dto.*;
import com.learning.platform.enums.ModuleType;
import com.learning.platform.service.KnowledgeGraphService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 知识图谱控制器
 */
@RestController
@RequestMapping("/v1/knowledge-graph")
@RequiredArgsConstructor
@Tag(name = "知识图谱", description = "知识图谱管理和查询接口")
public class KnowledgeGraphController {

    private final KnowledgeGraphService knowledgeGraphService;

    // ==================== 知识图谱查询接口 ====================

    @GetMapping("/{courseId}")
    @Operation(summary = "获取课程知识图谱", description = "获取指定课程的完整知识图谱结构")
    public ResponseEntity<ApiResponse<KnowledgeGraphDto>> getKnowledgeGraph(
            @PathVariable String courseId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        KnowledgeGraphDto graph;
        if (userDetails != null) {
            graph = knowledgeGraphService.getKnowledgeGraphWithProgress(courseId, userDetails.getUsername());
        } else {
            graph = knowledgeGraphService.getKnowledgeGraph(courseId);
        }
        return ResponseEntity.ok(ApiResponse.success(graph));
    }

    @GetMapping("/{courseId}/module/{moduleType}")
    @Operation(summary = "按模块获取知识图谱", description = "获取指定课程指定模块的知识图谱")
    public ResponseEntity<ApiResponse<KnowledgeGraphDto>> getKnowledgeGraphByModule(
            @PathVariable String courseId,
            @PathVariable ModuleType moduleType) {
        
        KnowledgeGraphDto graph = knowledgeGraphService.getKnowledgeGraphByModule(courseId, moduleType);
        return ResponseEntity.ok(ApiResponse.success(graph));
    }

    // ==================== 知识节点接口 ====================

    @GetMapping("/nodes/{nodeId}")
    @Operation(summary = "获取节点详情", description = "获取指定知识节点的详细信息")
    public ResponseEntity<ApiResponse<KnowledgeNodeDto>> getNodeDetails(
            @PathVariable String nodeId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        KnowledgeNodeDto node;
        if (userDetails != null) {
            node = knowledgeGraphService.getNodeDetailsWithProgress(nodeId, userDetails.getUsername());
        } else {
            node = knowledgeGraphService.getNodeDetails(nodeId);
        }
        return ResponseEntity.ok(ApiResponse.success(node));
    }

    @PostMapping("/nodes")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @Operation(summary = "创建知识节点", description = "创建新的知识节点(仅教师和管理员)")
    public ResponseEntity<ApiResponse<KnowledgeNodeDto>> createNode(
            @Valid @RequestBody KnowledgeNodeDto nodeDto) {
        
        KnowledgeNodeDto created = knowledgeGraphService.createNode(nodeDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "节点创建成功"));
    }

    @PutMapping("/nodes/{nodeId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @Operation(summary = "更新知识节点", description = "更新指定知识节点(仅教师和管理员)")
    public ResponseEntity<ApiResponse<KnowledgeNodeDto>> updateNode(
            @PathVariable String nodeId,
            @Valid @RequestBody KnowledgeNodeDto nodeDto) {
        
        KnowledgeNodeDto updated = knowledgeGraphService.updateNode(nodeId, nodeDto);
        return ResponseEntity.ok(ApiResponse.success(updated, "节点更新成功"));
    }

    @DeleteMapping("/nodes/{nodeId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @Operation(summary = "删除知识节点", description = "删除指定知识节点及其关系(仅教师和管理员)")
    public ResponseEntity<ApiResponse<Void>> deleteNode(@PathVariable String nodeId) {
        knowledgeGraphService.deleteNode(nodeId);
        return ResponseEntity.ok(ApiResponse.success(null, "节点删除成功"));
    }

    @GetMapping("/nodes/{nodeId}/prerequisites")
    @Operation(summary = "获取前置知识点", description = "获取指定节点的前置知识点列表")
    public ResponseEntity<ApiResponse<List<KnowledgeNodeDto>>> getPrerequisites(
            @PathVariable String nodeId) {
        
        List<KnowledgeNodeDto> prerequisites = knowledgeGraphService.getPrerequisites(nodeId);
        return ResponseEntity.ok(ApiResponse.success(prerequisites));
    }

    @GetMapping("/nodes/{nodeId}/related")
    @Operation(summary = "获取相关知识点", description = "获取指定节点的相关知识点列表")
    public ResponseEntity<ApiResponse<List<KnowledgeNodeDto>>> getRelatedNodes(
            @PathVariable String nodeId) {
        
        List<KnowledgeNodeDto> relatedNodes = knowledgeGraphService.getRelatedNodes(nodeId);
        return ResponseEntity.ok(ApiResponse.success(relatedNodes));
    }

    // ==================== 学习路径接口 ====================

    @PostMapping("/learning-path")
    @Operation(summary = "生成个性化学习路径", description = "根据目标节点生成个性化学习路径")
    public ResponseEntity<ApiResponse<LearningPathDto>> generateLearningPath(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody @Parameter(description = "目标节点ID列表") List<String> targetNodeIds) {
        
        LearningPathDto path = knowledgeGraphService.generatePersonalizedPath(
                userDetails.getUsername(), targetNodeIds);
        return ResponseEntity.ok(ApiResponse.success(path));
    }

    @GetMapping("/path/{startNodeId}/{endNodeId}")
    @Operation(summary = "计算最短学习路径", description = "计算两个节点之间的最短学习路径")
    public ResponseEntity<ApiResponse<List<KnowledgeNodeDto>>> findShortestPath(
            @PathVariable String startNodeId,
            @PathVariable String endNodeId) {
        
        List<KnowledgeNodeDto> path = knowledgeGraphService.findShortestPath(startNodeId, endNodeId);
        return ResponseEntity.ok(ApiResponse.success(path));
    }

    // ==================== 学习进度接口 ====================

    @PostMapping("/progress")
    @Operation(summary = "更新学习进度", description = "更新用户在指定节点的学习进度")
    public ResponseEntity<ApiResponse<UserLearningProgressDto>> updateProgress(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String nodeId,
            @RequestParam(required = false) Integer progress,
            @RequestParam(required = false) Integer timeSpent) {
        
        UserLearningProgressDto updated = knowledgeGraphService.updateLearningProgress(
                userDetails.getUsername(), nodeId, progress, timeSpent);
        return ResponseEntity.ok(ApiResponse.success(updated, "学习进度更新成功"));
    }

    @GetMapping("/progress")
    @Operation(summary = "获取用户学习进度", description = "获取当前用户的所有学习进度")
    public ResponseEntity<ApiResponse<List<UserLearningProgressDto>>> getUserProgress(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        List<UserLearningProgressDto> progressList = knowledgeGraphService.getUserProgress(
                userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(progressList));
    }

    // ==================== 搜索接口 ====================

    @GetMapping("/search")
    @Operation(summary = "搜索知识节点", description = "根据关键词搜索知识节点")
    public ResponseEntity<ApiResponse<List<KnowledgeNodeDto>>> searchNodes(
            @RequestParam String keyword) {
        
        List<KnowledgeNodeDto> nodes = knowledgeGraphService.searchNodes(keyword);
        return ResponseEntity.ok(ApiResponse.success(nodes));
    }

    // ==================== 关系管理接口 ====================

    @PostMapping("/relationships")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @Operation(summary = "创建节点关系", description = "创建两个节点之间的关系(仅教师和管理员)")
    public ResponseEntity<ApiResponse<Void>> createRelationship(
            @RequestParam String fromNodeId,
            @RequestParam String toNodeId,
            @RequestParam @Parameter(description = "关系类型: PREREQUISITE, RELATED, PART_OF") String relationshipType) {
        
        knowledgeGraphService.createRelationship(fromNodeId, toNodeId, relationshipType);
        return ResponseEntity.ok(ApiResponse.success(null, "关系创建成功"));
    }
}
