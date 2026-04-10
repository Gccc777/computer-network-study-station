package com.learning.platform.service;

import com.learning.platform.dto.*;
import com.learning.platform.entity.LearningBehavior;
import com.learning.platform.entity.UserLearningProgress;
import com.learning.platform.enums.ActivityType;
import com.learning.platform.repository.KnowledgeNodeRepository;
import com.learning.platform.repository.UserLearningProgressRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 学习进度可视化服务类 (Progress Visualization Service)
 * 
 * 提供学习进度的各种可视化数据生成功能
 * Provides various visualization data generation for learning progress
 * 
 * 验证: 需求 6.4
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProgressVisualizationService {

    private final UserLearningProgressRepository progressRepository;
    private final LearningBehaviorService learningBehaviorService;
    private final KnowledgeNodeRepository knowledgeNodeRepository;

    /**
     * 生成完整的进度可视化数据
     * Generate complete progress visualization data
     * 
     * @param userId 用户ID
     * @return 进度可视化数据
     */
    public ProgressVisualizationDto generateProgressVisualization(String userId) {
        log.info("Generating progress visualization for user: {}", userId);
        
        // 获取基础数据
        List<UserLearningProgress> progressList = progressRepository.findByUserId(userId);
        List<LearningBehavior> allBehaviors = learningBehaviorService.getUserBehaviors(userId);
        
        // 计算总体进度
        double overallProgress = calculateOverallProgress(progressList);
        int completedNodes = (int) progressList.stream().filter(UserLearningProgress::getCompleted).count();
        int totalNodes = progressList.size();
        
        // 生成各种可视化数据
        RadarChartData radarChart = generateRadarChart(userId, progressList);
        DashboardData dashboard = generateDashboard(userId, allBehaviors);
        List<TrendDataPoint> learningTrend = generateLearningTrend(userId, allBehaviors);
        Map<String, ModuleProgress> moduleProgress = generateModuleProgress(userId, progressList);
        List<RecentActivityDto> recentActivities = generateRecentActivities(allBehaviors);
        
        double totalHours = learningBehaviorService.calculateTotalLearningHours(userId);
        
        return ProgressVisualizationDto.builder()
                .userId(userId)
                .overallProgress(overallProgress)
                .completedNodes(completedNodes)
                .totalNodes(totalNodes)
                .totalLearningHours(totalHours)
                .radarChart(radarChart)
                .dashboard(dashboard)
                .learningTrend(learningTrend)
                .moduleProgress(moduleProgress)
                .recentActivities(recentActivities)
                .build();
    }

    /**
     * 计算总体进度
     */
    private double calculateOverallProgress(List<UserLearningProgress> progressList) {
        if (progressList.isEmpty()) {
            return 0.0;
        }
        
        double totalProgress = progressList.stream()
                .mapToInt(UserLearningProgress::getProgress)
                .average()
                .orElse(0.0);
        
        return Math.round(totalProgress * 10) / 10.0; // 保留一位小数
    }

    /**
     * 生成知识点雷达图数据
     */
    private RadarChartData generateRadarChart(String userId, List<UserLearningProgress> progressList) {
        // 定义知识领域维度
        List<String> dimensions = Arrays.asList(
                "计算机网络基础",
                "网络协议",
                "网络安全",
                "密码学",
                "安全协议",
                "实践能力"
        );
        
        // 计算每个维度的得分
        List<Double> scores = new ArrayList<>();
        
        // 这里简化处理，实际应该根据知识节点的分类来计算
        // 示例：随机生成一些数据用于演示
        Map<String, List<UserLearningProgress>> progressByCategory = 
                groupProgressByCategory(progressList);
        
        for (String dimension : dimensions) {
            List<UserLearningProgress> categoryProgress = 
                    progressByCategory.getOrDefault(dimension, new ArrayList<>());
            
            double score = categoryProgress.isEmpty() ? 0.0 :
                    categoryProgress.stream()
                            .mapToInt(UserLearningProgress::getProgress)
                            .average()
                            .orElse(0.0);
            
            scores.add(Math.round(score * 10) / 10.0);
        }
        
        return RadarChartData.builder()
                .dimensions(dimensions)
                .scores(scores)
                .maxValue(100.0)
                .build();
    }

    /**
     * 生成仪表板数据
     */
    private DashboardData generateDashboard(String userId, List<LearningBehavior> allBehaviors) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime weekStart = now.minusDays(7);
        LocalDateTime monthStart = now.minusDays(30);
        
        // 计算本周和本月学习时长
        double weeklyHours = learningBehaviorService.calculateLearningHoursInRange(userId, weekStart, now);
        double monthlyHours = learningBehaviorService.calculateLearningHoursInRange(userId, monthStart, now);
        
        // 计算连续学习天数
        int streakDays = calculateStreakDays(allBehaviors);
        
        // 统计完成的测验和实验数量
        long completedQuizzes = allBehaviors.stream()
                .filter(b -> b.getActionType() == ActivityType.SUBMIT_QUIZ)
                .count();
        
        long completedExperiments = allBehaviors.stream()
                .filter(b -> b.getActionType() == ActivityType.SUBMIT_EXPERIMENT)
                .count();
        
        // 计算平均得分
        double averageQuizScore = learningBehaviorService.calculateAverageScore(userId, "QUIZ");
        double averageExperimentScore = learningBehaviorService.calculateAverageScore(userId, "EXPERIMENT");
        
        return DashboardData.builder()
                .weeklyHours(Math.round(weeklyHours * 10) / 10.0)
                .monthlyHours(Math.round(monthlyHours * 10) / 10.0)
                .streakDays(streakDays)
                .completedQuizzes((int) completedQuizzes)
                .completedExperiments((int) completedExperiments)
                .averageQuizScore(Math.round(averageQuizScore * 10) / 10.0)
                .averageExperimentScore(Math.round(averageExperimentScore * 10) / 10.0)
                .ranking(null) // 可以后续实现排名功能
                .totalUsers(null)
                .build();
    }

    /**
     * 生成学习趋势数据
     */
    private List<TrendDataPoint> generateLearningTrend(String userId, List<LearningBehavior> allBehaviors) {
        // 获取最近30天的数据
        LocalDateTime startDate = LocalDateTime.now().minusDays(30);
        
        Map<LocalDate, List<LearningBehavior>> behaviorsByDate = allBehaviors.stream()
                .filter(b -> b.getTimestamp().isAfter(startDate))
                .collect(Collectors.groupingBy(b -> b.getTimestamp().toLocalDate()));
        
        List<TrendDataPoint> trendData = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        // 生成最近30天的趋势数据
        for (int i = 29; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            List<LearningBehavior> dayBehaviors = behaviorsByDate.getOrDefault(date, new ArrayList<>());
            
            int learningMinutes = dayBehaviors.stream()
                    .mapToInt(b -> b.getDurationSeconds() != null ? b.getDurationSeconds() / 60 : 0)
                    .sum();
            
            int activitiesCompleted = dayBehaviors.size();
            
            double averageScore = dayBehaviors.stream()
                    .filter(b -> b.getScore() != null)
                    .mapToDouble(LearningBehavior::getScore)
                    .average()
                    .orElse(0.0);
            
            TrendDataPoint dataPoint = TrendDataPoint.builder()
                    .date(date.format(formatter))
                    .learningMinutes(learningMinutes)
                    .activitiesCompleted(activitiesCompleted)
                    .averageScore(Math.round(averageScore * 10) / 10.0)
                    .build();
            
            trendData.add(dataPoint);
        }
        
        return trendData;
    }

    /**
     * 生成模块进度数据
     */
    private Map<String, ModuleProgress> generateModuleProgress(String userId, 
                                                               List<UserLearningProgress> progressList) {
        Map<String, ModuleProgress> moduleProgressMap = new HashMap<>();
        
        // 按模块分组（这里简化处理，实际应该从知识图谱中获取模块信息）
        String[] modules = {"计算机网络基础", "信息安全基础", "网络协议", "安全协议", "实践应用"};
        
        for (String module : modules) {
            // 这里简化处理，实际应该根据知识节点的模块分类来统计
            List<UserLearningProgress> moduleProgress = progressList.stream()
                    .limit(progressList.size() / modules.length)
                    .collect(Collectors.toList());
            
            int completedChapters = (int) moduleProgress.stream()
                    .filter(UserLearningProgress::getCompleted)
                    .count();
            
            int totalChapters = moduleProgress.size();
            
            double completionPercentage = totalChapters == 0 ? 0.0 :
                    (double) completedChapters / totalChapters * 100;
            
            double averageScore = learningBehaviorService.calculateAverageScore(userId, module);
            
            double timeSpent = moduleProgress.stream()
                    .mapToInt(p -> p.getTimeSpent() != null ? p.getTimeSpent() : 0)
                    .sum() / 60.0; // 转换为小时
            
            ModuleProgress progress = ModuleProgress.builder()
                    .moduleName(module)
                    .completionPercentage(Math.round(completionPercentage * 10) / 10.0)
                    .completedChapters(completedChapters)
                    .totalChapters(totalChapters)
                    .averageScore(Math.round(averageScore * 10) / 10.0)
                    .timeSpent(Math.round(timeSpent * 10) / 10.0)
                    .build();
            
            moduleProgressMap.put(module, progress);
        }
        
        return moduleProgressMap;
    }

    /**
     * 生成最近活动数据
     */
    private List<RecentActivityDto> generateRecentActivities(List<LearningBehavior> allBehaviors) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        
        return allBehaviors.stream()
                .sorted((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()))
                .limit(10)
                .map(behavior -> RecentActivityDto.builder()
                        .activityType(behavior.getActionType().name())
                        .description(getActivityDescription(behavior))
                        .resourceTitle(behavior.getResourceId())
                        .score(behavior.getScore())
                        .timestamp(behavior.getTimestamp().format(formatter))
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 计算连续学习天数
     */
    private int calculateStreakDays(List<LearningBehavior> allBehaviors) {
        if (allBehaviors.isEmpty()) {
            return 0;
        }
        
        Set<LocalDate> learningDates = allBehaviors.stream()
                .map(b -> b.getTimestamp().toLocalDate())
                .collect(Collectors.toSet());
        
        int streak = 0;
        LocalDate currentDate = LocalDate.now();
        
        while (learningDates.contains(currentDate)) {
            streak++;
            currentDate = currentDate.minusDays(1);
        }
        
        return streak;
    }

    /**
     * 按类别分组进度
     */
    private Map<String, List<UserLearningProgress>> groupProgressByCategory(
            List<UserLearningProgress> progressList) {
        // 这里简化处理，实际应该从知识图谱中获取节点的分类信息
        Map<String, List<UserLearningProgress>> grouped = new HashMap<>();
        
        // 示例：简单地将进度平均分配到各个类别
        List<String> categories = Arrays.asList(
                "计算机网络基础", "网络协议", "网络安全", "密码学", "安全协议", "实践能力"
        );
        
        int itemsPerCategory = Math.max(1, progressList.size() / categories.size());
        
        for (int i = 0; i < categories.size(); i++) {
            int start = i * itemsPerCategory;
            int end = Math.min(start + itemsPerCategory, progressList.size());
            
            if (start < progressList.size()) {
                grouped.put(categories.get(i), 
                        new ArrayList<>(progressList.subList(start, end)));
            }
        }
        
        return grouped;
    }

    /**
     * 获取活动描述
     */
    private String getActivityDescription(LearningBehavior behavior) {
        return switch (behavior.getActionType()) {
            case VIEW_CONTENT -> "查看了课程内容";
            case COMPLETE_CHAPTER -> "完成了章节学习";
            case SUBMIT_QUIZ -> "提交了测验";
            case SUBMIT_EXPERIMENT -> "提交了实验报告";
            case CREATE_DISCUSSION -> "创建了讨论";
            case REPLY_DISCUSSION -> "回复了讨论";
            default -> "进行了学习活动";
        };
    }
}
