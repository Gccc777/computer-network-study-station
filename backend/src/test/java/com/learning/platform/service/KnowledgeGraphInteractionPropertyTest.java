package com.learning.platform.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learning.platform.dto.KnowledgeGraphDto;
import com.learning.platform.dto.KnowledgeNodeDto;
import com.learning.platform.entity.KnowledgeNode;
import com.learning.platform.enums.DifficultyLevel;
import com.learning.platform.enums.ModuleType;
import com.learning.platform.enums.NodeType;
import com.learning.platform.repository.KnowledgeNodeRepository;
import com.learning.platform.repository.UserLearningProgressRepository;
import net.jqwik.api.*;
import net.jqwik.api.lifecycle.BeforeProperty;
import org.mockito.Mockito;

import java.util.*;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 知识图谱交互完整性属性测试
 * Feature: network-security-learning-platform, Property 4: 知识图谱交互完整性
 * 验证: 需求 2.1, 2.2
 */
class KnowledgeGraphInteractionPropertyTest {

    private KnowledgeNodeRepository knowledgeNodeRepository;
    private UserLearningProgressRepository userLearningProgressRepository;
    private ObjectMapper objectMapper;
    private KnowledgeGraphService knowledgeGraphService;

    @BeforeProperty
    void setUp() {
        knowledgeNodeRepository = Mockito.mock(KnowledgeNodeRepository.class);
        userLearningProgressRepository = Mockito.mock(UserLearningProgressRepository.class);
        objectMapper = new ObjectMapper();

        knowledgeGraphService = new KnowledgeGraphService(
                knowledgeNodeRepository,
                userLearningProgressRepository,
                objectMapper
        );
    }

    /**
     * 属性 4: 知识图谱交互完整性
     * 对于任何知识图谱访问和节点点击操作，系统应该显示正确的分层结构和节点详细信息
     * 
     * Feature: network-security-learning-platform, Property 4: 知识图谱交互完整性
     * **验证: 需求 2.1, 2.2**
     * 
     * 测试策略:
     * 1. 生成随机的知识图谱节点集合(包含分层结构)
     * 2. 验证获取知识图谱时返回正确的分层结构
     * 3. 验证点击任意节点时返回完整的节点详情和关联内容
     */
    @Property(tries = 100)
    void knowledgeGraphInteractionIntegrity(
            @ForAll("validCourseIds") String courseId,
            @ForAll("knowledgeNodeSets") List<KnowledgeNode> nodes
    ) {
        // Skip empty node sets
        if (nodes.isEmpty()) {
            return;
        }

        // Set courseId for all nodes
        nodes.forEach(node -> node.setCourseId(courseId));

        // Mock repository to return the generated nodes
        when(knowledgeNodeRepository.findKnowledgeGraphByCourseId(courseId)).thenReturn(nodes);
        when(userLearningProgressRepository.findByUserId(any())).thenReturn(Collections.emptyList());

        // ===== 验证需求 2.1: 访问知识图谱显示分层结构 =====
        KnowledgeGraphDto graphDto = knowledgeGraphService.getKnowledgeGraph(courseId);

        // 1. 图谱应该包含所有节点
        assertThat(graphDto).isNotNull();
        assertThat(graphDto.getCourseId()).isEqualTo(courseId);
        assertThat(graphDto.getNodes()).isNotNull();
        assertThat(graphDto.getNodes()).hasSameSizeAs(nodes);

        // 2. 每个节点应该包含完整的分层信息
        for (KnowledgeGraphDto.GraphNodeDto graphNode : graphDto.getNodes()) {
            assertThat(graphNode.getId()).isNotNull().isNotEmpty();
            assertThat(graphNode.getLabel()).isNotNull().isNotEmpty();
            // 节点类型表示分层结构(CHAPTER > TOPIC > CONCEPT > SKILL)
            assertThat(graphNode.getNodeType()).isNotNull();
            // 模块类型表示所属模块
            assertThat(graphNode.getModuleType()).isNotNull();
        }

        // 3. 边(关系)应该正确表示节点间的层级和关联关系
        assertThat(graphDto.getEdges()).isNotNull();
        for (KnowledgeGraphDto.GraphEdgeDto edge : graphDto.getEdges()) {
            assertThat(edge.getId()).isNotNull().isNotEmpty();
            assertThat(edge.getSource()).isNotNull().isNotEmpty();
            assertThat(edge.getTarget()).isNotNull().isNotEmpty();
            assertThat(edge.getType()).isIn("PREREQUISITE", "RELATED", "PART_OF");
        }

        // ===== 验证需求 2.2: 点击节点展示详细信息和关联内容 =====
        for (KnowledgeNode node : nodes) {
            // Mock repository for node details query
            when(knowledgeNodeRepository.findByNodeId(node.getNodeId())).thenReturn(Optional.of(node));

            KnowledgeNodeDto nodeDto = knowledgeGraphService.getNodeDetails(node.getNodeId());

            // 1. 节点详情应该包含所有基本信息
            assertThat(nodeDto).isNotNull();
            assertThat(nodeDto.getNodeId()).isEqualTo(node.getNodeId());
            assertThat(nodeDto.getTitle()).isEqualTo(node.getTitle());
            assertThat(nodeDto.getDescription()).isEqualTo(node.getDescription());
            assertThat(nodeDto.getNodeType()).isEqualTo(node.getNodeType());
            assertThat(nodeDto.getModuleType()).isEqualTo(node.getModuleType());
            assertThat(nodeDto.getDifficulty()).isEqualTo(node.getDifficulty());

            // 2. 节点详情应该包含学习相关信息
            if (node.getEstimatedTime() != null) {
                assertThat(nodeDto.getEstimatedTime()).isEqualTo(node.getEstimatedTime());
            }

            // 3. 节点详情应该包含关联内容(前置知识、相关知识)
            assertThat(nodeDto.getPrerequisiteNodeIds()).isNotNull();
            assertThat(nodeDto.getRelatedNodeIds()).isNotNull();

            // 4. 关联内容应该与实际关系一致
            if (node.getPrerequisites() != null && !node.getPrerequisites().isEmpty()) {
                Set<String> expectedPrereqIds = node.getPrerequisites().stream()
                        .map(KnowledgeNode::getNodeId)
                        .collect(Collectors.toSet());
                assertThat(new HashSet<>(nodeDto.getPrerequisiteNodeIds()))
                        .containsExactlyInAnyOrderElementsOf(expectedPrereqIds);
            }

            if (node.getRelatedNodes() != null && !node.getRelatedNodes().isEmpty()) {
                Set<String> expectedRelatedIds = node.getRelatedNodes().stream()
                        .map(KnowledgeNode::getNodeId)
                        .collect(Collectors.toSet());
                assertThat(new HashSet<>(nodeDto.getRelatedNodeIds()))
                        .containsExactlyInAnyOrderElementsOf(expectedRelatedIds);
            }
        }

        // Reset mocks for next iteration
        Mockito.reset(knowledgeNodeRepository, userLearningProgressRepository);
    }

    /**
     * Generator for valid course IDs
     */
    @Provide
    Arbitrary<String> validCourseIds() {
        return Arbitraries.of(
                "network-security-101",
                "computer-networks",
                "info-security",
                "course-001",
                "course-002"
        );
    }

    /**
     * Generator for knowledge node sets with hierarchical structure
     */
    @Provide
    Arbitrary<List<KnowledgeNode>> knowledgeNodeSets() {
        return Arbitraries.integers().between(1, 10).flatMap(nodeCount -> {
            List<Arbitrary<KnowledgeNode>> nodeArbitraries = new ArrayList<>();
            
            for (int i = 0; i < nodeCount; i++) {
                final int index = i;
                Arbitrary<KnowledgeNode> nodeArbitrary = Combinators.combine(
                        validNodeIds(index),
                        validTitles(),
                        validDescriptions(),
                        Arbitraries.of(NodeType.values()),
                        Arbitraries.of(ModuleType.values()),
                        Arbitraries.of(DifficultyLevel.values()),
                        Arbitraries.integers().between(10, 120),
                        Arbitraries.integers().between(1, 100)
                ).as((nodeId, title, description, nodeType, moduleType, difficulty, estimatedTime, orderIndex) -> {
                    KnowledgeNode node = KnowledgeNode.builder()
                            .id((long) index + 1)
                            .nodeId(nodeId)
                            .title(title)
                            .description(description)
                            .nodeType(nodeType)
                            .moduleType(moduleType)
                            .difficulty(difficulty)
                            .estimatedTime(estimatedTime)
                            .orderIndex(orderIndex)
                            .prerequisites(new HashSet<>())
                            .relatedNodes(new HashSet<>())
                            .build();
                    return node;
                });
                nodeArbitraries.add(nodeArbitrary);
            }
            
            return Combinators.combine(nodeArbitraries).as(nodeList -> {
                // Add some relationships between nodes
                if (nodeList.size() > 1) {
                    addRelationships(nodeList);
                }
                return nodeList;
            });
        });
    }

    /**
     * Generator for valid node IDs
     */
    private Arbitrary<String> validNodeIds(int index) {
        return Arbitraries.of(
                "node-" + index + "-concept",
                "node-" + index + "-skill",
                "node-" + index + "-topic",
                "node-" + index + "-chapter"
        );
    }

    /**
     * Generator for valid titles
     */
    @Provide
    Arbitrary<String> validTitles() {
        return Arbitraries.of(
                "TCP/IP协议",
                "网络安全基础",
                "加密算法",
                "防火墙技术",
                "入侵检测系统",
                "网络层协议",
                "传输层协议",
                "应用层协议",
                "对称加密",
                "非对称加密"
        );
    }

    /**
     * Generator for valid descriptions
     */
    @Provide
    Arbitrary<String> validDescriptions() {
        return Arbitraries.of(
                "本节介绍网络协议的基本概念",
                "学习网络安全的核心原理",
                "掌握常用加密算法的实现",
                "了解防火墙的工作原理",
                "学习入侵检测系统的部署",
                "深入理解网络层协议",
                "掌握传输层协议的特点",
                "了解应用层协议的应用场景",
                "学习对称加密的原理和应用",
                "掌握非对称加密的实现方式"
        );
    }

    /**
     * Add relationships between nodes to create hierarchical structure
     */
    private void addRelationships(List<KnowledgeNode> nodes) {
        Random random = new Random();
        
        for (int i = 1; i < nodes.size(); i++) {
            KnowledgeNode currentNode = nodes.get(i);
            
            // Add prerequisite relationship (30% chance)
            if (random.nextDouble() < 0.3 && i > 0) {
                int prereqIndex = random.nextInt(i);
                KnowledgeNode prereqNode = nodes.get(prereqIndex);
                currentNode.getPrerequisites().add(prereqNode);
            }
            
            // Add related relationship (20% chance)
            if (random.nextDouble() < 0.2 && i > 0) {
                int relatedIndex = random.nextInt(i);
                KnowledgeNode relatedNode = nodes.get(relatedIndex);
                currentNode.getRelatedNodes().add(relatedNode);
            }
            
            // Add parent relationship for hierarchical structure (40% chance)
            if (random.nextDouble() < 0.4 && i > 0) {
                int parentIndex = random.nextInt(i);
                KnowledgeNode parentNode = nodes.get(parentIndex);
                currentNode.setParentNode(parentNode);
            }
        }
    }
}
