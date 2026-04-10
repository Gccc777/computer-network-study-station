package com.learning.platform.config;

import com.learning.platform.entity.KnowledgeNode;
import com.learning.platform.enums.DifficultyLevel;
import com.learning.platform.enums.ModuleType;
import com.learning.platform.enums.NodeType;
import com.learning.platform.repository.KnowledgeNodeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * 知识图谱测试数据初始化器
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class KnowledgeGraphDataInitializer implements CommandLineRunner {

    private final KnowledgeNodeRepository knowledgeNodeRepository;

    @Override
    public void run(String... args) {
        // 检查是否已有数据
        if (knowledgeNodeRepository.count() > 0) {
            log.info("知识图谱已有数据，跳过初始化");
            return;
        }

        log.info("开始初始化知识图谱测试数据...");

        try {
            initializeTestData();
            log.info("知识图谱测试数据初始化完成！");
        } catch (Exception e) {
            log.error("知识图谱数据初始化失败: {}", e.getMessage());
        }
    }

    private void initializeTestData() {
        String courseId = "network-security-101";

        // ========== 计算机网络基础模块 ==========
        
        // 章节节点
        KnowledgeNode networkChapter = createAndSaveNode(
            "chapter-network", "计算机网络基础", "计算机网络的基本概念和原理",
            NodeType.CHAPTER, courseId, ModuleType.NETWORK_BASICS,
            DifficultyLevel.BEGINNER, 120, 1
        );

        // 主题节点
        KnowledgeNode osiModel = createAndSaveNode(
            "topic-osi", "OSI七层模型", "开放系统互连参考模型的七个层次",
            NodeType.TOPIC, courseId, ModuleType.NETWORK_BASICS,
            DifficultyLevel.BEGINNER, 45, 2
        );

        KnowledgeNode tcpip = createAndSaveNode(
            "topic-tcpip", "TCP/IP协议栈", "TCP/IP四层协议体系结构",
            NodeType.TOPIC, courseId, ModuleType.NETWORK_BASICS,
            DifficultyLevel.INTERMEDIATE, 60, 3
        );

        KnowledgeNode ipAddress = createAndSaveNode(
            "topic-ip", "IP地址与子网", "IP地址分类、子网划分和CIDR",
            NodeType.TOPIC, courseId, ModuleType.NETWORK_BASICS,
            DifficultyLevel.INTERMEDIATE, 50, 4
        );

        // 概念节点
        KnowledgeNode physicalLayer = createAndSaveNode(
            "concept-physical", "物理层", "数据传输的物理媒介和信号编码",
            NodeType.CONCEPT, courseId, ModuleType.NETWORK_BASICS,
            DifficultyLevel.BEGINNER, 20, 5
        );

        KnowledgeNode dataLinkLayer = createAndSaveNode(
            "concept-datalink", "数据链路层与介质访问控制", "帧的封装、MAC地址、差错控制和介质访问控制协议",
            NodeType.CONCEPT, courseId, ModuleType.NETWORK_BASICS,
            DifficultyLevel.BEGINNER, 30, 6
        );

        KnowledgeNode networkLayer = createAndSaveNode(
            "concept-network", "网络层", "IP协议、路由选择和分组转发",
            NodeType.CONCEPT, courseId, ModuleType.NETWORK_BASICS,
            DifficultyLevel.INTERMEDIATE, 30, 7
        );

        KnowledgeNode transportLayer = createAndSaveNode(
            "concept-transport", "传输层", "TCP和UDP协议的工作原理",
            NodeType.CONCEPT, courseId, ModuleType.NETWORK_BASICS,
            DifficultyLevel.INTERMEDIATE, 35, 8
        );

        KnowledgeNode applicationLayer = createAndSaveNode(
            "concept-application", "应用层", "HTTP、DNS、FTP等应用层协议",
            NodeType.CONCEPT, courseId, ModuleType.NETWORK_BASICS,
            DifficultyLevel.BEGINNER, 30, 9
        );

        // 技能节点
        KnowledgeNode wireshark = createAndSaveNode(
            "skill-wireshark", "Wireshark抓包分析", "使用Wireshark进行网络数据包捕获和分析",
            NodeType.SKILL, courseId, ModuleType.NETWORK_BASICS,
            DifficultyLevel.INTERMEDIATE, 40, 10
        );

        // ========== 信息安全模块 ==========

        KnowledgeNode securityChapter = createAndSaveNode(
            "chapter-security", "信息安全基础", "信息安全的基本概念和技术",
            NodeType.CHAPTER, courseId, ModuleType.INFORMATION_SECURITY,
            DifficultyLevel.BEGINNER, 100, 11
        );

        KnowledgeNode cryptography = createAndSaveNode(
            "topic-crypto", "密码学基础", "对称加密、非对称加密和哈希算法",
            NodeType.TOPIC, courseId, ModuleType.INFORMATION_SECURITY,
            DifficultyLevel.INTERMEDIATE, 60, 12
        );

        KnowledgeNode networkSecurity = createAndSaveNode(
            "topic-netsec", "网络安全技术", "防火墙、入侵检测和VPN技术",
            NodeType.TOPIC, courseId, ModuleType.INFORMATION_SECURITY,
            DifficultyLevel.ADVANCED, 70, 13
        );

        KnowledgeNode symmetricCrypto = createAndSaveNode(
            "concept-symmetric", "对称加密", "AES、DES等对称加密算法原理",
            NodeType.CONCEPT, courseId, ModuleType.INFORMATION_SECURITY,
            DifficultyLevel.INTERMEDIATE, 25, 14
        );

        KnowledgeNode asymmetricCrypto = createAndSaveNode(
            "concept-asymmetric", "非对称加密", "RSA、ECC等公钥加密算法",
            NodeType.CONCEPT, courseId, ModuleType.INFORMATION_SECURITY,
            DifficultyLevel.ADVANCED, 30, 15
        );

        KnowledgeNode hashFunction = createAndSaveNode(
            "concept-hash", "哈希函数", "MD5、SHA系列哈希算法",
            NodeType.CONCEPT, courseId, ModuleType.INFORMATION_SECURITY,
            DifficultyLevel.INTERMEDIATE, 20, 16
        );

        KnowledgeNode firewall = createAndSaveNode(
            "concept-firewall", "防火墙技术", "包过滤、状态检测和应用代理防火墙",
            NodeType.CONCEPT, courseId, ModuleType.INFORMATION_SECURITY,
            DifficultyLevel.INTERMEDIATE, 25, 17
        );

        KnowledgeNode ids = createAndSaveNode(
            "concept-ids", "入侵检测系统", "IDS/IPS的工作原理和部署",
            NodeType.CONCEPT, courseId, ModuleType.INFORMATION_SECURITY,
            DifficultyLevel.ADVANCED, 30, 18
        );

        KnowledgeNode sslTls = createAndSaveNode(
            "skill-ssl", "SSL/TLS协议配置", "HTTPS证书配置和安全通信",
            NodeType.SKILL, courseId, ModuleType.INFORMATION_SECURITY,
            DifficultyLevel.INTERMEDIATE, 35, 19
        );

        // ========== 创建关系 ==========

        // PART_OF 关系 (子节点属于父节点)
        knowledgeNodeRepository.createPartOfRelationship("topic-osi", "chapter-network");
        knowledgeNodeRepository.createPartOfRelationship("topic-tcpip", "chapter-network");
        knowledgeNodeRepository.createPartOfRelationship("topic-ip", "chapter-network");
        knowledgeNodeRepository.createPartOfRelationship("concept-physical", "topic-osi");
        knowledgeNodeRepository.createPartOfRelationship("concept-datalink", "topic-osi");
        knowledgeNodeRepository.createPartOfRelationship("concept-network", "topic-osi");
        knowledgeNodeRepository.createPartOfRelationship("concept-transport", "topic-osi");
        knowledgeNodeRepository.createPartOfRelationship("concept-application", "topic-osi");
        
        knowledgeNodeRepository.createPartOfRelationship("topic-crypto", "chapter-security");
        knowledgeNodeRepository.createPartOfRelationship("topic-netsec", "chapter-security");
        knowledgeNodeRepository.createPartOfRelationship("concept-symmetric", "topic-crypto");
        knowledgeNodeRepository.createPartOfRelationship("concept-asymmetric", "topic-crypto");
        knowledgeNodeRepository.createPartOfRelationship("concept-hash", "topic-crypto");
        knowledgeNodeRepository.createPartOfRelationship("concept-firewall", "topic-netsec");
        knowledgeNodeRepository.createPartOfRelationship("concept-ids", "topic-netsec");

        // PREREQUISITE 关系 (前置知识)
        knowledgeNodeRepository.createPrerequisiteRelationship("topic-tcpip", "topic-osi");
        knowledgeNodeRepository.createPrerequisiteRelationship("topic-ip", "topic-tcpip");
        knowledgeNodeRepository.createPrerequisiteRelationship("concept-datalink", "concept-physical");
        knowledgeNodeRepository.createPrerequisiteRelationship("concept-network", "concept-datalink");
        knowledgeNodeRepository.createPrerequisiteRelationship("concept-transport", "concept-network");
        knowledgeNodeRepository.createPrerequisiteRelationship("concept-application", "concept-transport");
        knowledgeNodeRepository.createPrerequisiteRelationship("skill-wireshark", "topic-tcpip");
        
        knowledgeNodeRepository.createPrerequisiteRelationship("topic-netsec", "topic-crypto");
        knowledgeNodeRepository.createPrerequisiteRelationship("concept-asymmetric", "concept-symmetric");
        knowledgeNodeRepository.createPrerequisiteRelationship("concept-firewall", "concept-network");
        knowledgeNodeRepository.createPrerequisiteRelationship("concept-ids", "concept-firewall");
        knowledgeNodeRepository.createPrerequisiteRelationship("skill-ssl", "concept-asymmetric");
        knowledgeNodeRepository.createPrerequisiteRelationship("skill-ssl", "concept-hash");

        // RELATED 关系 (相关知识)
        knowledgeNodeRepository.createRelatedRelationship("chapter-network", "chapter-security");
        knowledgeNodeRepository.createRelatedRelationship("concept-transport", "concept-firewall");
        knowledgeNodeRepository.createRelatedRelationship("concept-application", "skill-ssl");
        knowledgeNodeRepository.createRelatedRelationship("skill-wireshark", "concept-ids");

        log.info("创建了 {} 个知识节点", knowledgeNodeRepository.count());
    }

    private KnowledgeNode createAndSaveNode(String nodeId, String title, String description,
                                            NodeType nodeType, String courseId, ModuleType moduleType,
                                            DifficultyLevel difficulty, Integer estimatedTime, Integer orderIndex) {
        KnowledgeNode node = KnowledgeNode.builder()
                .nodeId(nodeId)
                .title(title)
                .description(description)
                .nodeType(nodeType)
                .courseId(courseId)
                .moduleType(moduleType)
                .difficulty(difficulty)
                .estimatedTime(estimatedTime)
                .orderIndex(orderIndex)
                .build();
        return knowledgeNodeRepository.save(node);
    }
}
