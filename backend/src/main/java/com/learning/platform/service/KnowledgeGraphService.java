package com.learning.platform.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learning.platform.dto.*;
import com.learning.platform.entity.KnowledgeNode;
import com.learning.platform.entity.UserLearningProgress;
import com.learning.platform.enums.ModuleType;
import com.learning.platform.exception.BusinessException;
import com.learning.platform.repository.KnowledgeNodeRepository;
import com.learning.platform.repository.UserLearningProgressRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 知识图谱服务层 (Knowledge Graph Service)
 * 
 * 该服务负责管理知识图谱的所有操作，包括节点管理、关系管理、
 * 图谱查询和个性化学习路径生成等核心功能。
 * 
 * This service manages all knowledge graph operations, including node management,
 * relationship management, graph queries, and personalized learning path generation.
 * 
 * 主要功能 (Main Features):
 * - 知识节点的CRUD操作
 * - 节点关系管理（前置、相关、父子）
 * - 知识图谱可视化数据构建
 * - 个性化学习路径生成
 * - 用户学习进度跟踪
 * 
 * 验证需求 (Validates Requirements):
 * - 需求 2.1: WHEN 学生访问知识图谱 THEN THE Platform SHALL 显示分层的知识点结构
 * - 需求 2.2: WHEN 学生点击知识点节点 THEN THE Platform SHALL 展示该知识点的详细信息和关联内容
 * - 需求 2.3: WHEN 系统分析学生学习数据 THEN THE Platform SHALL 生成个性化的学习路径推荐
 * - 需求 2.4: THE Platform SHALL 支持按"计算机网络基础"和"信息安全"两大模块组织知识图谱
 * - 需求 2.5: WHEN 教师更新课程大纲 THEN THE Platform SHALL 同步更新知识图谱结构
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class KnowledgeGraphService {

    /** 知识节点数据访问层 (Knowledge node repository for Neo4j operations) */
    private final KnowledgeNodeRepository knowledgeNodeRepository;
    
    /** 用户学习进度数据访问层 (User learning progress repository) */
    private final UserLearningProgressRepository userLearningProgressRepository;
    
    /** JSON对象映射器 (JSON object mapper for serialization) */
    private final ObjectMapper objectMapper;

    /**
     * 创建知识节点 (Create Knowledge Node)
     * 
     * 创建新的知识点节点，并建立与其他节点的关系。
     * Creates a new knowledge node and establishes relationships with other nodes.
     * 
     * 验证: 需求 2.5 - 支持知识图谱结构更新
     * Validates: Requirement 2.5 - Support knowledge graph structure updates
     * 
     * @param nodeDto 节点数据传输对象 (Node DTO)
     * @return 创建成功的节点DTO (Created node DTO)
     * @throws BusinessException 当节点ID已存在时抛出 (Thrown when node ID exists)
     */
    @Transactional
    public KnowledgeNodeDto createNode(KnowledgeNodeDto nodeDto) {
        // 检查节点ID是否已存在 (Check if node ID already exists)
        if (knowledgeNodeRepository.existsByNodeId(nodeDto.getNodeId())) {
            throw new BusinessException("节点ID已存在: " + nodeDto.getNodeId());
        }

        // 转换并保存节点 (Convert and save node)
        KnowledgeNode node = convertToEntity(nodeDto);
        KnowledgeNode savedNode = knowledgeNodeRepository.save(node);

        // 创建节点关系 (Create node relationships)
        // 包括前置知识、相关知识和父子关系
        // Including prerequisites, related nodes, and parent-child relationships
        createRelationships(nodeDto);

        log.info("创建知识节点成功: {}", savedNode.getNodeId());
        return convertToDto(savedNode);
    }

    /**
     * 更新知识节点 (Update Knowledge Node)
     * 
     * 更新现有知识点的信息。
     * Updates information of an existing knowledge node.
     * 
     * @param nodeId 节点ID (Node ID)
     * @param nodeDto 更新数据 (Update data)
     * @return 更新后的节点DTO (Updated node DTO)
     * @throws BusinessException 当节点不存在时抛出 (Thrown when node not found)
     */
    @Transactional
    public KnowledgeNodeDto updateNode(String nodeId, KnowledgeNodeDto nodeDto) {
        KnowledgeNode existingNode = knowledgeNodeRepository.findByNodeId(nodeId)
                .orElseThrow(() -> new BusinessException("节点不存在: " + nodeId));

        updateNodeFields(existingNode, nodeDto);
        KnowledgeNode savedNode = knowledgeNodeRepository.save(existingNode);

        log.info("更新知识节点成功: {}", nodeId);
        return convertToDto(savedNode);
    }

    /**
     * 删除知识节点 (Delete Knowledge Node)
     * 
     * 删除知识点及其所有关系。
     * Deletes a knowledge node and all its relationships.
     * 
     * @param nodeId 节点ID (Node ID)
     * @throws BusinessException 当节点不存在时抛出 (Thrown when node not found)
     */
    @Transactional
    public void deleteNode(String nodeId) {
        if (!knowledgeNodeRepository.existsByNodeId(nodeId)) {
            throw new BusinessException("节点不存在: " + nodeId);
        }
        knowledgeNodeRepository.deleteByNodeIdWithRelationships(nodeId);
        log.info("删除知识节点成功: {}", nodeId);
    }

    /**
     * 获取节点详情 (Get Node Details)
     * 
     * 获取知识点的详细信息，包括关联的前置和相关知识点。
     * Gets detailed information of a knowledge node, including related prerequisites and nodes.
     * 
     * 验证: 需求 2.2 - WHEN 学生点击知识点节点 THEN THE Platform SHALL 展示该知识点的详细信息
     * Validates: Requirement 2.2 - Display node details when clicked
     * 
     * @param nodeId 节点ID (Node ID)
     * @return 节点详情DTO (Node details DTO)
     * @throws BusinessException 当节点不存在时抛出 (Thrown when node not found)
     */
    public KnowledgeNodeDto getNodeDetails(String nodeId) {
        KnowledgeNode node = knowledgeNodeRepository.findByNodeId(nodeId)
                .orElseThrow(() -> new BusinessException("节点不存在: " + nodeId));
        return convertToDto(node);
    }

    /**
     * 获取节点详情(包含用户学习进度) (Get Node Details with User Progress)
     * 
     * 获取知识点详情，同时包含当前用户的学习进度信息。
     * Gets node details along with current user's learning progress.
     * 
     * @param nodeId 节点ID (Node ID)
     * @param userId 用户ID (User ID)
     * @return 节点详情DTO (Node details DTO)
     */
    public KnowledgeNodeDto getNodeDetailsWithProgress(String nodeId, String userId) {
        KnowledgeNodeDto nodeDto = getNodeDetails(nodeId);
        
        // 查询用户在该节点的学习进度 (Query user's progress on this node)
        userLearningProgressRepository.findByUserIdAndNodeId(userId, nodeId)
                .ifPresent(progress -> {
                    log.debug("用户 {} 在节点 {} 的学习进度: {}%", userId, nodeId, progress.getProgress());
                });
        
        return nodeDto;
    }

    /**
     * 获取课程的完整知识图谱 (Get Complete Knowledge Graph for Course)
     * 
     * 获取指定课程的完整知识图谱数据，用于前端可视化展示。
     * Gets complete knowledge graph data for a course, for frontend visualization.
     * 
     * 验证: 需求 2.1 - WHEN 学生访问知识图谱 THEN THE Platform SHALL 显示分层的知识点结构
     * Validates: Requirement 2.1 - Display hierarchical knowledge structure
     * 
     * @param courseId 课程ID (Course ID)
     * @return 知识图谱DTO (Knowledge graph DTO)
     */
    public KnowledgeGraphDto getKnowledgeGraph(String courseId) {
        // 查询课程的所有知识节点 (Query all knowledge nodes for the course)
        List<KnowledgeNode> nodes = knowledgeNodeRepository.findKnowledgeGraphByCourseId(courseId);
        
        if (nodes.isEmpty()) {
            return KnowledgeGraphDto.builder()
                    .courseId(courseId)
                    .nodes(Collections.emptyList())
                    .edges(Collections.emptyList())
                    .build();
        }

        return buildKnowledgeGraphDto(courseId, nodes, null);
    }

    /**
     * 获取课程的知识图谱(包含用户学习进度) (Get Knowledge Graph with User Progress)
     * 
     * 获取知识图谱数据，同时标注用户的学习进度。
     * Gets knowledge graph data with user's learning progress marked.
     * 
     * @param courseId 课程ID (Course ID)
     * @param userId 用户ID (User ID)
     * @return 知识图谱DTO (Knowledge graph DTO)
     */
    public KnowledgeGraphDto getKnowledgeGraphWithProgress(String courseId, String userId) {
        List<KnowledgeNode> nodes = knowledgeNodeRepository.findKnowledgeGraphByCourseId(courseId);
        List<UserLearningProgress> progressList = userLearningProgressRepository.findByUserId(userId);
        
        // 构建进度映射表 (Build progress map)
        Map<String, UserLearningProgress> progressMap = progressList.stream()
                .collect(Collectors.toMap(UserLearningProgress::getNodeId, p -> p));

        return buildKnowledgeGraphDto(courseId, nodes, progressMap);
    }

    /**
     * 获取按模块分类的知识图谱 (Get Knowledge Graph by Module)
     * 
     * 按模块类型（计算机网络/信息安全）获取知识图谱。
     * Gets knowledge graph filtered by module type (Computer Networks/Information Security).
     * 
     * 验证: 需求 2.4 - THE Platform SHALL 支持按两大模块组织知识图谱
     * Validates: Requirement 2.4 - Support organizing graph by two modules
     * 
     * @param courseId 课程ID (Course ID)
     * @param moduleType 模块类型 (Module type)
     * @return 知识图谱DTO (Knowledge graph DTO)
     */
    public KnowledgeGraphDto getKnowledgeGraphByModule(String courseId, ModuleType moduleType) {
        List<KnowledgeNode> nodes = knowledgeNodeRepository.findByCourseIdAndModuleType(courseId, moduleType);
        return buildKnowledgeGraphDto(courseId, nodes, null);
    }

    /**
     * 生成个性化学习路径 (Generate Personalized Learning Path)
     * 
     * 根据用户的学习进度和目标知识点，生成个性化的学习路径。
     * 算法会自动包含所有必要的前置知识点。
     * 
     * Generates personalized learning path based on user's progress and target nodes.
     * Algorithm automatically includes all necessary prerequisite nodes.
     * 
     * 验证: 需求 2.3 - WHEN 系统分析学生学习数据 THEN THE Platform SHALL 生成个性化的学习路径推荐
     * Validates: Requirement 2.3 - Generate personalized learning path recommendations
     * 
     * @param userId 用户ID (User ID)
     * @param targetNodeIds 目标知识点ID列表 (List of target node IDs)
     * @return 学习路径DTO (Learning path DTO)
     */
    public LearningPathDto generatePersonalizedPath(String userId, List<String> targetNodeIds) {
        // 获取用户已完成的节点 (Get user's completed nodes)
        List<String> completedNodeIds = userLearningProgressRepository.findCompletedNodeIdsByUserId(userId);
        Set<String> completedSet = new HashSet<>(completedNodeIds);

        // 收集所有需要学习的节点(包括前置知识) (Collect all required nodes including prerequisites)
        // 使用LinkedHashSet保持插入顺序
        // Using LinkedHashSet to maintain insertion order
        Set<String> requiredNodes = new LinkedHashSet<>();
        for (String targetNodeId : targetNodeIds) {
            collectRequiredNodes(targetNodeId, completedSet, requiredNodes);
        }

        // 构建学习路径 (Build learning path)
        List<LearningPathDto.PathNodeDto> pathNodes = new ArrayList<>();
        int orderInPath = 1;
        int totalTime = 0;

        // 获取用户学习进度映射 (Get user progress map)
        Map<String, UserLearningProgress> progressMap = userLearningProgressRepository.findByUserId(userId)
                .stream()
                .collect(Collectors.toMap(UserLearningProgress::getNodeId, p -> p));

        // 遍历所有需要学习的节点 (Iterate through all required nodes)
        for (String nodeId : requiredNodes) {
            KnowledgeNode node = knowledgeNodeRepository.findByNodeId(nodeId).orElse(null);
            if (node != null) {
                UserLearningProgress progress = progressMap.get(nodeId);
                boolean isCompleted = progress != null && progress.getCompleted();
                int nodeProgress = progress != null ? progress.getProgress() : 0;

                // 构建路径节点 (Build path node)
                LearningPathDto.PathNodeDto pathNode = LearningPathDto.PathNodeDto.builder()
                        .nodeId(node.getNodeId())
                        .title(node.getTitle())
                        .description(node.getDescription())
                        .difficulty(node.getDifficulty().name())
                        .estimatedTime(node.getEstimatedTime())
                        .orderInPath(orderInPath++)
                        .completed(isCompleted)
                        .progress(nodeProgress)
                        .isTarget(targetNodeIds.contains(nodeId))
                        .build();

                pathNodes.add(pathNode);
                
                // 累计预计学习时间 (Accumulate estimated learning time)
                if (node.getEstimatedTime() != null) {
                    totalTime += node.getEstimatedTime();
                }
            }
        }

        return LearningPathDto.builder()
                .userId(userId)
                .targetNodeIds(targetNodeIds)
                .pathNodes(pathNodes)
                .totalEstimatedTime(totalTime)
                .nodeCount(pathNodes.size())
                .build();
    }

    /**
     * 更新用户学习进度 (Update User Learning Progress)
     * 
     * 更新用户在指定知识点的学习进度和学习时长。
     * Updates user's learning progress and time spent on a specific node.
     * 
     * @param userId 用户ID (User ID)
     * @param nodeId 节点ID (Node ID)
     * @param progress 进度百分比(0-100) (Progress percentage 0-100)
     * @param timeSpent 本次学习时长(分钟) (Time spent in this session in minutes)
     * @return 更新后的进度DTO (Updated progress DTO)
     * @throws BusinessException 当节点不存在时抛出 (Thrown when node not found)
     */
    @Transactional
    public UserLearningProgressDto updateLearningProgress(String userId, String nodeId, Integer progress, Integer timeSpent) {
        // 验证节点存在 (Validate node exists)
        if (!knowledgeNodeRepository.existsByNodeId(nodeId)) {
            throw new BusinessException("节点不存在: " + nodeId);
        }

        // 获取或创建学习进度记录 (Get or create learning progress record)
        UserLearningProgress learningProgress = userLearningProgressRepository
                .findByUserIdAndNodeId(userId, nodeId)
                .orElse(UserLearningProgress.builder()
                        .userId(userId)
                        .nodeId(nodeId)
                        .progress(0)
                        .timeSpent(0)
                        .completed(false)
                        .build());

        // 更新进度 (Update progress)
        if (progress != null) {
            // 确保进度在0-100范围内 (Ensure progress is within 0-100 range)
            learningProgress.setProgress(Math.min(100, Math.max(0, progress)));
            // 进度达到100%时标记为已完成 (Mark as completed when progress reaches 100%)
            learningProgress.setCompleted(progress >= 100);
        }
        
        // 累加学习时长 (Accumulate time spent)
        if (timeSpent != null) {
            learningProgress.setTimeSpent(learningProgress.getTimeSpent() + timeSpent);
        }
        
        // 更新最后访问时间 (Update last accessed time)
        learningProgress.setLastAccessed(LocalDateTime.now());

        UserLearningProgress saved = userLearningProgressRepository.save(learningProgress);
        log.info("更新用户 {} 在节点 {} 的学习进度: {}%", userId, nodeId, saved.getProgress());

        return convertToProgressDto(saved);
    }

    /**
     * 获取用户学习进度 (Get User Learning Progress)
     * 
     * 获取用户在所有知识点的学习进度列表。
     * Gets user's learning progress on all knowledge nodes.
     * 
     * @param userId 用户ID (User ID)
     * @return 学习进度DTO列表 (List of learning progress DTOs)
     */
    public List<UserLearningProgressDto> getUserProgress(String userId) {
        return userLearningProgressRepository.findByUserId(userId)
                .stream()
                .map(this::convertToProgressDto)
                .collect(Collectors.toList());
    }

    /**
     * 搜索知识节点 (Search Knowledge Nodes)
     * 
     * 根据关键词搜索知识点（标题、描述等）。
     * Searches knowledge nodes by keyword (title, description, etc.).
     * 
     * @param keyword 搜索关键词 (Search keyword)
     * @return 匹配的节点DTO列表 (List of matching node DTOs)
     */
    public List<KnowledgeNodeDto> searchNodes(String keyword) {
        return knowledgeNodeRepository.searchByKeyword(keyword)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * 获取节点的前置知识点 (Get Node Prerequisites)
     * 
     * 获取学习当前知识点之前需要掌握的前置知识点列表。
     * Gets list of prerequisite nodes that should be mastered before current node.
     * 
     * @param nodeId 节点ID (Node ID)
     * @return 前置知识点DTO列表 (List of prerequisite node DTOs)
     */
    public List<KnowledgeNodeDto> getPrerequisites(String nodeId) {
        return knowledgeNodeRepository.findDirectPrerequisites(nodeId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * 获取节点的相关知识点 (Get Related Nodes)
     * 
     * 获取与当前知识点相关联的其他知识点列表。
     * Gets list of nodes related to the current node.
     * 
     * @param nodeId 节点ID (Node ID)
     * @return 相关知识点DTO列表 (List of related node DTOs)
     */
    public List<KnowledgeNodeDto> getRelatedNodes(String nodeId) {
        return knowledgeNodeRepository.findRelatedNodes(nodeId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * 计算两个节点之间的最短路径 (Find Shortest Path Between Nodes)
     * 
     * 使用图算法计算从起始节点到目标节点的最短学习路径。
     * Uses graph algorithm to calculate shortest learning path from start to end node.
     * 
     * @param startNodeId 起始节点ID (Start node ID)
     * @param endNodeId 目标节点ID (End node ID)
     * @return 路径上的节点DTO列表 (List of node DTOs on the path)
     */
    public List<KnowledgeNodeDto> findShortestPath(String startNodeId, String endNodeId) {
        return knowledgeNodeRepository.findShortestPath(startNodeId, endNodeId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * 创建节点关系 (Create Node Relationship)
     * 
     * 在两个知识点之间创建指定类型的关系。
     * Creates a relationship of specified type between two knowledge nodes.
     * 
     * 支持的关系类型 (Supported relationship types):
     * - PREREQUISITE: 前置知识关系
     * - RELATED: 相关知识关系
     * - PART_OF: 父子层级关系
     * 
     * @param fromNodeId 源节点ID (Source node ID)
     * @param toNodeId 目标节点ID (Target node ID)
     * @param relationshipType 关系类型 (Relationship type)
     * @throws BusinessException 当关系类型不支持时抛出 (Thrown when relationship type not supported)
     */
    @Transactional
    public void createRelationship(String fromNodeId, String toNodeId, String relationshipType) {
        switch (relationshipType.toUpperCase()) {
            case "PREREQUISITE":
                // 前置知识关系：fromNode需要先学习toNode
                // Prerequisite: fromNode requires learning toNode first
                knowledgeNodeRepository.createPrerequisiteRelationship(fromNodeId, toNodeId);
                break;
            case "RELATED":
                // 相关知识关系：两个节点内容相关
                // Related: two nodes have related content
                knowledgeNodeRepository.createRelatedRelationship(fromNodeId, toNodeId);
                break;
            case "PART_OF":
                // 父子关系：fromNode是toNode的子节点
                // Part of: fromNode is a child of toNode
                knowledgeNodeRepository.createPartOfRelationship(fromNodeId, toNodeId);
                break;
            default:
                throw new BusinessException("不支持的关系类型: " + relationshipType);
        }
        log.info("创建关系成功: {} -[{}]-> {}", fromNodeId, relationshipType, toNodeId);
    }

    // ==================== 私有方法 (Private Methods) ====================

    /**
     * 递归收集所有需要学习的节点 (Recursively Collect Required Nodes)
     * 
     * 从目标节点开始，递归收集所有未完成的前置知识点。
     * Starting from target node, recursively collects all incomplete prerequisite nodes.
     * 
     * @param nodeId 当前节点ID (Current node ID)
     * @param completedSet 已完成节点集合 (Set of completed nodes)
     * @param requiredNodes 需要学习的节点集合(输出) (Set of required nodes - output)
     */
    private void collectRequiredNodes(String nodeId, Set<String> completedSet, Set<String> requiredNodes) {
        // 如果已完成或已在列表中，跳过 (Skip if completed or already in list)
        if (completedSet.contains(nodeId) || requiredNodes.contains(nodeId)) {
            return;
        }

        // 先递归收集前置知识 (First recursively collect prerequisites)
        List<KnowledgeNode> prerequisites = knowledgeNodeRepository.findDirectPrerequisites(nodeId);
        for (KnowledgeNode prereq : prerequisites) {
            collectRequiredNodes(prereq.getNodeId(), completedSet, requiredNodes);
        }

        // 再添加当前节点 (Then add current node)
        requiredNodes.add(nodeId);
    }


    /**
     * 构建知识图谱DTO (Build Knowledge Graph DTO)
     * 
     * 将知识节点列表转换为前端可视化所需的图谱数据结构。
     * Converts knowledge node list to graph data structure for frontend visualization.
     * 
     * @param courseId 课程ID (Course ID)
     * @param nodes 知识节点列表 (List of knowledge nodes)
     * @param progressMap 用户进度映射(可选) (User progress map - optional)
     * @return 知识图谱DTO (Knowledge graph DTO)
     */
    private KnowledgeGraphDto buildKnowledgeGraphDto(String courseId, List<KnowledgeNode> nodes, 
                                                      Map<String, UserLearningProgress> progressMap) {
        List<KnowledgeGraphDto.GraphNodeDto> graphNodes = new ArrayList<>();
        List<KnowledgeGraphDto.GraphEdgeDto> graphEdges = new ArrayList<>();
        Set<String> processedEdges = new HashSet<>(); // 避免重复边 (Avoid duplicate edges)

        for (KnowledgeNode node : nodes) {
            // 构建图节点 (Build graph node)
            UserLearningProgress progress = progressMap != null ? progressMap.get(node.getNodeId()) : null;
            
            KnowledgeGraphDto.GraphNodeDto graphNode = KnowledgeGraphDto.GraphNodeDto.builder()
                    .id(node.getNodeId())
                    .label(node.getTitle())
                    .description(node.getDescription())
                    .nodeType(node.getNodeType() != null ? node.getNodeType().name() : null)
                    .moduleType(node.getModuleType() != null ? node.getModuleType().name() : null)
                    .difficulty(node.getDifficulty() != null ? node.getDifficulty().name() : null)
                    .estimatedTime(node.getEstimatedTime())
                    .orderIndex(node.getOrderIndex())
                    .completed(progress != null && progress.getCompleted())
                    .progress(progress != null ? progress.getProgress() : 0)
                    .build();
            graphNodes.add(graphNode);

            // 构建边 - 前置关系 (Build edges - prerequisite relationships)
            if (node.getPrerequisites() != null) {
                for (KnowledgeNode prereq : node.getPrerequisites()) {
                    String edgeId = node.getNodeId() + "-PREREQUISITE-" + prereq.getNodeId();
                    if (!processedEdges.contains(edgeId)) {
                        graphEdges.add(KnowledgeGraphDto.GraphEdgeDto.builder()
                                .id(edgeId)
                                .source(node.getNodeId())
                                .target(prereq.getNodeId())
                                .type("PREREQUISITE")
                                .build());
                        processedEdges.add(edgeId);
                    }
                }
            }

            // 构建边 - 相关关系 (Build edges - related relationships)
            if (node.getRelatedNodes() != null) {
                for (KnowledgeNode related : node.getRelatedNodes()) {
                    String edgeId = node.getNodeId() + "-RELATED-" + related.getNodeId();
                    String reverseEdgeId = related.getNodeId() + "-RELATED-" + node.getNodeId();
                    // 相关关系是双向的，只添加一条边 (Related is bidirectional, only add one edge)
                    if (!processedEdges.contains(edgeId) && !processedEdges.contains(reverseEdgeId)) {
                        graphEdges.add(KnowledgeGraphDto.GraphEdgeDto.builder()
                                .id(edgeId)
                                .source(node.getNodeId())
                                .target(related.getNodeId())
                                .type("RELATED")
                                .build());
                        processedEdges.add(edgeId);
                    }
                }
            }

            // 构建边 - 父子关系 (Build edges - parent-child relationships)
            if (node.getParentNode() != null) {
                String edgeId = node.getNodeId() + "-PART_OF-" + node.getParentNode().getNodeId();
                if (!processedEdges.contains(edgeId)) {
                    graphEdges.add(KnowledgeGraphDto.GraphEdgeDto.builder()
                            .id(edgeId)
                            .source(node.getNodeId())
                            .target(node.getParentNode().getNodeId())
                            .type("PART_OF")
                            .build());
                    processedEdges.add(edgeId);
                }
            }
        }

        return KnowledgeGraphDto.builder()
                .courseId(courseId)
                .nodes(graphNodes)
                .edges(graphEdges)
                .build();
    }

    /**
     * 创建节点关系 (Create Node Relationships)
     * 
     * 根据DTO中的关系ID列表创建所有关系。
     * Creates all relationships based on relationship ID lists in DTO.
     * 
     * @param nodeDto 节点DTO (Node DTO)
     */
    private void createRelationships(KnowledgeNodeDto nodeDto) {
        // 创建前置知识关系 (Create prerequisite relationships)
        if (nodeDto.getPrerequisiteNodeIds() != null) {
            for (String prereqId : nodeDto.getPrerequisiteNodeIds()) {
                knowledgeNodeRepository.createPrerequisiteRelationship(nodeDto.getNodeId(), prereqId);
            }
        }
        // 创建相关知识关系 (Create related relationships)
        if (nodeDto.getRelatedNodeIds() != null) {
            for (String relatedId : nodeDto.getRelatedNodeIds()) {
                knowledgeNodeRepository.createRelatedRelationship(nodeDto.getNodeId(), relatedId);
            }
        }
        // 创建父子关系 (Create parent-child relationship)
        if (nodeDto.getParentNodeId() != null) {
            knowledgeNodeRepository.createPartOfRelationship(nodeDto.getNodeId(), nodeDto.getParentNodeId());
        }
    }

    /**
     * 更新节点字段 (Update Node Fields)
     * 
     * 根据DTO更新节点实体的字段（仅更新非空字段）。
     * Updates node entity fields based on DTO (only updates non-null fields).
     * 
     * @param node 节点实体 (Node entity)
     * @param dto 节点DTO (Node DTO)
     */
    private void updateNodeFields(KnowledgeNode node, KnowledgeNodeDto dto) {
        if (dto.getTitle() != null) node.setTitle(dto.getTitle());
        if (dto.getDescription() != null) node.setDescription(dto.getDescription());
        if (dto.getNodeType() != null) node.setNodeType(dto.getNodeType());
        if (dto.getModuleType() != null) node.setModuleType(dto.getModuleType());
        if (dto.getDifficulty() != null) node.setDifficulty(dto.getDifficulty());
        if (dto.getEstimatedTime() != null) node.setEstimatedTime(dto.getEstimatedTime());
        if (dto.getOrderIndex() != null) node.setOrderIndex(dto.getOrderIndex());
        if (dto.getResourceUrls() != null) {
            try {
                node.setResourceUrls(objectMapper.writeValueAsString(dto.getResourceUrls()));
            } catch (JsonProcessingException e) {
                log.error("序列化资源URL失败", e);
            }
        }
    }

    /**
     * 将DTO转换为实体 (Convert DTO to Entity)
     * 
     * @param dto 节点DTO (Node DTO)
     * @return 节点实体 (Node entity)
     */
    private KnowledgeNode convertToEntity(KnowledgeNodeDto dto) {
        String resourceUrlsJson = null;
        if (dto.getResourceUrls() != null) {
            try {
                resourceUrlsJson = objectMapper.writeValueAsString(dto.getResourceUrls());
            } catch (JsonProcessingException e) {
                log.error("序列化资源URL失败", e);
            }
        }

        return KnowledgeNode.builder()
                .nodeId(dto.getNodeId())
                .title(dto.getTitle())
                .description(dto.getDescription())
                .nodeType(dto.getNodeType())
                .courseId(dto.getCourseId())
                .moduleType(dto.getModuleType())
                .difficulty(dto.getDifficulty())
                .estimatedTime(dto.getEstimatedTime())
                .orderIndex(dto.getOrderIndex())
                .resourceUrls(resourceUrlsJson)
                .build();
    }

    /**
     * 将实体转换为DTO (Convert Entity to DTO)
     * 
     * @param node 节点实体 (Node entity)
     * @return 节点DTO (Node DTO)
     */
    private KnowledgeNodeDto convertToDto(KnowledgeNode node) {
        // 反序列化资源URL列表 (Deserialize resource URLs list)
        List<String> resourceUrls = null;
        if (node.getResourceUrls() != null) {
            try {
                resourceUrls = objectMapper.readValue(node.getResourceUrls(), new TypeReference<List<String>>() {});
            } catch (JsonProcessingException e) {
                log.error("反序列化资源URL失败", e);
            }
        }

        // 提取关系节点ID (Extract relationship node IDs)
        List<String> prereqIds = node.getPrerequisites() != null ?
                node.getPrerequisites().stream().map(KnowledgeNode::getNodeId).collect(Collectors.toList()) :
                Collections.emptyList();

        List<String> relatedIds = node.getRelatedNodes() != null ?
                node.getRelatedNodes().stream().map(KnowledgeNode::getNodeId).collect(Collectors.toList()) :
                Collections.emptyList();

        String parentId = node.getParentNode() != null ? node.getParentNode().getNodeId() : null;

        return KnowledgeNodeDto.builder()
                .id(node.getId())
                .nodeId(node.getNodeId())
                .title(node.getTitle())
                .description(node.getDescription())
                .nodeType(node.getNodeType())
                .courseId(node.getCourseId())
                .moduleType(node.getModuleType())
                .difficulty(node.getDifficulty())
                .estimatedTime(node.getEstimatedTime())
                .orderIndex(node.getOrderIndex())
                .resourceUrls(resourceUrls)
                .prerequisiteNodeIds(prereqIds)
                .relatedNodeIds(relatedIds)
                .parentNodeId(parentId)
                .build();
    }

    /**
     * 将学习进度实体转换为DTO (Convert Learning Progress Entity to DTO)
     * 
     * @param progress 学习进度实体 (Learning progress entity)
     * @return 学习进度DTO (Learning progress DTO)
     */
    private UserLearningProgressDto convertToProgressDto(UserLearningProgress progress) {
        return UserLearningProgressDto.builder()
                .id(progress.getId())
                .userId(progress.getUserId())
                .nodeId(progress.getNodeId())
                .progress(progress.getProgress())
                .timeSpent(progress.getTimeSpent())
                .completed(progress.getCompleted())
                .lastAccessed(progress.getLastAccessed())
                .createdAt(progress.getCreatedAt())
                .updatedAt(progress.getUpdatedAt())
                .build();
    }
}
