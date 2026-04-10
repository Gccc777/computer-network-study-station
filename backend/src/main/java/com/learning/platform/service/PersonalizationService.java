package com.learning.platform.service;

import com.learning.platform.dto.LearningRecommendationDto;
import com.learning.platform.dto.WeakPointDto;
import com.learning.platform.entity.KnowledgeNode;
import com.learning.platform.entity.LearningBehavior;
import com.learning.platform.entity.UserLearningProgress;
import com.learning.platform.enums.ActivityType;
import com.learning.platform.repository.KnowledgeNodeRepository;
import com.learning.platform.repository.UserLearningProgressRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 个性化推荐服务类 (Personalization Service)
 * 
 * 提供个性化学习推荐、薄弱点识别和学习建议生成功能
 * Provides personalized learning recommendations, weak point identification, and learning suggestions
 * 
 * 验证: 需求 6.3
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PersonalizationService {

    private final LearningBehaviorService learningBehaviorService;
    private final UserLearningProgressRepository progressRepository;
    private final KnowledgeNodeRepository knowledgeNodeRepository;

    /**
     * 识别用户的薄弱知识点
     * Identify user's weak knowledge points
     * 
     * @param userId 用户ID
     * @return 薄弱点列表
     */
    public List<WeakPointDto> identifyWeakPoints(String userId) {
        log.info("Identifying weak points for user: {}", userId);
        
        List<WeakPointDto> weakPoints = new ArrayList<>();
        
        // 1. 从失败的学习行为中识别薄弱点
        List<LearningBehavior> failedBehaviors = learningBehaviorService.getFailedBehaviors(userId);
        Map<String, List<LearningBehavior>> failuresByResource = failedBehaviors.stream()
                .filter(b -> b.getResourceId() != null)
                .collect(Collectors.groupingBy(LearningBehavior::getResourceId));
        
        for (Map.Entry<String, List<LearningBehavior>> entry : failuresByResource.entrySet()) {
            String resourceId = entry.getKey();
            List<LearningBehavior> failures = entry.getValue();
            
            // 计算失败率
            List<LearningBehavior> allBehaviors = learningBehaviorService
                    .getUserBehaviorsOnResource(userId, resourceId);
            double failureRate = allBehaviors.isEmpty() ? 0 : 
                    (double) failures.size() / allBehaviors.size();
            
            if (failureRate > 0.3) { // 失败率超过30%认为是薄弱点
                WeakPointDto weakPoint = WeakPointDto.builder()
                        .resourceId(resourceId)
                        .resourceType(failures.get(0).getResourceType())
                        .failureCount(failures.size())
                        .failureRate(failureRate)
                        .severity(calculateSeverity(failureRate))
                        .lastFailureTime(failures.get(0).getTimestamp())
                        .build();
                
                weakPoints.add(weakPoint);
            }
        }
        
        // 2. 从学习进度中识别薄弱点（进度低或长时间未完成）
        List<UserLearningProgress> progressList = progressRepository.findByUserId(userId);
        for (UserLearningProgress progress : progressList) {
            if (progress.getProgress() < 50 && !progress.getCompleted()) {
                // 检查是否长时间未学习
                if (progress.getLastAccessed() != null && 
                    progress.getLastAccessed().isBefore(LocalDateTime.now().minusDays(7))) {
                    
                    WeakPointDto weakPoint = WeakPointDto.builder()
                            .resourceId(progress.getNodeId())
                            .resourceType("KNOWLEDGE_NODE")
                            .progress(progress.getProgress())
                            .severity("MEDIUM")
                            .lastAccessTime(progress.getLastAccessed())
                            .reason("长时间未学习且进度较低")
                            .build();
                    
                    weakPoints.add(weakPoint);
                }
            }
        }
        
        // 3. 从测验和实验得分中识别薄弱点
        identifyWeakPointsFromScores(userId, weakPoints);
        
        // 按严重程度排序
        weakPoints.sort((a, b) -> {
            int severityCompare = compareSeverity(b.getSeverity(), a.getSeverity());
            if (severityCompare != 0) return severityCompare;
            return Double.compare(b.getFailureRate() != null ? b.getFailureRate() : 0,
                                a.getFailureRate() != null ? a.getFailureRate() : 0);
        });
        
        log.info("Identified {} weak points for user: {}", weakPoints.size(), userId);
        return weakPoints;
    }

    /**
     * 从得分中识别薄弱点
     */
    private void identifyWeakPointsFromScores(String userId, List<WeakPointDto> weakPoints) {
        // 获取最近30天的学习行为
        LocalDateTime startTime = LocalDateTime.now().minusDays(30);
        LocalDateTime endTime = LocalDateTime.now();
        List<LearningBehavior> recentBehaviors = learningBehaviorService
                .getUserBehaviorsInRange(userId, startTime, endTime);
        
        // 按资源分组计算平均得分
        Map<String, List<LearningBehavior>> behaviorsByResource = recentBehaviors.stream()
                .filter(b -> b.getScore() != null && b.getResourceId() != null)
                .collect(Collectors.groupingBy(LearningBehavior::getResourceId));
        
        for (Map.Entry<String, List<LearningBehavior>> entry : behaviorsByResource.entrySet()) {
            String resourceId = entry.getKey();
            List<LearningBehavior> behaviors = entry.getValue();
            
            double avgScore = behaviors.stream()
                    .mapToDouble(LearningBehavior::getScore)
                    .average()
                    .orElse(0.0);
            
            if (avgScore < 60) { // 平均分低于60分认为是薄弱点
                WeakPointDto weakPoint = WeakPointDto.builder()
                        .resourceId(resourceId)
                        .resourceType(behaviors.get(0).getResourceType())
                        .averageScore(avgScore)
                        .severity(avgScore < 40 ? "HIGH" : "MEDIUM")
                        .reason("平均得分较低")
                        .build();
                
                weakPoints.add(weakPoint);
            }
        }
    }

    /**
     * 生成个性化学习建议
     * Generate personalized learning recommendations
     * 
     * @param userId 用户ID
     * @return 学习建议列表
     */
    public List<LearningRecommendationDto> generateRecommendations(String userId) {
        log.info("Generating learning recommendations for user: {}", userId);
        
        List<LearningRecommendationDto> recommendations = new ArrayList<>();
        
        // 1. 基于薄弱点生成补强建议
        List<WeakPointDto> weakPoints = identifyWeakPoints(userId);
        for (WeakPointDto weakPoint : weakPoints.stream().limit(5).collect(Collectors.toList())) {
            LearningRecommendationDto recommendation = LearningRecommendationDto.builder()
                    .userId(userId)
                    .type("WEAK_POINT_REINFORCEMENT")
                    .priority(mapSeverityToPriority(weakPoint.getSeverity()))
                    .resourceId(weakPoint.getResourceId())
                    .resourceType(weakPoint.getResourceType())
                    .title("补强薄弱知识点")
                    .description(generateWeakPointDescription(weakPoint))
                    .reason(weakPoint.getReason())
                    .estimatedTime(30) // 预计30分钟
                    .build();
            
            recommendations.add(recommendation);
        }
        
        // 2. 基于学习进度生成继续学习建议
        generateProgressBasedRecommendations(userId, recommendations);
        
        // 3. 基于学习模式生成个性化建议
        generatePatternBasedRecommendations(userId, recommendations);
        
        // 4. 基于知识图谱生成学习路径建议
        generatePathBasedRecommendations(userId, recommendations);
        
        // 按优先级排序
        recommendations.sort((a, b) -> Integer.compare(b.getPriority(), a.getPriority()));
        
        log.info("Generated {} recommendations for user: {}", recommendations.size(), userId);
        return recommendations;
    }

    /**
     * 基于学习进度生成建议
     */
    private void generateProgressBasedRecommendations(String userId, 
                                                     List<LearningRecommendationDto> recommendations) {
        List<UserLearningProgress> progressList = progressRepository.findByUserId(userId);
        
        // 找出进行中但未完成的内容
        List<UserLearningProgress> inProgress = progressList.stream()
                .filter(p -> p.getProgress() > 0 && !p.getCompleted())
                .sorted((a, b) -> b.getProgress().compareTo(a.getProgress()))
                .limit(3)
                .collect(Collectors.toList());
        
        for (UserLearningProgress progress : inProgress) {
            LearningRecommendationDto recommendation = LearningRecommendationDto.builder()
                    .userId(userId)
                    .type("CONTINUE_LEARNING")
                    .priority(70)
                    .resourceId(progress.getNodeId())
                    .resourceType("KNOWLEDGE_NODE")
                    .title("继续学习")
                    .description(String.format("您已完成 %d%%，继续加油！", progress.getProgress()))
                    .currentProgress(progress.getProgress())
                    .estimatedTime(calculateRemainingTime(progress))
                    .build();
            
            recommendations.add(recommendation);
        }
    }

    /**
     * 基于学习模式生成建议
     */
    private void generatePatternBasedRecommendations(String userId, 
                                                    List<LearningRecommendationDto> recommendations) {
        String learningPattern = learningBehaviorService.identifyLearningPattern(userId);
        
        switch (learningPattern) {
            case "PASSIVE_LEARNER":
                recommendations.add(LearningRecommendationDto.builder()
                        .userId(userId)
                        .type("PRACTICE_SUGGESTION")
                        .priority(60)
                        .title("增加练习")
                        .description("建议多做一些测验和实验，提高实践能力")
                        .reason("您主要在浏览内容，建议增加实践练习")
                        .build());
                break;
                
            case "QUIZ_FOCUSED":
                recommendations.add(LearningRecommendationDto.builder()
                        .userId(userId)
                        .type("THEORY_SUGGESTION")
                        .priority(60)
                        .title("加强理论学习")
                        .description("建议回顾课程内容，巩固理论基础")
                        .reason("您做了很多测验，建议加强理论学习")
                        .build());
                break;
                
            case "HANDS_ON_LEARNER":
                recommendations.add(LearningRecommendationDto.builder()
                        .userId(userId)
                        .type("BALANCED_LEARNING")
                        .priority(50)
                        .title("保持平衡")
                        .description("您的学习方式很好，继续保持理论与实践的平衡")
                        .reason("您注重实践，这是很好的学习方式")
                        .build());
                break;
        }
    }

    /**
     * 基于知识图谱生成学习路径建议
     */
    private void generatePathBasedRecommendations(String userId, 
                                                 List<LearningRecommendationDto> recommendations) {
        // 获取用户已完成的知识节点
        List<UserLearningProgress> completedProgress = progressRepository
                .findByUserIdAndCompleted(userId, true);
        
        Set<String> completedNodeIds = completedProgress.stream()
                .map(UserLearningProgress::getNodeId)
                .collect(Collectors.toSet());
        
        // 查找可以学习的下一个节点（前置条件已满足）
        List<KnowledgeNode> allNodes = knowledgeNodeRepository.findAll();
        
        for (KnowledgeNode node : allNodes) {
            if (!completedNodeIds.contains(node.getNodeId())) {
                // 检查前置条件是否满足
                // 注意：这里简化处理，实际应该查询Neo4j图数据库
                LearningRecommendationDto recommendation = LearningRecommendationDto.builder()
                        .userId(userId)
                        .type("NEXT_TOPIC")
                        .priority(65)
                        .resourceId(node.getNodeId())
                        .resourceType("KNOWLEDGE_NODE")
                        .title("学习新知识点")
                        .description(node.getTitle())
                        .estimatedTime(node.getEstimatedTime())
                        .build();
                
                recommendations.add(recommendation);
                break; // 只推荐一个
            }
        }
    }

    /**
     * 计算严重程度
     */
    private String calculateSeverity(double failureRate) {
        if (failureRate >= 0.7) return "HIGH";
        if (failureRate >= 0.5) return "MEDIUM";
        return "LOW";
    }

    /**
     * 比较严重程度
     */
    private int compareSeverity(String s1, String s2) {
        Map<String, Integer> severityMap = Map.of(
                "HIGH", 3,
                "MEDIUM", 2,
                "LOW", 1
        );
        return Integer.compare(
                severityMap.getOrDefault(s1, 0),
                severityMap.getOrDefault(s2, 0)
        );
    }

    /**
     * 将严重程度映射到优先级
     */
    private int mapSeverityToPriority(String severity) {
        return switch (severity) {
            case "HIGH" -> 90;
            case "MEDIUM" -> 70;
            case "LOW" -> 50;
            default -> 40;
        };
    }

    /**
     * 生成薄弱点描述
     */
    private String generateWeakPointDescription(WeakPointDto weakPoint) {
        if (weakPoint.getFailureRate() != null) {
            return String.format("该知识点失败率为 %.1f%%，建议重点复习", 
                    weakPoint.getFailureRate() * 100);
        } else if (weakPoint.getAverageScore() != null) {
            return String.format("该知识点平均得分为 %.1f 分，需要加强练习", 
                    weakPoint.getAverageScore());
        } else {
            return "该知识点掌握不够扎实，建议复习";
        }
    }

    /**
     * 计算剩余学习时间
     */
    private int calculateRemainingTime(UserLearningProgress progress) {
        int totalTime = 60; // 假设总时长60分钟
        int remainingPercentage = 100 - progress.getProgress();
        return (int) (totalTime * remainingPercentage / 100.0);
    }
}
