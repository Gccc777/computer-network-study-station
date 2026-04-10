package com.learning.platform.repository;

import com.learning.platform.entity.KnowledgeNode;
import com.learning.platform.enums.DifficultyLevel;
import com.learning.platform.enums.ModuleType;
import com.learning.platform.enums.NodeType;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 知识图谱节点数据访问层
 */
@Repository
public interface KnowledgeNodeRepository extends Neo4jRepository<KnowledgeNode, Long> {

    /**
     * 根据节点ID查找节点
     */
    Optional<KnowledgeNode> findByNodeId(String nodeId);

    /**
     * 根据课程ID查找所有节点
     */
    List<KnowledgeNode> findByCourseId(String courseId);

    /**
     * 根据课程ID和模块类型查找节点
     */
    List<KnowledgeNode> findByCourseIdAndModuleType(String courseId, ModuleType moduleType);

    /**
     * 根据课程ID和节点类型查找节点
     */
    List<KnowledgeNode> findByCourseIdAndNodeType(String courseId, NodeType nodeType);

    /**
     * 根据难度级别查找节点
     */
    List<KnowledgeNode> findByDifficulty(DifficultyLevel difficulty);

    /**
     * 获取课程的完整知识图谱(包含所有关系)
     */
    @Query("""
        MATCH (n:KnowledgeNode {courseId: $courseId})
        OPTIONAL MATCH (n)-[r:PREREQUISITE|RELATED|PART_OF]->(m:KnowledgeNode {courseId: $courseId})
        RETURN n, collect(r), collect(m)
        ORDER BY n.orderIndex
        """)
    List<KnowledgeNode> findKnowledgeGraphByCourseId(@Param("courseId") String courseId);

    /**
     * 获取节点的所有前置知识点
     */
    @Query("""
        MATCH (n:KnowledgeNode {nodeId: $nodeId})-[:PREREQUISITE*]->(prereq:KnowledgeNode)
        RETURN prereq
        """)
    List<KnowledgeNode> findAllPrerequisites(@Param("nodeId") String nodeId);

    /**
     * 获取节点的直接前置知识点
     */
    @Query("""
        MATCH (n:KnowledgeNode {nodeId: $nodeId})-[:PREREQUISITE]->(prereq:KnowledgeNode)
        RETURN prereq
        """)
    List<KnowledgeNode> findDirectPrerequisites(@Param("nodeId") String nodeId);

    /**
     * 获取节点的相关知识点
     */
    @Query("""
        MATCH (n:KnowledgeNode {nodeId: $nodeId})-[:RELATED]-(related:KnowledgeNode)
        RETURN related
        """)
    List<KnowledgeNode> findRelatedNodes(@Param("nodeId") String nodeId);

    /**
     * 获取节点的子节点
     */
    @Query("""
        MATCH (child:KnowledgeNode)-[:PART_OF]->(n:KnowledgeNode {nodeId: $nodeId})
        RETURN child
        ORDER BY child.orderIndex
        """)
    List<KnowledgeNode> findChildNodes(@Param("nodeId") String nodeId);

    /**
     * 计算两个节点之间的最短学习路径
     */
    @Query("""
        MATCH path = shortestPath((start:KnowledgeNode {nodeId: $startNodeId})-[:PREREQUISITE*]->(end:KnowledgeNode {nodeId: $endNodeId}))
        RETURN nodes(path) as pathNodes
        """)
    List<KnowledgeNode> findShortestPath(@Param("startNodeId") String startNodeId, 
                                          @Param("endNodeId") String endNodeId);

    /**
     * 根据标题模糊搜索节点
     */
    @Query("""
        MATCH (n:KnowledgeNode)
        WHERE n.title CONTAINS $keyword OR n.description CONTAINS $keyword
        RETURN n
        """)
    List<KnowledgeNode> searchByKeyword(@Param("keyword") String keyword);

    /**
     * 检查节点是否存在
     */
    boolean existsByNodeId(String nodeId);

    /**
     * 删除节点及其所有关系
     */
    @Query("""
        MATCH (n:KnowledgeNode {nodeId: $nodeId})
        DETACH DELETE n
        """)
    void deleteByNodeIdWithRelationships(@Param("nodeId") String nodeId);

    /**
     * 创建前置知识关系
     */
    @Query("""
        MATCH (from:KnowledgeNode {nodeId: $fromNodeId})
        MATCH (to:KnowledgeNode {nodeId: $toNodeId})
        MERGE (from)-[:PREREQUISITE]->(to)
        """)
    void createPrerequisiteRelationship(@Param("fromNodeId") String fromNodeId, 
                                        @Param("toNodeId") String toNodeId);

    /**
     * 创建相关知识关系
     */
    @Query("""
        MATCH (from:KnowledgeNode {nodeId: $fromNodeId})
        MATCH (to:KnowledgeNode {nodeId: $toNodeId})
        MERGE (from)-[:RELATED]->(to)
        """)
    void createRelatedRelationship(@Param("fromNodeId") String fromNodeId, 
                                   @Param("toNodeId") String toNodeId);

    /**
     * 创建父子关系
     */
    @Query("""
        MATCH (child:KnowledgeNode {nodeId: $childNodeId})
        MATCH (parent:KnowledgeNode {nodeId: $parentNodeId})
        MERGE (child)-[:PART_OF]->(parent)
        """)
    void createPartOfRelationship(@Param("childNodeId") String childNodeId, 
                                  @Param("parentNodeId") String parentNodeId);
}
