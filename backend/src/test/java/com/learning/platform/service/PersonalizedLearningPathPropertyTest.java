package com.learning.platform.service;

import com.learning.platform.dto.LearningRecommendationDto;
import com.learning.platform.dto.WeakPointDto;
import com.learning.platform.entity.KnowledgeNode;
import com.learning.platform.entity.LearningBehavior;
import com.learning.platform.entity.UserLearningProgress;
import com.learning.platform.enums.ActivityType;
import com.learning.platform.enums.DifficultyLevel;
import com.learning.platform.enums.NodeType;
import com.learning.platform.repository.KnowledgeNodeRepository;
import com.learning.platform.repository.LearningBehaviorRepository;
import com.learning.platform.repository.UserLearningProgressRepository;
import net.jqwik.api.*;
import net.jqwik.api.lifecycle.BeforeProperty;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 个性化学习建议生成属性测试
 * Feature: network-security-learning-platform, Property 17: 个性化学习建议生成
 * 验证: 需求 6.3
 */
class PersonalizedLearningPathPropertyTest {

    private LearningBehaviorRepository learningBehaviorRepository;
    private UserLearningProgressRepository progressRepository;
    private KnowledgeNodeRepository knowledgeNodeRepository;
    private LearningBehaviorService learningBehaviorService;
    private PersonalizationService personalizationService;

    @BeforeProperty
    void setUp() {
        learningBehaviorRepository = Mockito.mock(LearningBehaviorRepository.class);
        progressRepository = Mockito.mock(UserLearningProgressRepository.class);
        knowledgeNodeRepository = Mockito.mock(KnowledgeNodeRepository.class);
        
        learningBehaviorService = new LearningBehaviorService(learningBehaviorRepository);
        personalizationService = new PersonalizationService(
                learningBehaviorService,
                progressRepository,
                knowledgeNodeRepository
        );
    }

    /**
     * 属性 17: 个性化学习建议生成
     * 对于任何学习数据分析结果，系统应该推荐针对薄弱点的知识点补强列表
     * 
     * Feature: network-security-learning-platform, Property 17: 个性化学习建议生成
     * **验证: 需求 6.3**
     */
    @Property(tries = 100)
    void personalizedLearningRecommendationGeneration(
            @ForAll("validUserIds") String userId,
            @ForAll("learningDataWithWeakPoints") LearningDataScenario scenario
    ) {
        // Given: User has learning data with identified weak points
        setupMocksForScenario(userId, scenario);

        // When: Generate personalized recommendations
        List<LearningRecommendationDto> recommendations = 
                personalizationService.generateRecommendations(userId);

        // Then: Verify recommendation generation properties
        
        // 1. Recommendations should always be generated (even if empty for no data)
        assertThat(recommendations).isNotNull();
        
        // 2. If there are weak points, recommendations should include weak point reinforcement
        if (!scenario.weakPoints.isEmpty()) {
            long weakPointRecommendations = recommendations.stream()
                    .filter(r -> "WEAK_POINT_REINFORCEMENT".equals(r.getType()))
                    .count();
            assertThat(weakPointRecommendations)
                    .as("Should have weak point reinforcement recommendations")
                    .isGreaterThan(0);
            
            // 3. Weak point recommendations should reference actual weak points
            List<String> weakPointResourceIds = scenario.weakPoints.stream()
                    .map(WeakPointDto::getResourceId)
                    .collect(Collectors.toList());
            
            recommendations.stream()
                    .filter(r -> "WEAK_POINT_REINFORCEMENT".equals(r.getType()))
                    .forEach(r -> {
                        assertThat(weakPointResourceIds)
                                .as("Recommendation should reference an identified weak point")
                                .contains(r.getResourceId());
                    });
        }
        
        // 4. If there is in-progress content, should have continue learning recommendations
        if (!scenario.inProgressContent.isEmpty()) {
            long continueRecommendations = recommendations.stream()
                    .filter(r -> "CONTINUE_LEARNING".equals(r.getType()))
                    .count();
            assertThat(continueRecommendations)
                    .as("Should have continue learning recommendations for in-progress content")
                    .isGreaterThan(0);
        }
        
        // 5. All recommendations should have valid structure
        assertThat(recommendations).allMatch(r ->
                r.getUserId() != null &&
                r.getType() != null &&
                r.getPriority() != null &&
                r.getTitle() != null &&
                r.getDescription() != null
        );
        
        // 6. Recommendations should be ordered by priority (descending)
        if (recommendations.size() > 1) {
            for (int i = 0; i < recommendations.size() - 1; i++) {
                assertThat(recommendations.get(i).getPriority())
                        .as("Recommendations should be ordered by priority")
                        .isGreaterThanOrEqualTo(recommendations.get(i + 1).getPriority());
            }
        }
        
        // 7. High severity weak points should have high priority recommendations
        scenario.weakPoints.stream()
                .filter(wp -> "HIGH".equals(wp.getSeverity()))
                .forEach(wp -> {
                    boolean hasHighPriorityRecommendation = recommendations.stream()
                            .anyMatch(r -> wp.getResourceId().equals(r.getResourceId()) && 
                                         r.getPriority() >= 80);
                    assertThat(hasHighPriorityRecommendation)
                            .as("High severity weak point should have high priority recommendation")
                            .isTrue();
                });
        
        // 8. All user IDs in recommendations should match the requesting user
        assertThat(recommendations).allMatch(r -> userId.equals(r.getUserId()));
        
        // 9. Priority values should be in valid range [0, 100]
        assertThat(recommendations).allMatch(r -> 
                r.getPriority() >= 0 && r.getPriority() <= 100
        );
        
        // 10. Recommendations should have reasonable estimated times
        assertThat(recommendations).allMatch(r ->
                r.getEstimatedTime() == null || 
                (r.getEstimatedTime() > 0 && r.getEstimatedTime() <= 480) // Max 8 hours
        );
        
        // Verify repository interactions
        verify(learningBehaviorRepository, atLeastOnce()).findFailedBehaviors(userId);
        verify(progressRepository, atLeastOnce()).findByUserId(userId);
        
        // Reset mocks for next iteration
        Mockito.reset(learningBehaviorRepository, progressRepository, knowledgeNodeRepository);
    }

    /**
     * 属性测试：薄弱点优先级映射
     * 验证薄弱点严重程度正确映射到推荐优先级
     */
    @Property(tries = 100)
    void weakPointSeverityToPriorityMapping(
            @ForAll("validUserIds") String userId,
            @ForAll("weakPointsWithDifferentSeverities") List<WeakPointDto> weakPoints
    ) {
        // Given: Weak points with different severity levels
        LearningDataScenario scenario = new LearningDataScenario();
        scenario.weakPoints = weakPoints;
        scenario.behaviors = new ArrayList<>();
        scenario.inProgressContent = new ArrayList<>();
        scenario.completedContent = new ArrayList<>();
        
        setupMocksForScenario(userId, scenario);

        // When: Generate recommendations
        List<LearningRecommendationDto> recommendations = 
                personalizationService.generateRecommendations(userId);

        // Then: Verify severity to priority mapping
        for (WeakPointDto weakPoint : weakPoints) {
            recommendations.stream()
                    .filter(r -> weakPoint.getResourceId().equals(r.getResourceId()))
                    .findFirst()
                    .ifPresent(recommendation -> {
                        // HIGH severity -> priority >= 80
                        if ("HIGH".equals(weakPoint.getSeverity())) {
                            assertThat(recommendation.getPriority())
                                    .as("HIGH severity should map to priority >= 80")
                                    .isGreaterThanOrEqualTo(80);
                        }
                        // MEDIUM severity -> priority >= 60 and < 80
                        else if ("MEDIUM".equals(weakPoint.getSeverity())) {
                            assertThat(recommendation.getPriority())
                                    .as("MEDIUM severity should map to priority 60-79")
                                    .isBetween(60, 79);
                        }
                        // LOW severity -> priority < 60
                        else if ("LOW".equals(weakPoint.getSeverity())) {
                            assertThat(recommendation.getPriority())
                                    .as("LOW severity should map to priority < 60")
                                    .isLessThan(60);
                        }
                    });
        }
        
        Mockito.reset(learningBehaviorRepository, progressRepository, knowledgeNodeRepository);
    }

    /**
     * 属性测试：学习模式适应性推荐
     * 验证系统根据不同学习模式生成适当的建议
     */
    @Property(tries = 100)
    void learningPatternAdaptiveRecommendations(
            @ForAll("validUserIds") String userId,
            @ForAll("learningPatterns") String learningPattern,
            @ForAll("learningBehaviorList") List<LearningBehavior> behaviors
    ) {
        // Given: User with specific learning pattern
        behaviors.forEach(b -> b.setUserId(userId));
        
        when(learningBehaviorRepository.findRecentBehaviors(userId)).thenReturn(behaviors);
        when(learningBehaviorRepository.findFailedBehaviors(userId)).thenReturn(new ArrayList<>());
        when(learningBehaviorRepository.findByUserIdAndResourceId(anyString(), anyString()))
                .thenReturn(new ArrayList<>());
        when(learningBehaviorRepository.findByUserIdAndTimestampBetween(anyString(), any(), any()))
                .thenReturn(behaviors);
        when(progressRepository.findByUserId(userId)).thenReturn(new ArrayList<>());
        when(progressRepository.findByUserIdAndCompleted(userId, true)).thenReturn(new ArrayList<>());
        when(knowledgeNodeRepository.findAll()).thenReturn(new ArrayList<>());
        
        // Mock learning pattern identification
        when(learningBehaviorRepository.findRecentBehaviors(userId)).thenReturn(behaviors);

        // When: Generate recommendations
        List<LearningRecommendationDto> recommendations = 
                personalizationService.generateRecommendations(userId);

        // Then: Verify pattern-based recommendations
        if ("PASSIVE_LEARNER".equals(learningPattern)) {
            // Should suggest more practice
            boolean hasPracticeSuggestion = recommendations.stream()
                    .anyMatch(r -> "PRACTICE_SUGGESTION".equals(r.getType()));
            if (!behaviors.isEmpty()) {
                assertThat(hasPracticeSuggestion)
                        .as("Passive learner should get practice suggestions")
                        .isTrue();
            }
        } else if ("QUIZ_FOCUSED".equals(learningPattern)) {
            // Should suggest theory learning
            boolean hasTheorySuggestion = recommendations.stream()
                    .anyMatch(r -> "THEORY_SUGGESTION".equals(r.getType()));
            if (!behaviors.isEmpty()) {
                assertThat(hasTheorySuggestion)
                        .as("Quiz-focused learner should get theory suggestions")
                        .isTrue();
            }
        }
        
        Mockito.reset(learningBehaviorRepository, progressRepository, knowledgeNodeRepository);
    }

    /**
     * 属性测试：推荐数量合理性
     * 验证推荐数量在合理范围内
     */
    @Property(tries = 100)
    void recommendationCountReasonableness(
            @ForAll("validUserIds") String userId,
            @ForAll("learningDataWithWeakPoints") LearningDataScenario scenario
    ) {
        // Given: Various learning data scenarios
        setupMocksForScenario(userId, scenario);

        // When: Generate recommendations
        List<LearningRecommendationDto> recommendations = 
                personalizationService.generateRecommendations(userId);

        // Then: Verify recommendation count is reasonable
        // 1. Should not be overwhelming (max ~20 recommendations)
        assertThat(recommendations.size())
                .as("Should not generate too many recommendations")
                .isLessThanOrEqualTo(20);
        
        // 2. If there's data, should have at least some recommendations
        boolean hasData = !scenario.weakPoints.isEmpty() || 
                         !scenario.inProgressContent.isEmpty() ||
                         !scenario.behaviors.isEmpty();
        if (hasData) {
            assertThat(recommendations)
                    .as("Should generate recommendations when there's learning data")
                    .isNotEmpty();
        }
        
        // 3. Number of weak point recommendations should not exceed weak points
        long weakPointRecommendations = recommendations.stream()
                .filter(r -> "WEAK_POINT_REINFORCEMENT".equals(r.getType()))
                .count();
        assertThat(weakPointRecommendations)
                .as("Weak point recommendations should not exceed identified weak points")
                .isLessThanOrEqualTo(scenario.weakPoints.size());
        
        Mockito.reset(learningBehaviorRepository, progressRepository, knowledgeNodeRepository);
    }

    /**
     * 属性测试：推荐内容完整性
     * 验证每个推荐都包含必要的信息
     */
    @Property(tries = 100)
    void recommendationContentCompleteness(
            @ForAll("validUserIds") String userId,
            @ForAll("learningDataWithWeakPoints") LearningDataScenario scenario
    ) {
        // Given: Learning data
        setupMocksForScenario(userId, scenario);

        // When: Generate recommendations
        List<LearningRecommendationDto> recommendations = 
                personalizationService.generateRecommendations(userId);

        // Then: Verify each recommendation has complete information
        for (LearningRecommendationDto recommendation : recommendations) {
            // 1. Must have user ID
            assertThat(recommendation.getUserId())
                    .as("Recommendation must have user ID")
                    .isNotNull()
                    .isEqualTo(userId);
            
            // 2. Must have type
            assertThat(recommendation.getType())
                    .as("Recommendation must have type")
                    .isNotNull()
                    .isNotEmpty();
            
            // 3. Must have priority
            assertThat(recommendation.getPriority())
                    .as("Recommendation must have priority")
                    .isNotNull()
                    .isBetween(0, 100);
            
            // 4. Must have title
            assertThat(recommendation.getTitle())
                    .as("Recommendation must have title")
                    .isNotNull()
                    .isNotEmpty();
            
            // 5. Must have description
            assertThat(recommendation.getDescription())
                    .as("Recommendation must have description")
                    .isNotNull()
                    .isNotEmpty();
            
            // 6. Weak point reinforcement must have resource ID
            if ("WEAK_POINT_REINFORCEMENT".equals(recommendation.getType())) {
                assertThat(recommendation.getResourceId())
                        .as("Weak point recommendation must have resource ID")
                        .isNotNull()
                        .isNotEmpty();
            }
            
            // 7. Continue learning must have current progress
            if ("CONTINUE_LEARNING".equals(recommendation.getType())) {
                assertThat(recommendation.getCurrentProgress())
                        .as("Continue learning recommendation must have current progress")
                        .isNotNull()
                        .isBetween(0, 100);
            }
        }
        
        Mockito.reset(learningBehaviorRepository, progressRepository, knowledgeNodeRepository);
    }

    // ==================== Helper Methods ====================

    /**
     * Setup mocks for a learning data scenario
     */
    private void setupMocksForScenario(String userId, LearningDataScenario scenario) {
        // Setup behaviors
        scenario.behaviors.forEach(b -> b.setUserId(userId));
        
        List<LearningBehavior> failedBehaviors = scenario.behaviors.stream()
                .filter(b -> Boolean.FALSE.equals(b.getIsSuccess()))
                .collect(Collectors.toList());
        
        when(learningBehaviorRepository.findFailedBehaviors(userId)).thenReturn(failedBehaviors);
        when(learningBehaviorRepository.findByUserIdAndResourceId(anyString(), anyString()))
                .thenAnswer(invocation -> {
                    String resourceId = invocation.getArgument(1);
                    return scenario.behaviors.stream()
                            .filter(b -> resourceId.equals(b.getResourceId()))
                            .collect(Collectors.toList());
                });
        when(learningBehaviorRepository.findByUserIdAndTimestampBetween(anyString(), any(), any()))
                .thenReturn(scenario.behaviors);
        when(learningBehaviorRepository.findRecentBehaviors(userId))
                .thenReturn(scenario.behaviors);
        
        // Setup progress
        List<UserLearningProgress> allProgress = new ArrayList<>();
        allProgress.addAll(scenario.inProgressContent);
        allProgress.addAll(scenario.completedContent);
        
        when(progressRepository.findByUserId(userId)).thenReturn(allProgress);
        when(progressRepository.findByUserIdAndCompleted(userId, true))
                .thenReturn(scenario.completedContent);
        
        // Setup knowledge nodes
        when(knowledgeNodeRepository.findAll()).thenReturn(new ArrayList<>());
    }

    // ==================== Generators ====================

    /**
     * Generator for valid user IDs
     */
    @Provide
    Arbitrary<String> validUserIds() {
        return Arbitraries.strings()
                .withCharRange('a', 'z')
                .withCharRange('0', '9')
                .withChars('-')
                .ofMinLength(10)
                .ofMaxLength(36)
                .filter(s -> s.contains("-"));
    }

    /**
     * Generator for learning data scenarios with weak points
     */
    @Provide
    Arbitrary<LearningDataScenario> learningDataWithWeakPoints() {
        return Combinators.combine(
                weakPointsList(),
                learningBehaviorList(),
                inProgressContentList(),
                completedContentList()
        ).as((weakPoints, behaviors, inProgress, completed) -> {
            LearningDataScenario scenario = new LearningDataScenario();
            scenario.weakPoints = weakPoints;
            scenario.behaviors = behaviors;
            scenario.inProgressContent = inProgress;
            scenario.completedContent = completed;
            return scenario;
        });
    }

    /**
     * Generator for weak points list
     */
    @Provide
    Arbitrary<List<WeakPointDto>> weakPointsList() {
        return weakPointDto().list().ofMinSize(0).ofMaxSize(10);
    }

    /**
     * Generator for single weak point
     */
    private Arbitrary<WeakPointDto> weakPointDto() {
        return Combinators.combine(
                Arbitraries.strings().alpha().ofLength(10),
                Arbitraries.of("CHAPTER", "QUIZ", "EXPERIMENT", "KNOWLEDGE_NODE"),
                Arbitraries.of("HIGH", "MEDIUM", "LOW"),
                Arbitraries.doubles().between(0.3, 1.0),
                Arbitraries.doubles().between(0.0, 60.0)
        ).as((resourceId, resourceType, severity, failureRate, avgScore) ->
                WeakPointDto.builder()
                        .resourceId(resourceType.toLowerCase() + "-" + resourceId)
                        .resourceType(resourceType)
                        .severity(severity)
                        .failureRate(failureRate)
                        .averageScore(avgScore)
                        .failureCount((int) (failureRate * 10))
                        .reason("测试薄弱点")
                        .build()
        );
    }

    /**
     * Generator for weak points with different severities
     */
    @Provide
    Arbitrary<List<WeakPointDto>> weakPointsWithDifferentSeverities() {
        return Combinators.combine(
                weakPointWithSeverity("HIGH").list().ofMinSize(0).ofMaxSize(3),
                weakPointWithSeverity("MEDIUM").list().ofMinSize(0).ofMaxSize(3),
                weakPointWithSeverity("LOW").list().ofMinSize(0).ofMaxSize(3)
        ).as((high, medium, low) -> {
            List<WeakPointDto> all = new ArrayList<>();
            all.addAll(high);
            all.addAll(medium);
            all.addAll(low);
            return all;
        });
    }

    /**
     * Generator for weak point with specific severity
     */
    private Arbitrary<WeakPointDto> weakPointWithSeverity(String severity) {
        return Combinators.combine(
                Arbitraries.strings().alpha().ofLength(10),
                Arbitraries.of("CHAPTER", "QUIZ", "EXPERIMENT")
        ).as((resourceId, resourceType) -> {
            double failureRate = switch (severity) {
                case "HIGH" -> 0.7 + Math.random() * 0.3;
                case "MEDIUM" -> 0.5 + Math.random() * 0.2;
                default -> 0.3 + Math.random() * 0.2;
            };
            
            return WeakPointDto.builder()
                    .resourceId(resourceType.toLowerCase() + "-" + resourceId)
                    .resourceType(resourceType)
                    .severity(severity)
                    .failureRate(failureRate)
                    .failureCount((int) (failureRate * 10))
                    .build();
        });
    }

    /**
     * Generator for learning behavior lists
     */
    @Provide
    Arbitrary<List<LearningBehavior>> learningBehaviorList() {
        return learningBehavior().list().ofMinSize(0).ofMaxSize(15);
    }

    /**
     * Generator for single learning behavior
     */
    private Arbitrary<LearningBehavior> learningBehavior() {
        return Combinators.combine(
                Arbitraries.of(ActivityType.values()),
                Arbitraries.strings().alpha().ofLength(10),
                Arbitraries.integers().between(60, 3600),
                Arbitraries.doubles().between(0.0, 100.0),
                Arbitraries.integers().between(0, 30)
        ).as((actionType, resourceId, duration, score, daysAgo) -> {
            String resourceType = switch (actionType) {
                case VIEW_CONTENT -> "CHAPTER";
                case SUBMIT_QUIZ -> "QUIZ";
                case SUBMIT_EXPERIMENT -> "EXPERIMENT";
                case CREATE_DISCUSSION -> "DISCUSSION";
                default -> "CONTENT";
            };
            
            return LearningBehavior.builder()
                    .actionType(actionType)
                    .resourceType(resourceType)
                    .resourceId(resourceType.toLowerCase() + "-" + resourceId)
                    .timestamp(LocalDateTime.now().minusDays(daysAgo))
                    .durationSeconds(duration)
                    .score(score)
                    .isSuccess(score >= 60.0)
                    .build();
        });
    }

    /**
     * Generator for in-progress content list
     */
    @Provide
    Arbitrary<List<UserLearningProgress>> inProgressContentList() {
        return inProgressContent().list().ofMinSize(0).ofMaxSize(5);
    }

    /**
     * Generator for single in-progress content
     */
    private Arbitrary<UserLearningProgress> inProgressContent() {
        return Combinators.combine(
                Arbitraries.strings().alpha().ofLength(10),
                Arbitraries.integers().between(1, 99),
                Arbitraries.integers().between(1, 30)
        ).as((nodeId, progress, daysAgo) -> {
            UserLearningProgress ulp = new UserLearningProgress();
            ulp.setNodeId("node-" + nodeId);
            ulp.setProgress(progress);
            ulp.setCompleted(false);
            ulp.setLastAccessed(LocalDateTime.now().minusDays(daysAgo));
            return ulp;
        });
    }

    /**
     * Generator for completed content list
     */
    @Provide
    Arbitrary<List<UserLearningProgress>> completedContentList() {
        return completedContent().list().ofMinSize(0).ofMaxSize(10);
    }

    /**
     * Generator for single completed content
     */
    private Arbitrary<UserLearningProgress> completedContent() {
        return Arbitraries.strings().alpha().ofLength(10)
                .map(nodeId -> {
                    UserLearningProgress ulp = new UserLearningProgress();
                    ulp.setNodeId("node-" + nodeId);
                    ulp.setProgress(100);
                    ulp.setCompleted(true);
                    ulp.setLastAccessed(LocalDateTime.now().minusDays(
                            Arbitraries.integers().between(1, 60).sample()));
                    return ulp;
                });
    }

    /**
     * Generator for learning patterns
     */
    @Provide
    Arbitrary<String> learningPatterns() {
        return Arbitraries.of(
                "NO_DATA", "PASSIVE_LEARNER", "QUIZ_FOCUSED", 
                "HANDS_ON_LEARNER", "BALANCED_LEARNER"
        );
    }

    // ==================== Data Classes ====================

    /**
     * Learning data scenario for testing
     */
    static class LearningDataScenario {
        List<WeakPointDto> weakPoints = new ArrayList<>();
        List<LearningBehavior> behaviors = new ArrayList<>();
        List<UserLearningProgress> inProgressContent = new ArrayList<>();
        List<UserLearningProgress> completedContent = new ArrayList<>();
    }
}
