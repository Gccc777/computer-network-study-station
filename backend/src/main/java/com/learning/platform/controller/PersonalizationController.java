package com.learning.platform.controller;

import com.learning.platform.common.ApiResponse;
import com.learning.platform.dto.*;
import com.learning.platform.entity.Achievement;
import com.learning.platform.entity.Badge;
import com.learning.platform.entity.LearningBehavior;
import com.learning.platform.service.AchievementService;
import com.learning.platform.service.LearningBehaviorService;
import com.learning.platform.service.PersonalizationService;
import com.learning.platform.service.ProgressVisualizationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

/**
 * 个性化学习控制器 (Personalization Controller)
 * 
 * 提供个性化学习相关的REST API接口
 * Provides REST API endpoints for personalized learning features
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/api/personalization")
@RequiredArgsConstructor
@Slf4j
public class PersonalizationController {

    private final LearningBehaviorService learningBehaviorService;
    private final PersonalizationService personalizationService;
    private final ProgressVisualizationService progressVisualizationService;
    private final AchievementService achievementService;

    /**
     * 记录学习行为
     * Record learning behavior
     */
    @PostMapping("/behaviors")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    public ResponseEntity<ApiResponse<LearningBehavior>> recordBehavior(
            @RequestBody LearningBehaviorDto behaviorDto,
            Principal principal) {
        
        log.info("Recording learning behavior for user: {}", principal.getName());
        
        LearningBehavior behavior = LearningBehavior.builder()
                .userId(behaviorDto.getUserId())
                .sessionId(behaviorDto.getSessionId())
                .actionType(behaviorDto.getActionType())
                .resourceType(behaviorDto.getResourceType())
                .resourceId(behaviorDto.getResourceId())
                .timestamp(behaviorDto.getTimestamp())
                .durationSeconds(behaviorDto.getDurationSeconds())
                .completionPercentage(behaviorDto.getCompletionPercentage())
                .score(behaviorDto.getScore())
                .isSuccess(behaviorDto.getIsSuccess())
                .metadata(behaviorDto.getMetadata())
                .deviceType(behaviorDto.getDeviceType())
                .ipAddress(behaviorDto.getIpAddress())
                .build();
        
        LearningBehavior savedBehavior = learningBehaviorService.recordBehavior(behavior);
        
        return ResponseEntity.ok(ApiResponse.success(savedBehavior));
    }

    /**
     * 获取学习数据分析
     * Get learning data analysis
     */
    @GetMapping("/analysis/{userId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<LearningAnalysisDto>> getLearningAnalysis(
            @PathVariable String userId) {
        
        log.info("Getting learning analysis for user: {}", userId);
        
        double totalHours = learningBehaviorService.calculateTotalLearningHours(userId);
        double avgCompletion = learningBehaviorService.calculateAverageCompletion(userId);
        double activityLevel = learningBehaviorService.analyzeActivityLevel(userId, 30);
        String learningPattern = learningBehaviorService.identifyLearningPattern(userId);
        var behaviorDistribution = learningBehaviorService.getBehaviorDistribution(userId);
        int failedCount = learningBehaviorService.getFailedBehaviors(userId).size();
        
        LearningAnalysisDto analysis = LearningAnalysisDto.builder()
                .userId(userId)
                .totalLearningHours(totalHours)
                .averageCompletion(avgCompletion)
                .activityLevel(activityLevel)
                .learningPattern(learningPattern)
                .behaviorDistribution(behaviorDistribution)
                .failedBehaviorCount(failedCount)
                .build();
        
        return ResponseEntity.ok(ApiResponse.success(analysis));
    }

    /**
     * 识别薄弱知识点
     * Identify weak points
     */
    @GetMapping("/weak-points/{userId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<WeakPointDto>>> getWeakPoints(
            @PathVariable String userId) {
        
        log.info("Identifying weak points for user: {}", userId);
        
        List<WeakPointDto> weakPoints = personalizationService.identifyWeakPoints(userId);
        
        return ResponseEntity.ok(ApiResponse.success(weakPoints));
    }

    /**
     * 获取个性化学习建议
     * Get personalized learning recommendations
     */
    @GetMapping("/recommendations/{userId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<LearningRecommendationDto>>> getRecommendations(
            @PathVariable String userId) {
        
        log.info("Generating recommendations for user: {}", userId);
        
        List<LearningRecommendationDto> recommendations = 
                personalizationService.generateRecommendations(userId);
        
        return ResponseEntity.ok(ApiResponse.success(recommendations));
    }

    /**
     * 获取学习进度可视化数据
     * Get progress visualization data
     */
    @GetMapping("/progress-visualization/{userId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<ProgressVisualizationDto>> getProgressVisualization(
            @PathVariable String userId) {
        
        log.info("Generating progress visualization for user: {}", userId);
        
        ProgressVisualizationDto visualization = 
                progressVisualizationService.generateProgressVisualization(userId);
        
        return ResponseEntity.ok(ApiResponse.success(visualization));
    }

    /**
     * 获取用户的所有成就
     * Get user achievements
     */
    @GetMapping("/achievements/{userId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<Achievement>>> getUserAchievements(
            @PathVariable String userId) {
        
        log.info("Getting achievements for user: {}", userId);
        
        List<Achievement> achievements = achievementService.getUserAchievements(userId);
        
        return ResponseEntity.ok(ApiResponse.success(achievements));
    }

    /**
     * 获取用户已解锁的成就
     * Get unlocked achievements
     */
    @GetMapping("/achievements/{userId}/unlocked")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<Achievement>>> getUnlockedAchievements(
            @PathVariable String userId) {
        
        log.info("Getting unlocked achievements for user: {}", userId);
        
        List<Achievement> achievements = achievementService.getUnlockedAchievements(userId);
        
        return ResponseEntity.ok(ApiResponse.success(achievements));
    }

    /**
     * 检查并更新用户成就
     * Check and update user achievements
     */
    @PostMapping("/achievements/{userId}/check")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<Achievement>>> checkAchievements(
            @PathVariable String userId) {
        
        log.info("Checking achievements for user: {}", userId);
        
        List<Achievement> newlyUnlocked = achievementService.checkAndUpdateAchievements(userId);
        
        return ResponseEntity.ok(ApiResponse.success(newlyUnlocked));
    }

    /**
     * 获取用户总积分
     * Get user total points
     */
    @GetMapping("/achievements/{userId}/points")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Integer>> getTotalPoints(
            @PathVariable String userId) {
        
        log.info("Getting total points for user: {}", userId);
        
        int totalPoints = achievementService.calculateTotalPoints(userId);
        
        return ResponseEntity.ok(ApiResponse.success(totalPoints));
    }

    /**
     * 获取所有可用的徽章
     * Get all available badges
     */
    @GetMapping("/badges")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<Badge>>> getAllBadges() {
        
        log.info("Getting all badges");
        
        List<Badge> badges = achievementService.getVisibleBadges();
        
        return ResponseEntity.ok(ApiResponse.success(badges));
    }

    /**
     * 初始化用户成就系统
     * Initialize user achievement system
     */
    @PostMapping("/achievements/{userId}/initialize")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> initializeAchievements(
            @PathVariable String userId) {
        
        log.info("Initializing achievements for user: {}", userId);
        
        achievementService.initializeUserAchievements(userId);
        
        return ResponseEntity.ok(ApiResponse.success("Achievements initialized successfully"));
    }

    /**
     * 更新章节学习进度 (使用前端本地存储)
     * Update chapter learning progress (using frontend localStorage)
     */
    @PostMapping("/progress/chapter")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    public ResponseEntity<ApiResponse<String>> updateChapterProgress(
            @RequestBody Map<String, Object> updateDto,
            Principal principal) {
        
        log.info("章节进度更新请求 (前端本地存储): {}", updateDto);
        
        // 前端使用localStorage存储，后端只返回成功响应
        return ResponseEntity.ok(ApiResponse.success("章节进度已在本地更新"));
    }

    /**
     * 获取用户课程进度
     * Get user course progress
     */
    @GetMapping("/course-progress/{userId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<CourseProgressDto>>> getCourseProgress(
            @PathVariable String userId) {
        
        log.info("Getting course progress for user: {}", userId);
        
        List<CourseProgressDto> courseProgress = 
                learningBehaviorService.getCourseProgress(userId);
        
        return ResponseEntity.ok(ApiResponse.success(courseProgress));
    }

    /**
     * 获取用户学习统计
     * Get user learning statistics
     */
    @GetMapping("/learning-stats/{userId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<LearningStatsDto>> getLearningStats(
            @PathVariable String userId) {
        
        log.info("Getting learning stats for user: {}", userId);
        
        LearningStatsDto stats = learningBehaviorService.getLearningStats(userId);
        
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    /**
     * 获取用户在特定课程中已完成的章节 (使用前端本地存储)
     * Get completed chapters for a specific course (using frontend localStorage)
     */
    @GetMapping("/completed-chapters/{userId}/{courseId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<String>>> getCompletedChapters(
            @PathVariable String userId,
            @PathVariable String courseId) {
        
        log.info("获取已完成章节 (前端本地存储): userId={}, courseId={}", userId, courseId);
        
        // 前端使用localStorage存储，返回空列表
        return ResponseEntity.ok(ApiResponse.success(List.of()));
    }
}
