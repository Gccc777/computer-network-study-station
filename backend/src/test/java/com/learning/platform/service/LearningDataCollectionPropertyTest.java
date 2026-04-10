package com.learning.platform.service;

import com.learning.platform.dto.WeakPointDto;
import com.learning.platform.entity.LearningBehavior;
import com.learning.platform.entity.UserLearningProgress;
import com.learning.platform.enums.ActivityType;
import com.learning.platform.repository.LearningBehaviorRepository;
import com.learning.platform.repository.UserLearningProgressRepository;
import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;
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
 * 学习数据采集和分析属性测试
 * Feature: network-security-learning-platform, Property 16: 学习数据采集和分析
 * 验证: 需求 6.1, 6.2
 */
class LearningDataCollectionPropertyTest {

    private LearningBehaviorRepository learningBehaviorRepository;
    private UserLearningProgressRepository progressRepository;
    private LearningBehaviorService learningBehaviorService;
    private PersonalizationService personalizationService;

    @BeforeProperty
    void setUp() {
        learningBehaviorRepository = Mockito.mock(LearningBehaviorRepository.class);
        progressRepository = Mockito.mock(UserLearningProgressRepository.class);
        
        learningBehaviorService = new LearningBehaviorService(learningBehaviorRepository);
        personalizationService = new PersonalizationService(
                learningBehaviorService,
                progressRepository,
                Mockito.mock(com.learning.platform.repository.KnowledgeNodeRepository.class)
        );
    }

    /**
     * 属性 16: 学习数据采集和分析
     * 对于任何学生的学习活动，系统应该采集行为数据并分析识别薄弱知识点
     * 
     * Feature: network-security-learning-platform, Property 16: 学习数据采集和分析
     * **验证: 需求 6.1, 6.2**
     */
    @Property(tries = 100)
    void learningDataCollectionAndAnalysis(
            @ForAll("validUserIds") String userId,
            @ForAll("learningBehaviorList") List<LearningBehavior> behaviors
    ) {
        // Given: User has learning activities
        // Mock repository to return the behaviors
        when(learningBehaviorRepository.save(any(LearningBehavior.class)))
                .thenAnswer(invocation -> {
                    LearningBehavior behavior = invocation.getArgument(0);
                    if (behavior.getId() == null) {
                        behavior.setId("behavior-" + System.nanoTime());
                    }
                    return behavior;
                });
        
        when(learningBehaviorRepository.saveAll(any(List.class)))
                .thenAnswer(invocation -> {
                    List<LearningBehavior> behaviorList = invocation.getArgument(0);
                    behaviorList.forEach(b -> {
                        if (b.getId() == null) {
                            b.setId("behavior-" + System.nanoTime());
                        }
                    });
                    return behaviorList;
                });

        // When: Record learning behaviors
        List<LearningBehavior> recordedBehaviors = new ArrayList<>();
        for (LearningBehavior behavior : behaviors) {
            behavior.setUserId(userId);
            LearningBehavior recorded = learningBehaviorService.recordBehavior(behavior);
            recordedBehaviors.add(recorded);
        }

        // Then: Verify data collection integrity
        // 1. All behaviors should be recorded with IDs
        assertThat(recordedBehaviors).hasSize(behaviors.size());
        assertThat(recordedBehaviors).allMatch(b -> b.getId() != null && !b.getId().isEmpty());
        
        // 2. All behaviors should have timestamps
        assertThat(recordedBehaviors).allMatch(b -> b.getTimestamp() != null);
        
        // 3. All behaviors should be associated with the correct user
        assertThat(recordedBehaviors).allMatch(b -> b.getUserId().equals(userId));
        
        // 4. Action types should be preserved
        assertThat(recordedBehaviors.stream().map(LearningBehavior::getActionType).collect(Collectors.toList()))
                .containsExactlyElementsOf(behaviors.stream().map(LearningBehavior::getActionType).collect(Collectors.toList()));
        
        // 5. Resource IDs should be preserved
        assertThat(recordedBehaviors.stream().map(LearningBehavior::getResourceId).collect(Collectors.toList()))
                .containsExactlyElementsOf(behaviors.stream().map(LearningBehavior::getResourceId).collect(Collectors.toList()));

        // Setup for weak point analysis
        List<LearningBehavior> failedBehaviors = recordedBehaviors.stream()
                .filter(b -> Boolean.FALSE.equals(b.getIsSuccess()))
                .collect(Collectors.toList());
        
        when(learningBehaviorRepository.findByUserId(userId)).thenReturn(recordedBehaviors);
        when(learningBehaviorRepository.findFailedBehaviors(userId)).thenReturn(failedBehaviors);
        when(learningBehaviorRepository.findByUserIdAndResourceId(anyString(), anyString()))
                .thenAnswer(invocation -> {
                    String resourceId = invocation.getArgument(1);
                    return recordedBehaviors.stream()
                            .filter(b -> resourceId.equals(b.getResourceId()))
                            .collect(Collectors.toList());
                });
        
        when(progressRepository.findByUserId(userId)).thenReturn(new ArrayList<>());
        when(learningBehaviorRepository.findByUserIdAndTimestampBetween(anyString(), any(), any()))
                .thenReturn(recordedBehaviors);

        // When: Analyze weak points
        List<WeakPointDto> weakPoints = personalizationService.identifyWeakPoints(userId);

        // Then: Verify analysis results
        // 6. Weak points should be identified if there are failures
        if (!failedBehaviors.isEmpty()) {
            // Calculate failure rate for each resource
            var failuresByResource = failedBehaviors.stream()
                    .filter(b -> b.getResourceId() != null)
                    .collect(Collectors.groupingBy(LearningBehavior::getResourceId));
            
            for (var entry : failuresByResource.entrySet()) {
                String resourceId = entry.getKey();
                List<LearningBehavior> failures = entry.getValue();
                List<LearningBehavior> allForResource = recordedBehaviors.stream()
                        .filter(b -> resourceId.equals(b.getResourceId()))
                        .collect(Collectors.toList());
                
                double failureRate = (double) failures.size() / allForResource.size();
                
                // If failure rate > 30%, should be identified as weak point
                if (failureRate > 0.3) {
                    boolean foundWeakPoint = weakPoints.stream()
                            .anyMatch(wp -> resourceId.equals(wp.getResourceId()));
                    assertThat(foundWeakPoint)
                            .as("Resource %s with failure rate %.2f should be identified as weak point", 
                                resourceId, failureRate)
                            .isTrue();
                }
            }
        }
        
        // 7. All identified weak points should have valid data
        assertThat(weakPoints).allMatch(wp -> 
                wp.getResourceId() != null && 
                !wp.getResourceId().isEmpty() &&
                wp.getSeverity() != null
        );
        
        // 8. Weak points should be ordered by severity
        if (weakPoints.size() > 1) {
            for (int i = 0; i < weakPoints.size() - 1; i++) {
                String currentSeverity = weakPoints.get(i).getSeverity();
                String nextSeverity = weakPoints.get(i + 1).getSeverity();
                int comparison = compareSeverity(currentSeverity, nextSeverity);
                assertThat(comparison).isGreaterThanOrEqualTo(0);
            }
        }
        
        // Verify repository interactions
        verify(learningBehaviorRepository, atLeastOnce()).save(any(LearningBehavior.class));
        
        // Reset mocks for next iteration
        Mockito.reset(learningBehaviorRepository, progressRepository);
    }

    /**
     * 属性测试：批量记录学习行为
     * 验证批量记录功能的完整性
     */
    @Property(tries = 100)
    void batchLearningBehaviorRecording(
            @ForAll("validUserIds") String userId,
            @ForAll("learningBehaviorList") List<LearningBehavior> behaviors
    ) {
        // Given: Multiple learning behaviors
        behaviors.forEach(b -> b.setUserId(userId));
        
        when(learningBehaviorRepository.saveAll(any(List.class)))
                .thenAnswer(invocation -> {
                    List<LearningBehavior> behaviorList = invocation.getArgument(0);
                    behaviorList.forEach(b -> {
                        if (b.getId() == null) {
                            b.setId("behavior-" + System.nanoTime());
                        }
                    });
                    return behaviorList;
                });

        // When: Record behaviors in batch
        List<LearningBehavior> recorded = learningBehaviorService.recordBehaviors(behaviors);

        // Then: Verify batch recording integrity
        // 1. All behaviors should be recorded
        assertThat(recorded).hasSize(behaviors.size());
        
        // 2. All should have IDs
        assertThat(recorded).allMatch(b -> b.getId() != null);
        
        // 3. All should have timestamps
        assertThat(recorded).allMatch(b -> b.getTimestamp() != null);
        
        // 4. All should belong to the same user
        assertThat(recorded).allMatch(b -> b.getUserId().equals(userId));
        
        // 5. Order should be preserved
        for (int i = 0; i < behaviors.size(); i++) {
            assertThat(recorded.get(i).getActionType()).isEqualTo(behaviors.get(i).getActionType());
            assertThat(recorded.get(i).getResourceId()).isEqualTo(behaviors.get(i).getResourceId());
        }
        
        verify(learningBehaviorRepository).saveAll(any(List.class));
        Mockito.reset(learningBehaviorRepository);
    }

    /**
     * 属性测试：学习时长计算
     * 验证学习时长统计的准确性
     */
    @Property(tries = 100)
    void learningDurationCalculation(
            @ForAll("validUserIds") String userId,
            @ForAll("learningBehaviorList") List<LearningBehavior> behaviors
    ) {
        // Given: Behaviors with duration data
        behaviors.forEach(b -> b.setUserId(userId));
        
        long expectedTotalSeconds = behaviors.stream()
                .mapToLong(b -> b.getDurationSeconds() != null ? b.getDurationSeconds() : 0)
                .sum();
        
        when(learningBehaviorRepository.calculateTotalLearningDuration(userId))
                .thenReturn(expectedTotalSeconds);

        // When: Calculate total learning hours
        double hours = learningBehaviorService.calculateTotalLearningHours(userId);

        // Then: Verify calculation accuracy
        double expectedHours = expectedTotalSeconds / 3600.0;
        assertThat(hours).isEqualTo(expectedHours);
        
        // Hours should be non-negative
        assertThat(hours).isGreaterThanOrEqualTo(0.0);
        
        verify(learningBehaviorRepository).calculateTotalLearningDuration(userId);
        Mockito.reset(learningBehaviorRepository);
    }

    /**
     * 属性测试：学习活跃度分析
     * 验证活跃度计算的合理性
     */
    @Property(tries = 100)
    void activityLevelAnalysis(
            @ForAll("validUserIds") String userId,
            @ForAll("learningBehaviorList") List<LearningBehavior> behaviors,
            @ForAll @IntRange(min = 1, max = 30) int days
    ) {
        // Given: Recent learning behaviors
        LocalDateTime now = LocalDateTime.now();
        behaviors.forEach(b -> {
            b.setUserId(userId);
            b.setTimestamp(now.minusDays(days / 2)); // Within the time range
        });
        
        when(learningBehaviorRepository.findByUserIdAndTimestampBetween(
                anyString(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(behaviors);

        // When: Analyze activity level
        double activityLevel = learningBehaviorService.analyzeActivityLevel(userId, days);

        // Then: Verify activity level properties
        // 1. Activity level should be in valid range [0, 100]
        assertThat(activityLevel).isBetween(0.0, 100.0);
        
        // 2. More behaviors should result in higher activity
        if (behaviors.isEmpty()) {
            assertThat(activityLevel).isEqualTo(0.0);
        } else {
            assertThat(activityLevel).isGreaterThan(0.0);
        }
        
        // 3. Activity level should increase with behavior count
        if (behaviors.size() >= 10) {
            assertThat(activityLevel).isGreaterThan(25.0);
        }
        
        verify(learningBehaviorRepository).findByUserIdAndTimestampBetween(
                anyString(), any(LocalDateTime.class), any(LocalDateTime.class));
        Mockito.reset(learningBehaviorRepository);
    }

    /**
     * 属性测试：学习模式识别
     * 验证学习模式识别的一致性
     */
    @Property(tries = 100)
    void learningPatternIdentification(
            @ForAll("validUserIds") String userId,
            @ForAll("learningBehaviorList") List<LearningBehavior> behaviors
    ) {
        // Given: Learning behaviors with different action types
        behaviors.forEach(b -> b.setUserId(userId));
        
        when(learningBehaviorRepository.findRecentBehaviors(userId))
                .thenReturn(behaviors);

        // When: Identify learning pattern
        String pattern = learningBehaviorService.identifyLearningPattern(userId);

        // Then: Verify pattern identification
        // 1. Pattern should be one of the defined types
        assertThat(pattern).isIn(
                "NO_DATA", "PASSIVE_LEARNER", "QUIZ_FOCUSED", 
                "HANDS_ON_LEARNER", "BALANCED_LEARNER"
        );
        
        // 2. Empty behaviors should result in NO_DATA
        if (behaviors.isEmpty()) {
            assertThat(pattern).isEqualTo("NO_DATA");
        } else {
            assertThat(pattern).isNotEqualTo("NO_DATA");
        }
        
        // 3. Pattern should match behavior distribution
        long viewCount = behaviors.stream()
                .filter(b -> b.getActionType() == ActivityType.VIEW_CONTENT)
                .count();
        long quizCount = behaviors.stream()
                .filter(b -> b.getActionType() == ActivityType.SUBMIT_QUIZ)
                .count();
        long experimentCount = behaviors.stream()
                .filter(b -> b.getActionType() == ActivityType.SUBMIT_EXPERIMENT)
                .count();
        
        if (!behaviors.isEmpty()) {
            if (viewCount > quizCount + experimentCount) {
                assertThat(pattern).isEqualTo("PASSIVE_LEARNER");
            } else if (quizCount > viewCount) {
                assertThat(pattern).isEqualTo("QUIZ_FOCUSED");
            } else if (experimentCount > 0) {
                assertThat(pattern).isEqualTo("HANDS_ON_LEARNER");
            } else {
                assertThat(pattern).isEqualTo("BALANCED_LEARNER");
            }
        }
        
        verify(learningBehaviorRepository).findRecentBehaviors(userId);
        Mockito.reset(learningBehaviorRepository);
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
     * Generator for learning behavior lists
     */
    @Provide
    Arbitrary<List<LearningBehavior>> learningBehaviorList() {
        return Arbitraries.oneOf(
                generateViewContentBehavior(),
                generateQuizBehavior(),
                generateExperimentBehavior(),
                generateQuestionBehavior()
        ).list().ofMinSize(0).ofMaxSize(20);
    }

    /**
     * Generate VIEW_CONTENT behavior
     */
    private Arbitrary<LearningBehavior> generateViewContentBehavior() {
        return Combinators.combine(
                Arbitraries.strings().alpha().ofLength(10),
                Arbitraries.integers().between(60, 3600),
                Arbitraries.integers().between(0, 100)
        ).as((resourceId, duration, completion) -> 
                LearningBehavior.builder()
                        .actionType(ActivityType.VIEW_CONTENT)
                        .resourceType("CHAPTER")
                        .resourceId("chapter-" + resourceId)
                        .timestamp(LocalDateTime.now().minusDays(Arbitraries.integers().between(0, 30).sample()))
                        .durationSeconds(duration)
                        .completionPercentage(completion)
                        .isSuccess(completion >= 80)
                        .build()
        );
    }

    /**
     * Generate SUBMIT_QUIZ behavior
     */
    private Arbitrary<LearningBehavior> generateQuizBehavior() {
        return Combinators.combine(
                Arbitraries.strings().alpha().ofLength(10),
                Arbitraries.integers().between(300, 1800),
                Arbitraries.doubles().between(0.0, 100.0)
        ).as((resourceId, duration, score) ->
                LearningBehavior.builder()
                        .actionType(ActivityType.SUBMIT_QUIZ)
                        .resourceType("QUIZ")
                        .resourceId("quiz-" + resourceId)
                        .timestamp(LocalDateTime.now().minusDays(Arbitraries.integers().between(0, 30).sample()))
                        .durationSeconds(duration)
                        .score(score)
                        .completionPercentage(100)
                        .isSuccess(score >= 60.0)
                        .build()
        );
    }

    /**
     * Generate SUBMIT_EXPERIMENT behavior
     */
    private Arbitrary<LearningBehavior> generateExperimentBehavior() {
        return Combinators.combine(
                Arbitraries.strings().alpha().ofLength(10),
                Arbitraries.integers().between(1800, 7200),
                Arbitraries.doubles().between(0.0, 100.0)
        ).as((resourceId, duration, score) ->
                LearningBehavior.builder()
                        .actionType(ActivityType.SUBMIT_EXPERIMENT)
                        .resourceType("EXPERIMENT")
                        .resourceId("experiment-" + resourceId)
                        .timestamp(LocalDateTime.now().minusDays(Arbitraries.integers().between(0, 30).sample()))
                        .durationSeconds(duration)
                        .score(score)
                        .completionPercentage(100)
                        .isSuccess(score >= 60.0)
                        .build()
        );
    }

    /**
     * Generate CREATE_DISCUSSION behavior
     */
    private Arbitrary<LearningBehavior> generateQuestionBehavior() {
        return Combinators.combine(
                Arbitraries.strings().alpha().ofLength(10),
                Arbitraries.integers().between(60, 600)
        ).as((resourceId, duration) ->
                LearningBehavior.builder()
                        .actionType(ActivityType.CREATE_DISCUSSION)
                        .resourceType("DISCUSSION")
                        .resourceId("discussion-" + resourceId)
                        .timestamp(LocalDateTime.now().minusDays(Arbitraries.integers().between(0, 30).sample()))
                        .durationSeconds(duration)
                        .isSuccess(true)
                        .build()
        );
    }

    // ==================== Helper Methods ====================

    /**
     * Compare severity levels
     */
    private int compareSeverity(String s1, String s2) {
        int v1 = getSeverityValue(s1);
        int v2 = getSeverityValue(s2);
        return Integer.compare(v1, v2);
    }

    private int getSeverityValue(String severity) {
        return switch (severity) {
            case "HIGH" -> 3;
            case "MEDIUM" -> 2;
            case "LOW" -> 1;
            default -> 0;
        };
    }
}
