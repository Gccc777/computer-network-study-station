package com.learning.platform.service;

import com.learning.platform.entity.Achievement;
import com.learning.platform.entity.Badge;
import com.learning.platform.entity.LearningBehavior;
import com.learning.platform.entity.UserLearningProgress;
import com.learning.platform.enums.ActivityType;
import com.learning.platform.repository.AchievementRepository;
import com.learning.platform.repository.BadgeRepository;
import com.learning.platform.repository.UserLearningProgressRepository;
import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.lifecycle.BeforeProperty;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 激励系统触发属性测试
 * Feature: network-security-learning-platform, Property 19: 激励系统触发
 * 验证: 需求 6.5
 */
class AchievementSystemPropertyTest {

    private AchievementRepository achievementRepository;
    private BadgeRepository badgeRepository;
    private LearningBehaviorService learningBehaviorService;
    private UserLearningProgressRepository progressRepository;
    private AchievementService achievementService;

    @BeforeProperty
    void setUp() {
        achievementRepository = Mockito.mock(AchievementRepository.class);
        badgeRepository = Mockito.mock(BadgeRepository.class);
        progressRepository = Mockito.mock(UserLearningProgressRepository.class);
        
        com.learning.platform.repository.LearningBehaviorRepository behaviorRepository = 
                Mockito.mock(com.learning.platform.repository.LearningBehaviorRepository.class);
        learningBehaviorService = new LearningBehaviorService(behaviorRepository);
        
        achievementService = new AchievementService(
                achievementRepository,
                badgeRepository,
                learningBehaviorService,
                progressRepository
        );
    }

    /**
     * 属性 19: 激励系统触发
     * 对于任何学生达成的学习目标，系统应该解锁相应的奖励和徽章
     * 
     * Feature: network-security-learning-platform, Property 19: 激励系统触发
     * **验证: 需求 6.5**
     */
    @Property(tries = 100)
    void achievementSystemTrigger(
            @ForAll("validUserIds") String userId,
            @ForAll("achievementScenarios") AchievementScenario scenario
    ) {
        // Given: User has achievements and learning data
        List<Achievement> userAchievements = scenario.getAchievements();
        userAchievements.forEach(a -> a.setUserId(userId));
        
        // Mock repository responses
        when(achievementRepository.findByUserIdAndUnlockedFalse(userId))
                .thenReturn(userAchievements.stream()
                        .filter(a -> !a.isUnlocked())
                        .collect(Collectors.toList()));
        
        when(achievementRepository.save(any(Achievement.class)))
                .thenAnswer(invocation -> {
                    Achievement achievement = invocation.getArgument(0);
                    if (achievement.getId() == null) {
                        achievement.setId("achievement-" + System.nanoTime());
                    }
                    return achievement;
                });
        
        // Mock learning behavior service
        com.learning.platform.repository.LearningBehaviorRepository behaviorRepository = 
                learningBehaviorService.getLearningBehaviorRepository();
        when(behaviorRepository.findByUserId(userId))
                .thenReturn(scenario.getBehaviors());
        when(behaviorRepository.findByUserIdAndTimestampBetween(anyString(), any(), any()))
                .thenReturn(scenario.getBehaviors());
        
        // Mock progress repository
        when(progressRepository.findByUserIdAndCompletedTrue(userId))
                .thenReturn(scenario.getCompletedProgress());

        // When: Check and update achievements
        List<Achievement> newlyUnlocked = achievementService.checkAndUpdateAchievements(userId);

        // Then: Verify achievement system behavior
        // 1. All newly unlocked achievements should be marked as unlocked
        assertThat(newlyUnlocked).allMatch(Achievement::isUnlocked);
        
        // 2. All newly unlocked achievements should have unlock timestamps
        assertThat(newlyUnlocked).allMatch(a -> a.getUnlockedAt() != null);
        
        // 3. All newly unlocked achievements should have reached target progress
        assertThat(newlyUnlocked).allMatch(a -> 
                a.getCurrentProgress() >= a.getTargetProgress());
        
        // 4. All newly unlocked achievements should belong to the user
        assertThat(newlyUnlocked).allMatch(a -> a.getUserId().equals(userId));
        
        // 5. Unlocked achievements should have valid reward points
        assertThat(newlyUnlocked).allMatch(a -> 
                a.getRewardPoints() != null && a.getRewardPoints() >= 0);
        
        // 6. Achievement progress should be updated correctly based on scenario
        for (Achievement achievement : userAchievements) {
            if (shouldBeUnlocked(achievement, scenario)) {
                // Verify the achievement was processed
                verify(achievementRepository, atLeastOnce()).save(argThat(a -> 
                        a.getAchievementType().equals(achievement.getAchievementType()) &&
                        a.getUserId().equals(userId)
                ));
            }
        }
        
        // 7. No duplicate unlocks should occur
        List<String> unlockedTypes = newlyUnlocked.stream()
                .map(Achievement::getAchievementType)
                .collect(Collectors.toList());
        assertThat(unlockedTypes).doesNotHaveDuplicates();
        
        // 8. All unlocked achievements should be visible
        assertThat(newlyUnlocked).allMatch(Achievement::getVisible);
        
        // Verify repository interactions
        verify(achievementRepository).findByUserIdAndUnlockedFalse(userId);
        
        // Reset mocks for next iteration
        Mockito.reset(achievementRepository, badgeRepository, progressRepository, behaviorRepository);
    }

    /**
     * 属性测试：手动授予成就
     * 验证手动授予成就的完整性
     */
    @Property(tries = 100)
    void manualAchievementAward(
            @ForAll("validUserIds") String userId,
            @ForAll("validBadges") Badge badge
    ) {
        // Given: A badge exists in the system
        when(badgeRepository.findByCode(badge.getCode()))
                .thenReturn(Optional.of(badge));
        
        when(achievementRepository.findByUserIdAndBadgeId(userId, badge.getId()))
                .thenReturn(Optional.empty());
        
        when(achievementRepository.save(any(Achievement.class)))
                .thenAnswer(invocation -> {
                    Achievement achievement = invocation.getArgument(0);
                    if (achievement.getId() == null) {
                        achievement.setId("achievement-" + System.nanoTime());
                    }
                    return achievement;
                });

        // When: Manually award achievement
        Achievement awarded = achievementService.awardAchievement(userId, badge.getCode());

        // Then: Verify manual award properties
        // 1. Achievement should be unlocked immediately
        assertThat(awarded.isUnlocked()).isTrue();
        
        // 2. Achievement should have unlock timestamp
        assertThat(awarded.getUnlockedAt()).isNotNull();
        
        // 3. Achievement should belong to the user
        assertThat(awarded.getUserId()).isEqualTo(userId);
        
        // 4. Achievement should reference the badge
        assertThat(awarded.getBadgeId()).isEqualTo(badge.getId());
        
        // 5. Achievement should have badge properties
        assertThat(awarded.getName()).isEqualTo(badge.getName());
        assertThat(awarded.getDescription()).isEqualTo(badge.getDescription());
        assertThat(awarded.getRewardPoints()).isEqualTo(badge.getRewardPoints());
        
        // 6. Achievement should be visible
        assertThat(awarded.getVisible()).isTrue();
        
        // 7. Progress should be at target
        assertThat(awarded.getCurrentProgress()).isEqualTo(awarded.getTargetProgress());
        
        verify(badgeRepository).findByCode(badge.getCode());
        verify(achievementRepository).save(any(Achievement.class));
        
        Mockito.reset(achievementRepository, badgeRepository);
    }

    /**
     * 属性测试：成就初始化
     * 验证用户成就系统初始化的完整性
     */
    @Property(tries = 100)
    void achievementInitialization(
            @ForAll("validUserIds") String userId,
            @ForAll("badgeList") List<Badge> activeBadges
    ) {
        // Given: Active badges exist in the system
        when(badgeRepository.findByActiveTrue()).thenReturn(activeBadges);
        
        when(achievementRepository.existsByUserIdAndBadgeId(anyString(), anyString()))
                .thenReturn(false);
        
        List<Achievement> savedAchievements = new ArrayList<>();
        when(achievementRepository.save(any(Achievement.class)))
                .thenAnswer(invocation -> {
                    Achievement achievement = invocation.getArgument(0);
                    if (achievement.getId() == null) {
                        achievement.setId("achievement-" + System.nanoTime());
                    }
                    savedAchievements.add(achievement);
                    return achievement;
                });

        // When: Initialize user achievements
        achievementService.initializeUserAchievements(userId);

        // Then: Verify initialization properties
        // 1. One achievement should be created for each active badge
        assertThat(savedAchievements).hasSize(activeBadges.size());
        
        // 2. All achievements should belong to the user
        assertThat(savedAchievements).allMatch(a -> a.getUserId().equals(userId));
        
        // 3. All achievements should be initially locked
        assertThat(savedAchievements).allMatch(a -> !a.isUnlocked());
        
        // 4. All achievements should have zero initial progress
        assertThat(savedAchievements).allMatch(a -> a.getCurrentProgress() == 0);
        
        // 5. All achievements should have valid target progress
        assertThat(savedAchievements).allMatch(a -> 
                a.getTargetProgress() != null && a.getTargetProgress() > 0);
        
        // 6. All achievements should reference their badges
        for (int i = 0; i < activeBadges.size(); i++) {
            Badge badge = activeBadges.get(i);
            boolean found = savedAchievements.stream()
                    .anyMatch(a -> a.getBadgeId().equals(badge.getId()));
            assertThat(found).isTrue();
        }
        
        // 7. Achievement properties should match badge properties
        for (Achievement achievement : savedAchievements) {
            Badge correspondingBadge = activeBadges.stream()
                    .filter(b -> b.getId().equals(achievement.getBadgeId()))
                    .findFirst()
                    .orElse(null);
            
            if (correspondingBadge != null) {
                assertThat(achievement.getName()).isEqualTo(correspondingBadge.getName());
                assertThat(achievement.getDescription()).isEqualTo(correspondingBadge.getDescription());
                assertThat(achievement.getRewardPoints()).isEqualTo(correspondingBadge.getRewardPoints());
            }
        }
        
        verify(badgeRepository).findByActiveTrue();
        verify(achievementRepository, times(activeBadges.size())).save(any(Achievement.class));
        
        Mockito.reset(achievementRepository, badgeRepository);
    }

    /**
     * 属性测试：总积分计算
     * 验证用户总积分计算的准确性
     */
    @Property(tries = 100)
    void totalPointsCalculation(
            @ForAll("validUserIds") String userId,
            @ForAll("unlockedAchievementList") List<Achievement> unlockedAchievements
    ) {
        // Given: User has unlocked achievements
        unlockedAchievements.forEach(a -> {
            a.setUserId(userId);
            a.unlock();
        });
        
        int expectedPoints = unlockedAchievements.stream()
                .mapToInt(a -> a.getRewardPoints() != null ? a.getRewardPoints() : 0)
                .sum();
        
        when(achievementRepository.calculateTotalRewardPoints(userId))
                .thenReturn(expectedPoints);

        // When: Calculate total points
        int totalPoints = achievementService.calculateTotalPoints(userId);

        // Then: Verify calculation properties
        // 1. Total points should match sum of reward points
        assertThat(totalPoints).isEqualTo(expectedPoints);
        
        // 2. Total points should be non-negative
        assertThat(totalPoints).isGreaterThanOrEqualTo(0);
        
        // 3. If no achievements, points should be zero
        if (unlockedAchievements.isEmpty()) {
            assertThat(totalPoints).isEqualTo(0);
        }
        
        // 4. More achievements should result in more points
        if (unlockedAchievements.size() > 5) {
            assertThat(totalPoints).isGreaterThan(0);
        }
        
        verify(achievementRepository).calculateTotalRewardPoints(userId);
        
        Mockito.reset(achievementRepository);
    }

    /**
     * 属性测试：成就进度更新
     * 验证成就进度更新的正确性
     */
    @Property(tries = 100)
    void achievementProgressUpdate(
            @ForAll("validAchievements") Achievement achievement,
            @ForAll @IntRange(min = 0, max = 200) int newProgress
    ) {
        // Given: An achievement with initial progress
        int initialProgress = achievement.getCurrentProgress();
        int targetProgress = achievement.getTargetProgress();
        boolean wasUnlocked = achievement.isUnlocked();

        // When: Update progress
        achievement.updateProgress(newProgress);

        // Then: Verify progress update properties
        // 1. Progress should not exceed target
        assertThat(achievement.getCurrentProgress()).isLessThanOrEqualTo(targetProgress);
        
        // 2. If new progress >= target, achievement should be unlocked
        if (newProgress >= targetProgress) {
            assertThat(achievement.isUnlocked()).isTrue();
            assertThat(achievement.getUnlockedAt()).isNotNull();
        }
        
        // 3. Progress should be updated to min(newProgress, target)
        int expectedProgress = Math.min(newProgress, targetProgress);
        assertThat(achievement.getCurrentProgress()).isEqualTo(expectedProgress);
        
        // 4. Update timestamp should be set
        assertThat(achievement.getUpdatedAt()).isNotNull();
        
        // 5. Once unlocked, should remain unlocked
        if (wasUnlocked) {
            assertThat(achievement.isUnlocked()).isTrue();
        }
        
        // 6. Completion percentage should be accurate
        double expectedPercentage = (double) achievement.getCurrentProgress() / targetProgress * 100;
        assertThat(achievement.getCompletionPercentage()).isEqualTo(expectedPercentage);
    }

    /**
     * 属性测试：接近完成的成就查询
     * 验证接近完成成就的识别
     */
    @Property(tries = 100)
    void nearCompletionAchievements(
            @ForAll("validUserIds") String userId,
            @ForAll("achievementList") List<Achievement> achievements
    ) {
        // Given: User has various achievements with different progress
        achievements.forEach(a -> a.setUserId(userId));
        
        List<Achievement> nearCompletion = achievements.stream()
                .filter(a -> !a.isUnlocked())
                .filter(a -> {
                    double percentage = (double) a.getCurrentProgress() / a.getTargetProgress() * 100;
                    return percentage >= 80;
                })
                .collect(Collectors.toList());
        
        when(achievementRepository.findNearCompletionAchievements(userId))
                .thenReturn(nearCompletion);

        // When: Get near completion achievements
        List<Achievement> result = achievementService.getNearCompletionAchievements(userId);

        // Then: Verify near completion properties
        // 1. All returned achievements should be unlocked = false
        assertThat(result).allMatch(a -> !a.isUnlocked());
        
        // 2. All returned achievements should have progress >= 80%
        assertThat(result).allMatch(a -> {
            double percentage = (double) a.getCurrentProgress() / a.getTargetProgress() * 100;
            return percentage >= 80;
        });
        
        // 3. All returned achievements should belong to the user
        assertThat(result).allMatch(a -> a.getUserId().equals(userId));
        
        // 4. Result size should match expected
        assertThat(result).hasSize(nearCompletion.size());
        
        verify(achievementRepository).findNearCompletionAchievements(userId);
        
        Mockito.reset(achievementRepository);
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
     * Generator for valid badges
     */
    @Provide
    Arbitrary<Badge> validBadges() {
        return Combinators.combine(
                Arbitraries.strings().alpha().ofLength(10),
                Arbitraries.strings().alpha().ofLength(15),
                Arbitraries.of("LEARNING_STREAK", "QUIZ_MASTER", "EXPERIMENT_EXPERT", 
                              "KNOWLEDGE_EXPLORER", "EARLY_BIRD", "NIGHT_OWL"),
                Arbitraries.of("BRONZE", "SILVER", "GOLD", "PLATINUM"),
                Arbitraries.integers().between(1, 100),
                Arbitraries.integers().between(10, 500)
        ).as((code, name, type, level, target, points) ->
                Badge.builder()
                        .id("badge-" + code)
                        .code(code)
                        .name(name)
                        .description("Description for " + name)
                        .badgeType(type)
                        .badgeLevel(level)
                        .targetValue(target)
                        .rewardPoints(points)
                        .iconUrl("/icons/" + code + ".png")
                        .active(true)
                        .hidden(false)
                        .build()
        );
    }

    /**
     * Generator for badge lists
     */
    @Provide
    Arbitrary<List<Badge>> badgeList() {
        return validBadges().list().ofMinSize(1).ofMaxSize(10);
    }

    /**
     * Generator for valid achievements
     */
    @Provide
    Arbitrary<Achievement> validAchievements() {
        return Combinators.combine(
                Arbitraries.strings().alpha().ofLength(10),
                Arbitraries.of("LEARNING_STREAK", "QUIZ_MASTER", "EXPERIMENT_EXPERT", 
                              "KNOWLEDGE_EXPLORER", "EARLY_BIRD", "NIGHT_OWL"),
                Arbitraries.of("BRONZE", "SILVER", "GOLD", "PLATINUM"),
                Arbitraries.integers().between(0, 100),
                Arbitraries.integers().between(50, 100),
                Arbitraries.integers().between(10, 500)
        ).as((id, type, level, progress, target, points) ->
                Achievement.builder()
                        .id("achievement-" + id)
                        .badgeId("badge-" + id)
                        .name("Achievement " + type)
                        .description("Description for " + type)
                        .achievementType(type)
                        .achievementLevel(level)
                        .currentProgress(progress)
                        .targetProgress(target)
                        .unlocked(progress >= target)
                        .rewardPoints(points)
                        .iconUrl("/icons/" + type + ".png")
                        .visible(true)
                        .build()
        );
    }

    /**
     * Generator for achievement lists
     */
    @Provide
    Arbitrary<List<Achievement>> achievementList() {
        return validAchievements().list().ofMinSize(0).ofMaxSize(15);
    }

    /**
     * Generator for unlocked achievement lists
     */
    @Provide
    Arbitrary<List<Achievement>> unlockedAchievementList() {
        return Combinators.combine(
                Arbitraries.strings().alpha().ofLength(10),
                Arbitraries.of("LEARNING_STREAK", "QUIZ_MASTER", "EXPERIMENT_EXPERT"),
                Arbitraries.integers().between(10, 500)
        ).as((id, type, points) -> {
            Achievement achievement = Achievement.builder()
                    .id("achievement-" + id)
                    .badgeId("badge-" + id)
                    .name("Achievement " + type)
                    .achievementType(type)
                    .currentProgress(100)
                    .targetProgress(100)
                    .rewardPoints(points)
                    .visible(true)
                    .build();
            achievement.unlock();
            return achievement;
        }).list().ofMinSize(0).ofMaxSize(10);
    }

    /**
     * Generator for achievement scenarios
     */
    @Provide
    Arbitrary<AchievementScenario> achievementScenarios() {
        return Combinators.combine(
                achievementList(),
                learningBehaviorList(),
                progressList()
        ).as(AchievementScenario::new);
    }

    /**
     * Generator for learning behavior lists
     */
    @Provide
    Arbitrary<List<LearningBehavior>> learningBehaviorList() {
        return Combinators.combine(
                Arbitraries.of(ActivityType.values()),
                Arbitraries.strings().alpha().ofLength(10),
                Arbitraries.integers().between(0, 30),
                Arbitraries.doubles().between(0.0, 100.0),
                Arbitraries.integers().between(60, 3600)
        ).as((actionType, resourceId, daysAgo, score, duration) ->
                LearningBehavior.builder()
                        .actionType(actionType)
                        .resourceType("RESOURCE")
                        .resourceId("resource-" + resourceId)
                        .timestamp(LocalDateTime.now().minusDays(daysAgo))
                        .score(score)
                        .durationSeconds(duration)
                        .isSuccess(score >= 60.0)
                        .build()
        ).list().ofMinSize(0).ofMaxSize(20);
    }

    /**
     * Generator for progress lists
     */
    @Provide
    Arbitrary<List<UserLearningProgress>> progressList() {
        return Combinators.combine(
                Arbitraries.strings().alpha().ofLength(10),
                Arbitraries.integers().between(0, 100),
                Arbitraries.of(true, false)
        ).as((nodeId, progress, completed) ->
                UserLearningProgress.builder()
                        .nodeId("node-" + nodeId)
                        .progress(progress)
                        .completed(completed)
                        .build()
        ).list().ofMinSize(0).ofMaxSize(15);
    }

    // ==================== Helper Classes ====================

    /**
     * Achievement scenario for testing
     */
    static class AchievementScenario {
        private final List<Achievement> achievements;
        private final List<LearningBehavior> behaviors;
        private final List<UserLearningProgress> completedProgress;

        public AchievementScenario(
                List<Achievement> achievements,
                List<LearningBehavior> behaviors,
                List<UserLearningProgress> completedProgress) {
            this.achievements = achievements;
            this.behaviors = behaviors;
            this.completedProgress = completedProgress.stream()
                    .filter(UserLearningProgress::getCompleted)
                    .collect(Collectors.toList());
        }

        public List<Achievement> getAchievements() {
            return achievements;
        }

        public List<LearningBehavior> getBehaviors() {
            return behaviors;
        }

        public List<UserLearningProgress> getCompletedProgress() {
            return completedProgress;
        }
    }

    // ==================== Helper Methods ====================

    /**
     * Determine if an achievement should be unlocked based on scenario
     */
    private boolean shouldBeUnlocked(Achievement achievement, AchievementScenario scenario) {
        String type = achievement.getAchievementType();
        int target = achievement.getTargetProgress();
        
        return switch (type) {
            case "LEARNING_STREAK" -> calculateLearningStreak(scenario.getBehaviors()) >= target;
            case "QUIZ_MASTER" -> countSuccessfulQuizzes(scenario.getBehaviors()) >= target;
            case "EXPERIMENT_EXPERT" -> countHighScoreExperiments(scenario.getBehaviors()) >= target;
            case "KNOWLEDGE_EXPLORER" -> scenario.getCompletedProgress().size() >= target;
            default -> false;
        };
    }

    private int calculateLearningStreak(List<LearningBehavior> behaviors) {
        if (behaviors.isEmpty()) return 0;
        
        List<LocalDate> dates = behaviors.stream()
                .map(b -> b.getTimestamp().toLocalDate())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        
        int streak = 0;
        LocalDate current = LocalDate.now();
        
        for (LocalDate date : dates) {
            if (date.equals(current) || date.equals(current.minusDays(1))) {
                streak++;
                current = date.minusDays(1);
            }
        }
        
        return streak;
    }

    private long countSuccessfulQuizzes(List<LearningBehavior> behaviors) {
        return behaviors.stream()
                .filter(b -> b.getActionType() == ActivityType.SUBMIT_QUIZ)
                .filter(b -> Boolean.TRUE.equals(b.getIsSuccess()))
                .count();
    }

    private long countHighScoreExperiments(List<LearningBehavior> behaviors) {
        return behaviors.stream()
                .filter(b -> b.getActionType() == ActivityType.SUBMIT_EXPERIMENT)
                .filter(b -> b.getScore() != null && b.getScore() >= 80)
                .count();
    }
}
