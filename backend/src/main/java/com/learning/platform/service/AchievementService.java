package com.learning.platform.service;

import com.learning.platform.entity.Achievement;
import com.learning.platform.entity.Badge;
import com.learning.platform.entity.LearningBehavior;
import com.learning.platform.entity.UserLearningProgress;
import com.learning.platform.dto.UnlockedBadgeDto;
import com.learning.platform.enums.ActivityType;
import com.learning.platform.repository.AchievementRepository;
import com.learning.platform.repository.BadgeRepository;
import com.learning.platform.repository.StudentChapterMasteryRepository;
import com.learning.platform.repository.UserLearningProgressRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 成就系统服务类 (Achievement Service)
 * 
 * 提供成就和徽章的管理、检测和奖励功能
 * Provides achievement and badge management, detection, and reward functions
 * 
 * 验证: 需求 6.5
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AchievementService {

    private final AchievementRepository achievementRepository;
    private final BadgeRepository badgeRepository;
    private final LearningBehaviorService learningBehaviorService;
    private final UserLearningProgressRepository progressRepository;
    private final StudentChapterMasteryRepository chapterMasteryRepository;

    @PostConstruct
    @Transactional
    public void ensureDefaultBadges() {
        ensureBadge("CHAPTER_MASTER_BRONZE", "章节通关-铜", "掌握2个章节", "CHAPTER_MASTER", "BRONZE", 2, 20, "COMMON", "#cd7f32", 10);
        ensureBadge("CHAPTER_MASTER_SILVER", "章节通关-银", "掌握5个章节", "CHAPTER_MASTER", "SILVER", 5, 50, "RARE", "#c0c0c0", 11);
        ensureBadge("CHAPTER_MASTER_GOLD", "章节通关-金", "掌握10个章节", "CHAPTER_MASTER", "GOLD", 10, 120, "EPIC", "#ffd700", 12);

        ensureBadge("QUIZ_EXCELLENCE_BRONZE", "高分测评-铜", "章节测评达到85分累计3次", "QUIZ_EXCELLENCE", "BRONZE", 3, 20, "COMMON", "#cd7f32", 20);
        ensureBadge("QUIZ_EXCELLENCE_SILVER", "高分测评-银", "章节测评达到85分累计8次", "QUIZ_EXCELLENCE", "SILVER", 8, 60, "RARE", "#c0c0c0", 21);
        ensureBadge("QUIZ_EXCELLENCE_GOLD", "高分测评-金", "章节测评达到85分累计15次", "QUIZ_EXCELLENCE", "GOLD", 15, 150, "EPIC", "#ffd700", 22);
    }

    /**
     * 初始化用户的成就系统
     * Initialize achievement system for a user
     * 
     * @param userId 用户ID
     */
    @Transactional
    public void initializeUserAchievements(String userId) {
        log.info("Initializing achievements for user: {}", userId);
        
        // 获取所有激活的徽章
        List<Badge> activeBadges = badgeRepository.findByActiveTrue();
        
        // 为用户创建成就记录
        for (Badge badge : activeBadges) {
            if (!achievementRepository.existsByUserIdAndBadgeId(userId, badge.getId())) {
                Achievement achievement = Achievement.builder()
                        .userId(userId)
                        .badgeId(badge.getId())
                        .name(badge.getName())
                        .description(badge.getDescription())
                        .achievementType(badge.getBadgeType())
                        .achievementLevel(badge.getBadgeLevel())
                        .targetProgress(badge.getTargetValue() != null ? badge.getTargetValue() : 100)
                        .rewardPoints(badge.getRewardPoints())
                        .iconUrl(badge.getIconUrl())
                        .visible(badge.isVisibleToUser(false))
                        .build();
                
                achievementRepository.save(achievement);
            }
        }
        
        log.info("Initialized {} achievements for user: {}", activeBadges.size(), userId);
    }

    /**
     * 检查并更新用户的成就
     * Check and update user achievements
     * 
     * @param userId 用户ID
     * @return 新解锁的成就列表
     */
    @Transactional
    public List<Achievement> checkAndUpdateAchievements(String userId) {
        log.info("Checking achievements for user: {}", userId);

        if (achievementRepository.findByUserId(userId).isEmpty()) {
            initializeUserAchievements(userId);
        }
        
        List<Achievement> newlyUnlocked = new ArrayList<>();
        List<Achievement> userAchievements = achievementRepository.findByUserIdAndUnlockedFalse(userId);
        
        for (Achievement achievement : userAchievements) {
            boolean updated = checkSpecificAchievement(userId, achievement);
            if (updated && achievement.isUnlocked()) {
                newlyUnlocked.add(achievement);
                log.info("User {} unlocked achievement: {}", userId, achievement.getName());
            }
        }
        
        return newlyUnlocked;
    }

    /**
     * 检查特定成就
     */
    private boolean checkSpecificAchievement(String userId, Achievement achievement) {
        String achievementType = achievement.getAchievementType();
        
        return switch (achievementType) {
            case "LEARNING_STREAK" -> checkLearningStreakAchievement(userId, achievement);
            case "QUIZ_MASTER" -> checkQuizMasterAchievement(userId, achievement);
            case "EXPERIMENT_EXPERT" -> checkExperimentExpertAchievement(userId, achievement);
            case "KNOWLEDGE_EXPLORER" -> checkKnowledgeExplorerAchievement(userId, achievement);
            case "EARLY_BIRD" -> checkEarlyBirdAchievement(userId, achievement);
            case "NIGHT_OWL" -> checkNightOwlAchievement(userId, achievement);
            case "SOCIAL_BUTTERFLY" -> checkSocialButterflyAchievement(userId, achievement);
            case "PERFECT_SCORE" -> checkPerfectScoreAchievement(userId, achievement);
            case "LEARNING_HOURS" -> checkLearningHoursAchievement(userId, achievement);
            case "CHAPTER_MASTER" -> checkChapterMasterAchievement(userId, achievement);
            case "QUIZ_EXCELLENCE" -> checkQuizExcellenceAchievement(userId, achievement);
            default -> false;
        };
    }

    /**
     * 检查连续学习成就
     */
    private boolean checkLearningStreakAchievement(String userId, Achievement achievement) {
        List<LearningBehavior> behaviors = learningBehaviorService.getUserBehaviors(userId);
        
        Set<LocalDate> learningDates = behaviors.stream()
                .map(b -> b.getTimestamp().toLocalDate())
                .collect(Collectors.toSet());
        
        int currentStreak = 0;
        LocalDate date = LocalDate.now();
        
        while (learningDates.contains(date)) {
            currentStreak++;
            date = date.minusDays(1);
        }
        
        achievement.updateProgress(currentStreak);
        achievementRepository.save(achievement);
        
        return achievement.isUnlocked();
    }

    /**
     * 检查测验大师成就
     */
    private boolean checkQuizMasterAchievement(String userId, Achievement achievement) {
        List<LearningBehavior> quizBehaviors = learningBehaviorService.getUserBehaviors(userId).stream()
                .filter(b -> b.getActionType() == ActivityType.SUBMIT_QUIZ)
                .filter(b -> b.getIsSuccess() != null && b.getIsSuccess())
                .collect(Collectors.toList());
        
        achievement.updateProgress(quizBehaviors.size());
        achievementRepository.save(achievement);
        
        return achievement.isUnlocked();
    }

    /**
     * 检查实验专家成就
     */
    private boolean checkExperimentExpertAchievement(String userId, Achievement achievement) {
        List<LearningBehavior> experimentBehaviors = learningBehaviorService.getUserBehaviors(userId).stream()
                .filter(b -> b.getActionType() == ActivityType.SUBMIT_EXPERIMENT)
                .filter(b -> b.getScore() != null && b.getScore() >= 80)
                .collect(Collectors.toList());
        
        achievement.updateProgress(experimentBehaviors.size());
        achievementRepository.save(achievement);
        
        return achievement.isUnlocked();
    }

    /**
     * 检查知识探索者成就
     */
    private boolean checkKnowledgeExplorerAchievement(String userId, Achievement achievement) {
        List<UserLearningProgress> completedProgress = progressRepository.findByUserIdAndCompletedTrue(userId);
        
        achievement.updateProgress(completedProgress.size());
        achievementRepository.save(achievement);
        
        return achievement.isUnlocked();
    }

    /**
     * 检查早起鸟成就
     */
    private boolean checkEarlyBirdAchievement(String userId, Achievement achievement) {
        List<LearningBehavior> behaviors = learningBehaviorService.getUserBehaviors(userId);
        
        long earlyMorningCount = behaviors.stream()
                .filter(b -> {
                    int hour = b.getTimestamp().getHour();
                    return hour >= 6 && hour < 9;
                })
                .count();
        
        achievement.updateProgress((int) earlyMorningCount);
        achievementRepository.save(achievement);
        
        return achievement.isUnlocked();
    }

    /**
     * 检查夜猫子成就
     */
    private boolean checkNightOwlAchievement(String userId, Achievement achievement) {
        List<LearningBehavior> behaviors = learningBehaviorService.getUserBehaviors(userId);
        
        long lateNightCount = behaviors.stream()
                .filter(b -> {
                    int hour = b.getTimestamp().getHour();
                    return hour >= 22 || hour < 2;
                })
                .count();
        
        achievement.updateProgress((int) lateNightCount);
        achievementRepository.save(achievement);
        
        return achievement.isUnlocked();
    }

    /**
     * 检查社交达人成就
     */
    private boolean checkSocialButterflyAchievement(String userId, Achievement achievement) {
        List<LearningBehavior> socialBehaviors = learningBehaviorService.getUserBehaviors(userId).stream()
                .filter(b -> b.getActionType() == ActivityType.CREATE_DISCUSSION ||
                           b.getActionType() == ActivityType.REPLY_DISCUSSION)
                .collect(Collectors.toList());
        
        achievement.updateProgress(socialBehaviors.size());
        achievementRepository.save(achievement);
        
        return achievement.isUnlocked();
    }

    /**
     * 检查满分成就
     */
    private boolean checkPerfectScoreAchievement(String userId, Achievement achievement) {
        List<LearningBehavior> perfectScores = learningBehaviorService.getUserBehaviors(userId).stream()
                .filter(b -> b.getScore() != null && b.getScore() >= 100)
                .collect(Collectors.toList());
        
        achievement.updateProgress(perfectScores.size());
        achievementRepository.save(achievement);
        
        return achievement.isUnlocked();
    }

    /**
     * 检查学习时长成就
     */
    private boolean checkLearningHoursAchievement(String userId, Achievement achievement) {
        double totalHours = learningBehaviorService.calculateTotalLearningHours(userId);
        
        achievement.updateProgress((int) totalHours);
        achievementRepository.save(achievement);
        
        return achievement.isUnlocked();
    }

    /**
     * 检查章节大师成就
     */
    private boolean checkChapterMasterAchievement(String userId, Achievement achievement) {
        long perfectChapters = chapterMasteryRepository.countByUserIdAndMasteryStatus(userId, "MASTERED");
        
        achievement.updateProgress((int) perfectChapters);
        achievementRepository.save(achievement);
        
        return achievement.isUnlocked();
    }

    /**
     * 检查高分测评成就（>=85分）
     */
    private boolean checkQuizExcellenceAchievement(String userId, Achievement achievement) {
        long highScoreCount = learningBehaviorService.getUserBehaviors(userId).stream()
                .filter(b -> b.getActionType() == ActivityType.SUBMIT_QUIZ)
                .filter(b -> b.getScore() != null && b.getScore() >= 85)
                .count();

        achievement.updateProgress((int) highScoreCount);
        achievementRepository.save(achievement);

        return achievement.isUnlocked();
    }

    private void ensureBadge(
            String code,
            String name,
            String criteria,
            String type,
            String level,
            int target,
            int reward,
            String rarity,
            String color,
            int sortOrder
    ) {
        if (badgeRepository.existsByCode(code)) {
            return;
        }

        Badge badge = Badge.builder()
                .code(code)
                .name(name)
                .description(criteria)
                .badgeType(type)
                .badgeLevel(level)
                .unlockCriteria(criteria)
                .targetValue(target)
                .rewardPoints(reward)
                .iconUrl("/badges/" + code.toLowerCase() + ".png")
                .colorCode(color)
                .rarity(rarity)
                .sortOrder(sortOrder)
                .active(true)
                .hidden(false)
                .build();

        badgeRepository.save(badge);
    }

    /**
     * 获取用户的所有成就
     * Get all achievements for a user
     * 
     * @param userId 用户ID
     * @return 成就列表
     */
    public List<Achievement> getUserAchievements(String userId) {
        return achievementRepository.findByUserId(userId);
    }

    /**
     * 获取用户已解锁的成就
     * Get unlocked achievements for a user
     * 
     * @param userId 用户ID
     * @return 已解锁的成就列表
     */
    public List<Achievement> getUnlockedAchievements(String userId) {
        return achievementRepository.findByUserIdAndUnlockedTrue(userId);
    }

    /**
     * 获取用户接近完成的成就
     * Get achievements close to completion for a user
     * 
     * @param userId 用户ID
     * @return 接近完成的成就列表
     */
    public List<Achievement> getNearCompletionAchievements(String userId) {
        return achievementRepository.findNearCompletionAchievements(userId);
    }

    /**
     * 获取用户最近解锁的成就
     * Get recently unlocked achievements for a user
     * 
     * @param userId 用户ID
     * @param limit 返回数量限制
     * @return 最近解锁的成就列表
     */
    public List<Achievement> getRecentlyUnlockedAchievements(String userId, int limit) {
        List<Achievement> achievements = achievementRepository.findRecentlyUnlockedAchievements(userId);
        return achievements.stream().limit(limit).collect(Collectors.toList());
    }

    /**
     * 计算用户的总积分
     * Calculate total reward points for a user
     * 
     * @param userId 用户ID
     * @return 总积分
     */
    public int calculateTotalPoints(String userId) {
        Integer points = achievementRepository.calculateTotalRewardPoints(userId);
        return points != null ? points : 0;
    }

    /**
     * 手动授予成就
     * Manually award an achievement to a user
     * 
     * @param userId 用户ID
     * @param badgeCode 徽章代码
     * @return 授予的成就
     */
    @Transactional
    public Achievement awardAchievement(String userId, String badgeCode) {
        log.info("Manually awarding achievement {} to user: {}", badgeCode, userId);
        
        Badge badge = badgeRepository.findByCode(badgeCode)
                .orElseThrow(() -> new IllegalArgumentException("Badge not found: " + badgeCode));
        
        Optional<Achievement> existingAchievement = achievementRepository
                .findByUserIdAndBadgeId(userId, badge.getId());
        
        Achievement achievement;
        if (existingAchievement.isPresent()) {
            achievement = existingAchievement.get();
            if (!achievement.isUnlocked()) {
                achievement.unlock();
                achievementRepository.save(achievement);
            }
        } else {
            achievement = Achievement.builder()
                    .userId(userId)
                    .badgeId(badge.getId())
                    .name(badge.getName())
                    .description(badge.getDescription())
                    .achievementType(badge.getBadgeType())
                    .achievementLevel(badge.getBadgeLevel())
                    .targetProgress(badge.getTargetValue() != null ? badge.getTargetValue() : 100)
                    .rewardPoints(badge.getRewardPoints())
                    .iconUrl(badge.getIconUrl())
                    .visible(true)
                    .build();
            
            achievement.unlock();
            achievement = achievementRepository.save(achievement);
        }
        
        return achievement;
    }

    /**
     * 获取所有可用的徽章
     * Get all available badges
     * 
     * @return 徽章列表
     */
    public List<Badge> getAllBadges() {
        return badgeRepository.findAllOrderedBySortOrder();
    }

    /**
     * 获取所有可见的徽章
     * Get all visible badges
     * 
     * @return 可见的徽章列表
     */
    public List<Badge> getVisibleBadges() {
        return badgeRepository.findAllVisibleBadges();
    }

    public List<UnlockedBadgeDto> toUnlockedBadgeDtos(List<Achievement> achievements) {
        if (achievements == null || achievements.isEmpty()) {
            return Collections.emptyList();
        }

        Set<String> badgeIds = achievements.stream()
                .map(Achievement::getBadgeId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<String, Badge> badgeMap = badgeRepository.findAllById(badgeIds).stream()
                .collect(Collectors.toMap(Badge::getId, b -> b));

        return achievements.stream().map(a -> {
            Badge badge = badgeMap.get(a.getBadgeId());
            return UnlockedBadgeDto.builder()
                    .badgeId(a.getBadgeId())
                    .badgeCode(badge != null ? badge.getCode() : null)
                    .badgeName(a.getName())
                    .badgeType(a.getAchievementType())
                    .badgeLevel(a.getAchievementLevel())
                    .rewardPoints(a.getRewardPoints())
                    .colorCode(badge != null ? badge.getColorCode() : null)
                    .iconUrl(a.getIconUrl())
                    .build();
        }).collect(Collectors.toList());
    }
}
