package com.learning.platform.service;

import com.learning.platform.entity.LearningBehavior;
import com.learning.platform.enums.ActivityType;
import com.learning.platform.repository.LearningBehaviorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 学习行为服务类 (Learning Behavior Service)
 * 
 * 提供学习行为数据采集、查询和分析功能
 * Provides learning behavior data collection, query, and analysis functions
 * 
 * 验证: 需求 6.1, 6.2
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LearningBehaviorService {

    private final LearningBehaviorRepository learningBehaviorRepository;

    /**
     * 获取学习行为仓库（用于测试）
     * Get learning behavior repository (for testing)
     * 
     * @return 学习行为仓库
     */
    public LearningBehaviorRepository getLearningBehaviorRepository() {
        return learningBehaviorRepository;
    }

    /**
     * 记录学习行为
     * Record a learning behavior
     * 
     * @param behavior 学习行为对象
     * @return 保存后的学习行为对象
     */
    @Transactional
    public LearningBehavior recordBehavior(LearningBehavior behavior) {
        log.info("Recording learning behavior for user: {}, action: {}, resource: {}",
                behavior.getUserId(), behavior.getActionType(), behavior.getResourceId());
        
        if (behavior.getTimestamp() == null) {
            behavior.setTimestamp(LocalDateTime.now());
        }
        
        return learningBehaviorRepository.save(behavior);
    }

    /**
     * 批量记录学习行为
     * Record multiple learning behaviors in batch
     * 
     * @param behaviors 学习行为列表
     * @return 保存后的学习行为列表
     */
    @Transactional
    public List<LearningBehavior> recordBehaviors(List<LearningBehavior> behaviors) {
        log.info("Recording {} learning behaviors in batch", behaviors.size());
        
        behaviors.forEach(behavior -> {
            if (behavior.getTimestamp() == null) {
                behavior.setTimestamp(LocalDateTime.now());
            }
        });
        
        return learningBehaviorRepository.saveAll(behaviors);
    }

    /**
     * 获取用户的学习行为历史
     * Get user's learning behavior history
     * 
     * @param userId 用户ID
     * @return 学习行为列表
     */
    public List<LearningBehavior> getUserBehaviors(String userId) {
        log.debug("Fetching learning behaviors for user: {}", userId);
        return learningBehaviorRepository.findByUserId(userId);
    }

    /**
     * 获取用户在特定时间范围内的学习行为
     * Get user's learning behaviors within a time range
     * 
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 学习行为列表
     */
    public List<LearningBehavior> getUserBehaviorsInRange(
            String userId, LocalDateTime startTime, LocalDateTime endTime) {
        log.debug("Fetching learning behaviors for user: {} between {} and {}",
                userId, startTime, endTime);
        return learningBehaviorRepository.findByUserIdAndTimestampBetween(userId, startTime, endTime);
    }

    /**
     * 获取用户在特定资源上的学习行为
     * Get user's learning behaviors on a specific resource
     * 
     * @param userId 用户ID
     * @param resourceId 资源ID
     * @return 学习行为列表
     */
    public List<LearningBehavior> getUserBehaviorsOnResource(String userId, String resourceId) {
        log.debug("Fetching learning behaviors for user: {} on resource: {}", userId, resourceId);
        return learningBehaviorRepository.findByUserIdAndResourceId(userId, resourceId);
    }

    /**
     * 计算用户的总学习时长（小时）
     * Calculate user's total learning duration (in hours)
     * 
     * @param userId 用户ID
     * @return 学习时长（小时）
     */
    public double calculateTotalLearningHours(String userId) {
        Long durationSeconds = learningBehaviorRepository.calculateTotalLearningDuration(userId);
        double hours = durationSeconds / 3600.0;
        log.debug("Total learning hours for user {}: {}", userId, hours);
        return hours;
    }

    /**
     * 计算用户在特定时间范围内的学习时长（小时）
     * Calculate user's learning duration within a time range (in hours)
     * 
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 学习时长（小时）
     */
    public double calculateLearningHoursInRange(
            String userId, LocalDateTime startTime, LocalDateTime endTime) {
        Long durationSeconds = learningBehaviorRepository.calculateLearningDurationInRange(
                userId, startTime, endTime);
        double hours = durationSeconds / 3600.0;
        log.debug("Learning hours for user {} between {} and {}: {}",
                userId, startTime, endTime, hours);
        return hours;
    }

    /**
     * 获取用户最近的学习行为
     * Get user's recent learning behaviors
     * 
     * @param userId 用户ID
     * @param limit 返回数量限制
     * @return 学习行为列表
     */
    public List<LearningBehavior> getRecentBehaviors(String userId, int limit) {
        log.debug("Fetching {} recent behaviors for user: {}", limit, userId);
        List<LearningBehavior> behaviors = learningBehaviorRepository.findRecentBehaviors(userId);
        return behaviors.stream().limit(limit).collect(Collectors.toList());
    }

    /**
     * 统计用户在各资源类型上的行为分布
     * Get user's behavior distribution across resource types
     * 
     * @param userId 用户ID
     * @return 资源类型到行为数量的映射
     */
    public Map<String, Long> getBehaviorDistribution(String userId) {
        log.debug("Calculating behavior distribution for user: {}", userId);
        List<Object[]> results = learningBehaviorRepository.countBehaviorsByResourceType(userId);
        
        return results.stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> (Long) row[1]
                ));
    }

    /**
     * 计算用户的平均完成度
     * Calculate user's average completion percentage
     * 
     * @param userId 用户ID
     * @return 平均完成度（0-100）
     */
    public double calculateAverageCompletion(String userId) {
        Double avgCompletion = learningBehaviorRepository.calculateAverageCompletion(userId);
        double result = avgCompletion != null ? avgCompletion : 0.0;
        log.debug("Average completion for user {}: {}", userId, result);
        return result;
    }

    /**
     * 计算用户在特定资源类型上的平均得分
     * Calculate user's average score on a specific resource type
     * 
     * @param userId 用户ID
     * @param resourceType 资源类型
     * @return 平均得分
     */
    public double calculateAverageScore(String userId, String resourceType) {
        Double avgScore = learningBehaviorRepository.calculateAverageScoreByResourceType(
                userId, resourceType);
        double result = avgScore != null ? avgScore : 0.0;
        log.debug("Average score for user {} on {}: {}", userId, resourceType, result);
        return result;
    }

    /**
     * 获取用户失败的学习行为（用于识别薄弱点）
     * Get user's failed learning behaviors (for identifying weak points)
     * 
     * @param userId 用户ID
     * @return 失败的学习行为列表
     */
    public List<LearningBehavior> getFailedBehaviors(String userId) {
        log.debug("Fetching failed behaviors for user: {}", userId);
        return learningBehaviorRepository.findFailedBehaviors(userId);
    }

    /**
     * 分析用户的学习活跃度
     * Analyze user's learning activity level
     * 
     * @param userId 用户ID
     * @param days 分析的天数
     * @return 活跃度分数（0-100）
     */
    public double analyzeActivityLevel(String userId, int days) {
        LocalDateTime startTime = LocalDateTime.now().minusDays(days);
        LocalDateTime endTime = LocalDateTime.now();
        
        List<LearningBehavior> behaviors = getUserBehaviorsInRange(userId, startTime, endTime);
        
        if (behaviors.isEmpty()) {
            return 0.0;
        }
        
        // 计算活跃度：基于行为数量和学习时长
        int behaviorCount = behaviors.size();
        long totalDuration = behaviors.stream()
                .mapToLong(b -> b.getDurationSeconds() != null ? b.getDurationSeconds() : 0)
                .sum();
        
        // 归一化到0-100分
        double behaviorScore = Math.min(behaviorCount / 10.0, 1.0) * 50; // 最多50分
        double durationScore = Math.min(totalDuration / 36000.0, 1.0) * 50; // 最多50分（10小时）
        
        double activityLevel = behaviorScore + durationScore;
        log.debug("Activity level for user {} over {} days: {}", userId, days, activityLevel);
        
        return activityLevel;
    }

    /**
     * 识别用户的学习模式
     * Identify user's learning patterns
     * 
     * @param userId 用户ID
     * @return 学习模式描述
     */
    public String identifyLearningPattern(String userId) {
        List<LearningBehavior> recentBehaviors = getRecentBehaviors(userId, 50);
        
        if (recentBehaviors.isEmpty()) {
            return "NO_DATA";
        }
        
        // 分析行为类型分布
        Map<ActivityType, Long> actionDistribution = recentBehaviors.stream()
                .collect(Collectors.groupingBy(
                        LearningBehavior::getActionType,
                        Collectors.counting()
                ));
        
        long viewCount = actionDistribution.getOrDefault(ActivityType.VIEW_CONTENT, 0L);
        long quizCount = actionDistribution.getOrDefault(ActivityType.SUBMIT_QUIZ, 0L);
        long experimentCount = actionDistribution.getOrDefault(ActivityType.SUBMIT_EXPERIMENT, 0L);
        
        // 根据行为分布判断学习模式
        if (viewCount > quizCount + experimentCount) {
            return "PASSIVE_LEARNER"; // 被动学习者：主要浏览内容
        } else if (quizCount > viewCount) {
            return "QUIZ_FOCUSED"; // 测验导向：频繁做题
        } else if (experimentCount > 0) {
            return "HANDS_ON_LEARNER"; // 实践学习者：注重实验
        } else {
            return "BALANCED_LEARNER"; // 平衡学习者
        }
    }

    /**
     * 更新章节学习进度
     * Update chapter learning progress
     * 
     * @param userId 用户ID
     * @param chapterId 章节ID
     * @param courseId 课程ID
     * @param progress 进度
     * @param completed 是否完成
     */
    @Transactional
    public void updateChapterProgress(String userId, String chapterId, String courseId, 
                                     Integer progress, Boolean completed) {
        log.info("Updating chapter progress for user: {}, chapter: {}, progress: {}, completed: {}",
                userId, chapterId, progress, completed);
        
        try {
            // 验证参数
            if (userId == null || userId.isEmpty()) {
                throw new IllegalArgumentException("userId cannot be null or empty");
            }
            if (chapterId == null || chapterId.isEmpty()) {
                throw new IllegalArgumentException("chapterId cannot be null or empty");
            }
            if (courseId == null || courseId.isEmpty()) {
                throw new IllegalArgumentException("courseId cannot be null or empty");
            }
            
            // 记录学习行为
            LearningBehavior behavior = LearningBehavior.builder()
                    .userId(userId)
                    .actionType(completed != null && completed ? ActivityType.COMPLETE_CHAPTER : ActivityType.VIEW_CONTENT)
                    .resourceType("CHAPTER")
                    .resourceId(chapterId)
                    .timestamp(LocalDateTime.now())
                    .completionPercentage(progress != null ? progress : 0)
                    .isSuccess(completed != null ? completed : false)
                    .metadata(String.format("{\"courseId\":\"%s\",\"chapterId\":\"%s\"}", courseId, chapterId))
                    .build();
            
            recordBehavior(behavior);
            log.info("Chapter progress updated successfully for user: {}, chapter: {}", userId, chapterId);
        } catch (Exception e) {
            log.error("Error updating chapter progress for user: {}, chapter: {}", userId, chapterId, e);
            throw new RuntimeException("Failed to update chapter progress: " + e.getMessage(), e);
        }
    }

    /**
     * 获取用户课程进度
     * Get user course progress
     * 
     * @param userId 用户ID
     * @return 课程进度列表
     */
    public List<com.learning.platform.dto.CourseProgressDto> getCourseProgress(String userId) {
        log.debug("Getting course progress for user: {}", userId);
        
        List<LearningBehavior> behaviors = getUserBehaviors(userId);
        
        // 按课程分组统计
        Map<String, List<LearningBehavior>> behaviorsByCourse = behaviors.stream()
                .filter(b -> b.getMetadata() != null && b.getMetadata().contains("courseId"))
                .collect(Collectors.groupingBy(b -> extractCourseId(b.getMetadata())));
        
        return behaviorsByCourse.entrySet().stream()
                .map(entry -> {
                    String courseId = entry.getKey();
                    List<LearningBehavior> courseBehaviors = entry.getValue();
                    
                    // 统计完成的章节
                    long completedChapters = courseBehaviors.stream()
                            .filter(b -> b.getActionType() == ActivityType.COMPLETE_CHAPTER)
                            .map(LearningBehavior::getResourceId)
                            .distinct()
                            .count();
                    
                    // 计算总进度
                    int totalChapters = getTotalChaptersForCourse(courseId);
                    int progress = totalChapters > 0 ? (int) (completedChapters * 100 / totalChapters) : 0;
                    
                    // 计算学习时长
                    int studyTime = courseBehaviors.stream()
                            .mapToInt(b -> b.getDurationSeconds() != null ? b.getDurationSeconds() : 0)
                            .sum();
                    
                    return com.learning.platform.dto.CourseProgressDto.builder()
                            .courseId(courseId)
                            .courseName(getCourseName(courseId))
                            .progress(progress)
                            .completedChapters((int) completedChapters)
                            .totalChapters(totalChapters)
                            .studyTime(studyTime)
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * 获取用户在特定课程中已完成的章节列表
     * Get completed chapters for a specific course
     * 
     * @param userId 用户ID
     * @param courseId 课程ID
     * @return 已完成的章节ID列表
     */
    public List<String> getCompletedChapters(String userId, String courseId) {
        log.debug("Getting completed chapters for user: {}, course: {}", userId, courseId);
        
        List<LearningBehavior> behaviors = getUserBehaviors(userId);
        
        return behaviors.stream()
                .filter(b -> b.getActionType() == ActivityType.COMPLETE_CHAPTER)
                .filter(b -> b.getMetadata() != null && b.getMetadata().contains(courseId))
                .map(LearningBehavior::getResourceId)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 获取用户学习统计
     * Get user learning statistics
     * 
     * @param userId 用户ID
     * @return 学习统计
     */
    public com.learning.platform.dto.LearningStatsDto getLearningStats(String userId) {
        log.info("Getting learning stats for user: {}", userId);
        
        try {
            List<LearningBehavior> behaviors = getUserBehaviors(userId);
            log.info("Found {} learning behaviors for user: {}", behaviors.size(), userId);
            
            // 统计课程数
            int totalCourses = (int) behaviors.stream()
                    .filter(b -> b.getMetadata() != null && b.getMetadata().contains("courseId"))
                    .map(b -> {
                        try {
                            return extractCourseId(b.getMetadata());
                        } catch (Exception e) {
                            log.warn("Failed to extract courseId from metadata: {}", b.getMetadata(), e);
                            return "unknown";
                        }
                    })
                    .filter(id -> !"unknown".equals(id))
                    .distinct()
                    .count();
            
            // 统计完成章节数
            long completedChaptersCount = behaviors.stream()
                    .filter(b -> b.getActionType() == ActivityType.COMPLETE_CHAPTER)
                    .peek(b -> log.debug("Found completed chapter: {}", b.getResourceId()))
                    .map(LearningBehavior::getResourceId)
                    .filter(id -> id != null)
                    .distinct()
                    .count();
            int completedChapters = (int) completedChaptersCount;
            
            // 计算总学习时长
            int totalLearningTime = behaviors.stream()
                    .mapToInt(b -> b.getDurationSeconds() != null ? b.getDurationSeconds() : 0)
                    .sum();
            
            // 计算平均分数
            double averageScore = behaviors.stream()
                    .filter(b -> b.getScore() != null)
                    .mapToDouble(LearningBehavior::getScore)
                    .average()
                    .orElse(0.0);
            
            log.info("Learning stats for user {}: courses={}, chapters={}, time={}, score={}", 
                    userId, totalCourses, completedChapters, totalLearningTime, averageScore);
            
            return com.learning.platform.dto.LearningStatsDto.builder()
                    .totalCourses(totalCourses)
                    .completedChapters(completedChapters)
                    .totalLearningTime(totalLearningTime)
                    .averageScore(averageScore)
                    .build();
        } catch (Exception e) {
            log.error("Error getting learning stats for user: {}", userId, e);
            // Return empty stats instead of throwing exception
            return com.learning.platform.dto.LearningStatsDto.builder()
                    .totalCourses(0)
                    .completedChapters(0)
                    .totalLearningTime(0)
                    .averageScore(0.0)
                    .build();
        }
    }

    /**
     * 从元数据中提取课程ID
     */
    private String extractCourseId(String metadata) {
        if (metadata == null || metadata.isEmpty()) {
            return "unknown";
        }
        
        try {
            int start = metadata.indexOf("\"courseId\":\"");
            if (start == -1) {
                return "unknown";
            }
            start += 12;
            int end = metadata.indexOf("\"", start);
            if (end == -1 || end <= start) {
                return "unknown";
            }
            return metadata.substring(start, end);
        } catch (Exception e) {
            log.warn("Failed to extract courseId from metadata: {}", metadata, e);
            return "unknown";
        }
    }

    /**
     * 获取课程名称
     */
    private String getCourseName(String courseId) {
        return switch (courseId) {
            case "computer-networks" -> "计算机网络";
            case "information-security" -> "信息安全";
            default -> "未知课程";
        };
    }

    /**
     * 获取课程总章节数
     */
    private int getTotalChaptersForCourse(String courseId) {
        return switch (courseId) {
            case "computer-networks" -> 6;
            case "information-security" -> 11;
            default -> 0;
        };
    }
}
