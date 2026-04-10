package com.learning.platform.service;

import com.learning.platform.dto.*;
import com.learning.platform.entity.LearningBehavior;
import com.learning.platform.entity.UserLearningProgress;
import com.learning.platform.enums.ActivityType;
import com.learning.platform.repository.KnowledgeNodeRepository;
import com.learning.platform.repository.LearningBehaviorRepository;
import com.learning.platform.repository.UserLearningProgressRepository;
import net.jqwik.api.*;
import net.jqwik.api.lifecycle.BeforeProperty;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 学习进度可视化属性测�?
 * Feature: network-security-learning-platform, Property 18: 学习进度可视�?
 * 验证: 需�?6.4
 */
class ProgressVisualizationPropertyTest {

    private UserLearningProgressRepository progressRepository;
    private LearningBehaviorRepository behaviorRepository;
    private KnowledgeNodeRepository knowledgeNodeRepository;
    private LearningBehaviorService learningBehaviorService;
    private ProgressVisualizationService progressVisualizationService;

    @BeforeProperty
    void setUp() {
        progressRepository = Mockito.mock(UserLearningProgressRepository.class);
        behaviorRepository = Mockito.mock(LearningBehaviorRepository.class);
        knowledgeNodeRepository = Mockito.mock(KnowledgeNodeRepository.class);
        
        learningBehaviorService = new LearningBehaviorService(behaviorRepository);
        progressVisualizationService = new ProgressVisualizationService(
                progressRepository,
                learningBehaviorService,
                knowledgeNodeRepository
        );
    }

    /**
     * 属�?18: 学习进度可视�?
     * 对于任何学生的学习进度查询，系统应该提供知识点雷达图和进度仪表板
     * 
     * Feature: network-security-learning-platform, Property 18: 学习进度可视�?
     * **验证: 需�?6.4**
     */
    @Property(tries = 100)
    void progressVisualizationCompleteness(
            @ForAll("validUserIds") String userId,
            @ForAll("userProgressList") List<UserLearningProgress> progressList,
            @ForAll("learningBehaviorList") List<LearningBehavior> behaviors
    ) {
        // Given: User has learning progress and behavior data
        progressList.forEach(p -> p.setUserId(userId));
        behaviors.forEach(b -> b.setUserId(userId));
        
        // Mock repository responses
        when(progressRepository.findByUserId(userId)).thenReturn(progressList);
        when(behaviorRepository.findByUserId(userId)).thenReturn(behaviors);
        when(behaviorRepository.findByUserIdAndTimestampBetween(
                anyString(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(behaviors);
        
        // Mock learning hours calculation
        long totalSeconds = behaviors.stream()
                .mapToLong(b -> b.getDurationSeconds() != null ? b.getDurationSeconds() : 0)
                .sum();
        when(behaviorRepository.calculateTotalLearningDuration(userId))
                .thenReturn(totalSeconds);
        
        // Mock average score calculations
        when(behaviorRepository.calculateAverageScoreByResourceType(anyString(), anyString()))
                .thenReturn(75.0);

        // When: Generate progress visualization
        ProgressVisualizationDto visualization = 
                progressVisualizationService.generateProgressVisualization(userId);

        // Then: Verify visualization completeness
        // 1. Visualization should contain user ID
        assertThat(visualization.getUserId()).isEqualTo(userId);
        
        // 2. Overall progress should be in valid range [0, 100]
        assertThat(visualization.getOverallProgress())
                .isNotNull()
                .isBetween(0.0, 100.0);
        
        // 3. Node counts should be consistent
        assertThat(visualization.getTotalNodes()).isEqualTo(progressList.size());
        assertThat(visualization.getCompletedNodes())
                .isGreaterThanOrEqualTo(0)
                .isLessThanOrEqualTo(progressList.size());
        
        // 4. Total learning hours should be non-negative
        assertThat(visualization.getTotalLearningHours())
                .isNotNull()
                .isGreaterThanOrEqualTo(0.0);
        
        // 5. Radar chart should be present and valid
        RadarChartData radarChart = visualization.getRadarChart();
        assertThat(radarChart).isNotNull();
        assertThat(radarChart.getDimensions())
                .isNotNull()
                .isNotEmpty()
                .allMatch(d -> d != null && !d.isEmpty());
        assertThat(radarChart.getScores())
                .isNotNull()
                .hasSize(radarChart.getDimensions().size())
                .allMatch(score -> score >= 0.0 && score <= 100.0);
        assertThat(radarChart.getMaxValue()).isEqualTo(100.0);
        
        // 6. Dashboard should be present and valid
        DashboardData dashboard = visualization.getDashboard();
        assertThat(dashboard).isNotNull();
        assertThat(dashboard.getWeeklyHours())
                .isNotNull()
                .isGreaterThanOrEqualTo(0.0);
        assertThat(dashboard.getMonthlyHours())
                .isNotNull()
                .isGreaterThanOrEqualTo(0.0);
        assertThat(dashboard.getStreakDays())
                .isNotNull()
                .isGreaterThanOrEqualTo(0);
        assertThat(dashboard.getCompletedQuizzes())
                .isNotNull()
                .isGreaterThanOrEqualTo(0);
        assertThat(dashboard.getCompletedExperiments())
                .isNotNull()
                .isGreaterThanOrEqualTo(0);
        
        // 7. Learning trend should be present
        List<TrendDataPoint> learningTrend = visualization.getLearningTrend();
        assertThat(learningTrend).isNotNull();
        if (!learningTrend.isEmpty()) {
            assertThat(learningTrend).allMatch(point ->
                    point.getDate() != null &&
                    point.getLearningMinutes() != null &&
                    point.getLearningMinutes() >= 0 &&
                    point.getActivitiesCompleted() != null &&
                    point.getActivitiesCompleted() >= 0 &&
                    point.getAverageScore() != null &&
                    point.getAverageScore() >= 0.0 &&
                    point.getAverageScore() <= 100.0
            );
        }
        
        // 8. Module progress should be present
        Map<String, ModuleProgress> moduleProgress = visualization.getModuleProgress();
        assertThat(moduleProgress).isNotNull();
        if (!moduleProgress.isEmpty()) {
            moduleProgress.values().forEach(progress -> {
                assertThat(progress.getModuleName()).isNotNull().isNotEmpty();
                assertThat(progress.getCompletionPercentage())
                        .isNotNull()
                        .isBetween(0.0, 100.0);
                assertThat(progress.getCompletedChapters())
                        .isNotNull()
                        .isGreaterThanOrEqualTo(0);
                assertThat(progress.getTotalChapters())
                        .isNotNull()
                        .isGreaterThanOrEqualTo(progress.getCompletedChapters());
                assertThat(progress.getTimeSpent())
                        .isNotNull()
                        .isGreaterThanOrEqualTo(0.0);
            });
        }
        
        // 9. Recent activities should be present
        List<RecentActivityDto> recentActivities = visualization.getRecentActivities();
        assertThat(recentActivities).isNotNull();
        if (!recentActivities.isEmpty()) {
            assertThat(recentActivities).allMatch(activity ->
                    activity.getActivityType() != null &&
                    activity.getDescription() != null &&
                    activity.getTimestamp() != null
            );
        }
        
        // 10. Verify consistency between different metrics
        if (!progressList.isEmpty()) {
            long completedCount = progressList.stream()
                    .filter(UserLearningProgress::getCompleted)
                    .count();
            assertThat(visualization.getCompletedNodes()).isEqualTo((int) completedCount);
        }
        
        // 11. Dashboard quiz count should match behaviors
        long quizCount = behaviors.stream()
                .filter(b -> b.getActionType() == ActivityType.SUBMIT_QUIZ)
                .count();
        assertThat(dashboard.getCompletedQuizzes()).isEqualTo((int) quizCount);
        
        // 12. Dashboard experiment count should match behaviors
        long experimentCount = behaviors.stream()
                .filter(b -> b.getActionType() == ActivityType.SUBMIT_EXPERIMENT)
                .count();
        assertThat(dashboard.getCompletedExperiments()).isEqualTo((int) experimentCount);
        
        // Verify repository interactions
        verify(progressRepository, atLeastOnce()).findByUserId(userId);
        verify(behaviorRepository, atLeastOnce()).findByUserId(userId);
        
        // Reset mocks for next iteration
        Mockito.reset(progressRepository, behaviorRepository, knowledgeNodeRepository);
    }

    /**
     * 属性测试：雷达图数据一致�?
     * 验证雷达图各维度数据的一致�?
     */
    @Property(tries = 100)
    void radarChartDataConsistency(
            @ForAll("validUserIds") String userId,
            @ForAll("userProgressList") List<UserLearningProgress> progressList
    ) {
        // Given: User has learning progress
        progressList.forEach(p -> p.setUserId(userId));
        
        when(progressRepository.findByUserId(userId)).thenReturn(progressList);
        when(behaviorRepository.findByUserId(userId)).thenReturn(new ArrayList<>());
        when(behaviorRepository.calculateTotalLearningDuration(userId)).thenReturn(0L);
        when(behaviorRepository.findByUserIdAndTimestampBetween(
                anyString(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(new ArrayList<>());
        when(behaviorRepository.calculateAverageScoreByResourceType(anyString(), anyString())).thenReturn(0.0);

        // When: Generate visualization
        ProgressVisualizationDto visualization = 
                progressVisualizationService.generateProgressVisualization(userId);

        // Then: Verify radar chart consistency
        RadarChartData radarChart = visualization.getRadarChart();
        
        // 1. Dimensions and scores should have same size
        assertThat(radarChart.getScores()).hasSize(radarChart.getDimensions().size());
        
        // 2. All dimensions should be unique
        assertThat(radarChart.getDimensions())
                .doesNotHaveDuplicates();
        
        // 3. All scores should be within [0, maxValue]
        radarChart.getScores().forEach(score ->
                assertThat(score).isBetween(0.0, radarChart.getMaxValue())
        );
        
        // 4. If no progress, all scores should be 0
        if (progressList.isEmpty()) {
            assertThat(radarChart.getScores()).allMatch(score -> score == 0.0);
        }
        
        // 5. If all progress is 100%, average should be high
        if (!progressList.isEmpty() && progressList.stream().allMatch(p -> p.getProgress() == 100)) {
            double avgScore = radarChart.getScores().stream()
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .orElse(0.0);
            assertThat(avgScore).isGreaterThan(80.0);
        }
        
        Mockito.reset(progressRepository, behaviorRepository);
    }

    /**
     * 属性测试：仪表板数据准确�?
     * 验证仪表板各项指标的准确�?
     */
    @Property(tries = 100)
    void dashboardDataAccuracy(
            @ForAll("validUserIds") String userId,
            @ForAll("learningBehaviorList") List<LearningBehavior> behaviors
    ) {
        // Given: User has learning behaviors
        behaviors.forEach(b -> b.setUserId(userId));
        
        when(progressRepository.findByUserId(userId)).thenReturn(new ArrayList<>());
        when(behaviorRepository.findByUserId(userId)).thenReturn(behaviors);
        when(behaviorRepository.findByUserIdAndTimestampBetween(
                anyString(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(behaviors);
        when(behaviorRepository.calculateTotalLearningDuration(userId)).thenReturn(0L);
        when(behaviorRepository.calculateAverageScoreByResourceType(anyString(), anyString())).thenReturn(75.0);

        // When: Generate visualization
        ProgressVisualizationDto visualization = 
                progressVisualizationService.generateProgressVisualization(userId);

        // Then: Verify dashboard accuracy
        DashboardData dashboard = visualization.getDashboard();
        
        // 1. Weekly hours should not exceed monthly hours
        assertThat(dashboard.getWeeklyHours())
                .isLessThanOrEqualTo(dashboard.getMonthlyHours());
        
        // 2. Streak days should be reasonable (not more than 365)
        assertThat(dashboard.getStreakDays()).isLessThanOrEqualTo(365);
        
        // 3. Quiz and experiment counts should match behaviors
        long expectedQuizzes = behaviors.stream()
                .filter(b -> b.getActionType() == ActivityType.SUBMIT_QUIZ)
                .count();
        long expectedExperiments = behaviors.stream()
                .filter(b -> b.getActionType() == ActivityType.SUBMIT_EXPERIMENT)
                .count();
        
        assertThat(dashboard.getCompletedQuizzes()).isEqualTo((int) expectedQuizzes);
        assertThat(dashboard.getCompletedExperiments()).isEqualTo((int) expectedExperiments);
        
        // 4. Average scores should be in valid range
        if (dashboard.getAverageQuizScore() != null) {
            assertThat(dashboard.getAverageQuizScore()).isBetween(0.0, 100.0);
        }
        if (dashboard.getAverageExperimentScore() != null) {
            assertThat(dashboard.getAverageExperimentScore()).isBetween(0.0, 100.0);
        }
        
        // 5. If no behaviors, counts should be zero
        if (behaviors.isEmpty()) {
            assertThat(dashboard.getCompletedQuizzes()).isEqualTo(0);
            assertThat(dashboard.getCompletedExperiments()).isEqualTo(0);
            assertThat(dashboard.getStreakDays()).isEqualTo(0);
        }
        
        Mockito.reset(progressRepository, behaviorRepository);
    }

    /**
     * 属性测试：学习趋势时间序列
     * 验证学习趋势数据的时间序列一致�?
     */
    @Property(tries = 100)
    void learningTrendTimeSeriesConsistency(
            @ForAll("validUserIds") String userId,
            @ForAll("learningBehaviorList") List<LearningBehavior> behaviors
    ) {
        // Given: User has learning behaviors
        behaviors.forEach(b -> b.setUserId(userId));
        
        when(progressRepository.findByUserId(userId)).thenReturn(new ArrayList<>());
        when(behaviorRepository.findByUserId(userId)).thenReturn(behaviors);
        when(behaviorRepository.findByUserIdAndTimestampBetween(
                anyString(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(behaviors);
        when(behaviorRepository.calculateTotalLearningDuration(userId)).thenReturn(0L);
        when(behaviorRepository.calculateAverageScoreByResourceType(anyString(), anyString())).thenReturn(0.0);

        // When: Generate visualization
        ProgressVisualizationDto visualization = 
                progressVisualizationService.generateProgressVisualization(userId);

        // Then: Verify learning trend consistency
        List<TrendDataPoint> learningTrend = visualization.getLearningTrend();
        
        // 1. Trend data should be present
        assertThat(learningTrend).isNotNull();
        
        // 2. If present, should have reasonable size (typically 30 days)
        if (!learningTrend.isEmpty()) {
            assertThat(learningTrend.size()).isLessThanOrEqualTo(30);
        }
        
        // 3. All data points should have valid dates
        learningTrend.forEach(point -> {
            assertThat(point.getDate()).isNotNull().matches("\\d{4}-\\d{2}-\\d{2}");
        });
        
        // 4. Learning minutes should be non-negative
        learningTrend.forEach(point -> {
            assertThat(point.getLearningMinutes()).isGreaterThanOrEqualTo(0);
        });
        
        // 5. Activities completed should be non-negative
        learningTrend.forEach(point -> {
            assertThat(point.getActivitiesCompleted()).isGreaterThanOrEqualTo(0);
        });
        
        // 6. Average scores should be in valid range
        learningTrend.forEach(point -> {
            assertThat(point.getAverageScore()).isBetween(0.0, 100.0);
        });
        
        // 7. Dates should be in chronological order
        if (learningTrend.size() > 1) {
            for (int i = 0; i < learningTrend.size() - 1; i++) {
                String date1 = learningTrend.get(i).getDate();
                String date2 = learningTrend.get(i + 1).getDate();
                assertThat(date1.compareTo(date2)).isLessThanOrEqualTo(0);
            }
        }
        
        Mockito.reset(progressRepository, behaviorRepository);
    }

    /**
     * 属性测试：模块进度完整�?
     * 验证各模块进度数据的完整�?
     */
    @Property(tries = 100)
    void moduleProgressCompleteness(
            @ForAll("validUserIds") String userId,
            @ForAll("userProgressList") List<UserLearningProgress> progressList
    ) {
        // Given: User has learning progress
        progressList.forEach(p -> p.setUserId(userId));
        
        when(progressRepository.findByUserId(userId)).thenReturn(progressList);
        when(behaviorRepository.findByUserId(userId)).thenReturn(new ArrayList<>());
        when(behaviorRepository.findByUserIdAndTimestampBetween(
                anyString(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(new ArrayList<>());
        when(behaviorRepository.calculateTotalLearningDuration(userId)).thenReturn(0L);
        when(behaviorRepository.calculateAverageScoreByResourceType(anyString(), anyString())).thenReturn(70.0);

        // When: Generate visualization
        ProgressVisualizationDto visualization = 
                progressVisualizationService.generateProgressVisualization(userId);

        // Then: Verify module progress completeness
        Map<String, ModuleProgress> moduleProgress = visualization.getModuleProgress();
        
        // 1. Module progress should be present
        assertThat(moduleProgress).isNotNull();
        
        // 2. Each module should have valid data
        moduleProgress.values().forEach(progress -> {
            // Module name should not be empty
            assertThat(progress.getModuleName()).isNotNull().isNotEmpty();
            
            // Completion percentage should be consistent with chapter counts
            if (progress.getTotalChapters() > 0) {
                double expectedPercentage = 
                        (double) progress.getCompletedChapters() / progress.getTotalChapters() * 100;
                assertThat(progress.getCompletionPercentage())
                        .isCloseTo(expectedPercentage, within(1.0));
            } else {
                assertThat(progress.getCompletionPercentage()).isEqualTo(0.0);
            }
            
            // Completed chapters should not exceed total
            assertThat(progress.getCompletedChapters())
                    .isLessThanOrEqualTo(progress.getTotalChapters());
            
            // Average score should be in valid range
            assertThat(progress.getAverageScore()).isBetween(0.0, 100.0);
            
            // Time spent should be non-negative
            assertThat(progress.getTimeSpent()).isGreaterThanOrEqualTo(0.0);
        });
        
        // 3. Module names should be unique
        List<String> moduleNames = new ArrayList<>(moduleProgress.keySet());
        assertThat(moduleNames).doesNotHaveDuplicates();
        
        Mockito.reset(progressRepository, behaviorRepository);
    }

    /**
     * 属性测试：最近活动排�?
     * 验证最近活动按时间倒序排列
     */
    @Property(tries = 100)
    void recentActivitiesOrdering(
            @ForAll("validUserIds") String userId,
            @ForAll("learningBehaviorList") List<LearningBehavior> behaviors
    ) {
        // Given: User has learning behaviors with different timestamps
        behaviors.forEach(b -> b.setUserId(userId));
        
        when(progressRepository.findByUserId(userId)).thenReturn(new ArrayList<>());
        when(behaviorRepository.findByUserId(userId)).thenReturn(behaviors);
        when(behaviorRepository.findByUserIdAndTimestampBetween(
                anyString(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(behaviors);
        when(behaviorRepository.calculateTotalLearningDuration(userId)).thenReturn(0L);
        when(behaviorRepository.calculateAverageScoreByResourceType(anyString(), anyString())).thenReturn(0.0);

        // When: Generate visualization
        ProgressVisualizationDto visualization = 
                progressVisualizationService.generateProgressVisualization(userId);

        // Then: Verify recent activities ordering
        List<RecentActivityDto> recentActivities = visualization.getRecentActivities();
        
        // 1. Recent activities should be present
        assertThat(recentActivities).isNotNull();
        
        // 2. Should not exceed 10 items
        assertThat(recentActivities.size()).isLessThanOrEqualTo(10);
        
        // 3. Activities should be in reverse chronological order
        if (recentActivities.size() > 1) {
            for (int i = 0; i < recentActivities.size() - 1; i++) {
                String timestamp1 = recentActivities.get(i).getTimestamp();
                String timestamp2 = recentActivities.get(i + 1).getTimestamp();
                // Later timestamp should come first
                assertThat(timestamp1.compareTo(timestamp2)).isGreaterThanOrEqualTo(0);
            }
        }
        
        // 4. All activities should have required fields
        recentActivities.forEach(activity -> {
            assertThat(activity.getActivityType()).isNotNull();
            assertThat(activity.getDescription()).isNotNull();
            assertThat(activity.getTimestamp()).isNotNull();
        });
        
        Mockito.reset(progressRepository, behaviorRepository);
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
     * Generator for user learning progress lists
     */
    @Provide
    Arbitrary<List<UserLearningProgress>> userProgressList() {
        return Combinators.combine(
                Arbitraries.strings().alpha().ofLength(10),
                Arbitraries.integers().between(0, 100),
                Arbitraries.integers().between(0, 3600),
                Arbitraries.of(true, false)
        ).as((nodeId, progress, timeSpent, completed) ->
                UserLearningProgress.builder()
                        .nodeId("node-" + nodeId)
                        .progress(progress)
                        .timeSpent(timeSpent)
                        .completed(completed)
                        .lastAccessed(LocalDateTime.now().minusDays(
                                Arbitraries.integers().between(0, 30).sample()))
                        .build()
        ).list().ofMinSize(0).ofMaxSize(50);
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
                generateDiscussionBehavior()
        ).list().ofMinSize(0).ofMaxSize(30);
    }

    /**
     * Generate VIEW_CONTENT behavior
     */
    private Arbitrary<LearningBehavior> generateViewContentBehavior() {
        return Combinators.combine(
                Arbitraries.strings().alpha().ofLength(10),
                Arbitraries.integers().between(60, 3600),
                Arbitraries.integers().between(0, 30)
        ).as((resourceId, duration, daysAgo) ->
                LearningBehavior.builder()
                        .actionType(ActivityType.VIEW_CONTENT)
                        .resourceType("CHAPTER")
                        .resourceId("chapter-" + resourceId)
                        .timestamp(LocalDateTime.now().minusDays(daysAgo))
                        .durationSeconds(duration)
                        .isSuccess(true)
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
                Arbitraries.doubles().between(0.0, 100.0),
                Arbitraries.integers().between(0, 30)
        ).as((resourceId, duration, score, daysAgo) ->
                LearningBehavior.builder()
                        .actionType(ActivityType.SUBMIT_QUIZ)
                        .resourceType("QUIZ")
                        .resourceId("quiz-" + resourceId)
                        .timestamp(LocalDateTime.now().minusDays(daysAgo))
                        .durationSeconds(duration)
                        .score(score)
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
                Arbitraries.doubles().between(0.0, 100.0),
                Arbitraries.integers().between(0, 30)
        ).as((resourceId, duration, score, daysAgo) ->
                LearningBehavior.builder()
                        .actionType(ActivityType.SUBMIT_EXPERIMENT)
                        .resourceType("EXPERIMENT")
                        .resourceId("experiment-" + resourceId)
                        .timestamp(LocalDateTime.now().minusDays(daysAgo))
                        .durationSeconds(duration)
                        .score(score)
                        .isSuccess(score >= 60.0)
                        .build()
        );
    }

    /**
     * Generate discussion behavior
     */
    private Arbitrary<LearningBehavior> generateDiscussionBehavior() {
        return Combinators.combine(
                Arbitraries.strings().alpha().ofLength(10),
                Arbitraries.integers().between(60, 600),
                Arbitraries.integers().between(0, 30),
                Arbitraries.of(ActivityType.CREATE_DISCUSSION, ActivityType.REPLY_DISCUSSION)
        ).as((resourceId, duration, daysAgo, actionType) ->
                LearningBehavior.builder()
                        .actionType(actionType)
                        .resourceType("DISCUSSION")
                        .resourceId("discussion-" + resourceId)
                        .timestamp(LocalDateTime.now().minusDays(daysAgo))
                        .durationSeconds(duration)
                        .isSuccess(true)
                        .build()
        );
    }
}
