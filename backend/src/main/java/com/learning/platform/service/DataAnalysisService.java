package com.learning.platform.service;

import com.learning.platform.dto.*;
import com.learning.platform.entity.LearningBehavior;
import com.learning.platform.entity.User;
import com.learning.platform.entity.UserLearningProgress;
import com.learning.platform.enums.ActivityType;
import com.learning.platform.repository.LearningBehaviorRepository;
import com.learning.platform.repository.UserLearningProgressRepository;
import com.learning.platform.repository.UserRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据分析服务类 (Data Analysis Service)
 * 
 * 提供教师端数据分析功能，包括班级统计、学习效果分析和问题学生识别
 * Provides teacher-side data analysis including class statistics, learning effectiveness analysis, and problematic student identification
 * 
 * 验证: 需求 7.1, 7.2, 7.3
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DataAnalysisService {

    private final UserRepository userRepository;
    private final UserLearningProgressRepository progressRepository;
    private final LearningBehaviorRepository learningBehaviorRepository;
    private final LearningBehaviorService learningBehaviorService;
    private final PersonalizationService personalizationService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<ChapterQuizOverviewDto> getChapterQuizOverview(
            String courseId, LocalDateTime startDate, LocalDateTime endDate) {
        List<LearningBehavior> behaviors;
        if (startDate != null && endDate != null) {
            behaviors = learningBehaviorRepository.findByActionTypeAndTimestampBetween(
                    ActivityType.SUBMIT_QUIZ, startDate, endDate);
        } else {
            behaviors = learningBehaviorRepository.findByActionType(ActivityType.SUBMIT_QUIZ);
        }

        Map<String, ChapterQuizAggregate> aggregateMap = new HashMap<>();

        for (LearningBehavior behavior : behaviors) {
            if (!"QUIZ".equalsIgnoreCase(behavior.getResourceType())) {
                continue;
            }

            Map<String, Object> metadata = parseMetadata(behavior.getMetadata());
            String behaviorCourseId = metadata.get("courseId") != null ? String.valueOf(metadata.get("courseId")) : null;
            if (courseId != null && !courseId.isBlank() && !courseId.equals(behaviorCourseId)) {
                continue;
            }

            String chapterId = resolveChapterId(behavior, metadata);
            if (chapterId == null || chapterId.isBlank()) {
                continue;
            }

            ChapterQuizAggregate aggregate = aggregateMap.computeIfAbsent(chapterId, key -> new ChapterQuizAggregate());
            aggregate.chapterId = chapterId;
            aggregate.chapterTitle = metadata.get("chapterTitle") != null
                    ? String.valueOf(metadata.get("chapterTitle"))
                    : chapterId;
            aggregate.attemptCount++;
            aggregate.participantIds.add(behavior.getUserId());

            double score = behavior.getScore() != null ? behavior.getScore() : 0.0;
            aggregate.totalScore += score;
            if (score < 60.0) {
                aggregate.lowScoreCount++;
            }
            if (score >= 60.0) {
                aggregate.passCount++;
            }

            if (aggregate.latestSubmitAt == null ||
                    (behavior.getTimestamp() != null && behavior.getTimestamp().isAfter(aggregate.latestSubmitAt))) {
                aggregate.latestSubmitAt = behavior.getTimestamp();
            }
        }

        return aggregateMap.values().stream()
                .sorted((a, b) -> {
                    LocalDateTime at = a.latestSubmitAt;
                    LocalDateTime bt = b.latestSubmitAt;
                    if (at == null && bt == null) return 0;
                    if (at == null) return 1;
                    if (bt == null) return -1;
                    return bt.compareTo(at);
                })
                .map(aggregate -> ChapterQuizOverviewDto.builder()
                        .chapterId(aggregate.chapterId)
                        .chapterTitle(aggregate.chapterTitle)
                        .attemptCount(aggregate.attemptCount)
                        .participantCount(aggregate.participantIds.size())
                        .averageScore(aggregate.attemptCount > 0 ? aggregate.totalScore / aggregate.attemptCount : 0.0)
                        .passRate(aggregate.attemptCount > 0 ? aggregate.passCount * 100.0 / aggregate.attemptCount : 0.0)
                        .lowScoreCount(aggregate.lowScoreCount)
                        .latestSubmitAt(aggregate.latestSubmitAt)
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 获取班级统计数据
     * Get class statistics
     * 
     * @param classId 班级ID（可选，null表示所有学生）
     * @param timeRange 时间范围（天数）
     * @return 班级统计数据
     */
    public ClassStatisticsDto getClassStatistics(String classId, Integer timeRange) {
        log.info("Generating class statistics for classId: {}, timeRange: {} days", classId, timeRange);
        
        // 获取班级所有学生
        List<User> students = getStudentsInClass(classId);
        
        if (students.isEmpty()) {
            log.warn("No students found for classId: {}", classId);
            return ClassStatisticsDto.builder()
                    .classId(classId)
                    .totalStudents(0)
                    .build();
        }
        
        // 计算各项统计指标
        int totalStudents = students.size();
        int activeStudents = calculateActiveStudents(students, timeRange);
        double averageProgress = calculateAverageProgress(students);
        double averageLearningHours = calculateAverageLearningHours(students);
        double averageQuizScore = calculateAverageQuizScore(students);
        double averageExperimentScore = calculateAverageExperimentScore(students);
        double completionRate = calculateCompletionRate(students);
        
        // 生成知识点掌握度分布
        Map<String, Double> knowledgePointMastery = calculateKnowledgePointMastery(students);
        
        // 生成学习进度分布
        Map<String, Integer> progressDistribution = calculateProgressDistribution(students);
        
        // 识别问题学生
        List<StudentIssueDto> problematicStudents = identifyProblematicStudents(students);
        
        // 获取优秀学生
        List<StudentPerformanceDto> topPerformers = getTopPerformers(students, 10);
        
        ClassStatisticsDto statistics = ClassStatisticsDto.builder()
                .classId(classId)
                .className(classId != null ? "Class " + classId : "All Students")
                .totalStudents(totalStudents)
                .activeStudents(activeStudents)
                .averageProgress(averageProgress)
                .averageLearningHours(averageLearningHours)
                .averageQuizScore(averageQuizScore)
                .averageExperimentScore(averageExperimentScore)
                .completionRate(completionRate)
                .knowledgePointMastery(knowledgePointMastery)
                .progressDistribution(progressDistribution)
                .problematicStudents(problematicStudents)
                .topPerformers(topPerformers)
                .timeRange(timeRange != null ? timeRange + " days" : "All time")
                .build();
        
        log.info("Generated class statistics: {} students, {} active, {:.2f}% average progress",
                totalStudents, activeStudents, averageProgress);
        
        return statistics;
    }

    /**
     * 分析学习效果
     * Analyze learning effectiveness
     * 
     * @param classId 班级ID
     * @param knowledgePointId 知识点ID（可选）
     * @return 知识点掌握度列表
     */
    public List<KnowledgePointMasteryDto> analyzeLearningEffectiveness(
            String classId, String knowledgePointId) {
        log.info("Analyzing learning effectiveness for classId: {}, knowledgePointId: {}",
                classId, knowledgePointId);
        
        List<User> students = getStudentsInClass(classId);
        List<KnowledgePointMasteryDto> masteryList = new ArrayList<>();
        
        // 获取所有知识点或特定知识点
        Set<String> knowledgePointIds = new HashSet<>();
        if (knowledgePointId != null) {
            knowledgePointIds.add(knowledgePointId);
        } else {
            // 从学生的学习进度中收集所有知识点
            for (User student : students) {
                List<UserLearningProgress> progressList = progressRepository.findByUserId(student.getId());
                knowledgePointIds.addAll(progressList.stream()
                        .map(UserLearningProgress::getNodeId)
                        .collect(Collectors.toSet()));
            }
        }
        
        // 分析每个知识点的掌握情况
        for (String kpId : knowledgePointIds) {
            KnowledgePointMasteryDto mastery = analyzeKnowledgePointMastery(students, kpId);
            masteryList.add(mastery);
        }
        
        // 按掌握度排序（从低到高，优先关注薄弱知识点）
        masteryList.sort(Comparator.comparingDouble(KnowledgePointMasteryDto::getMasteryPercentage));
        
        log.info("Analyzed {} knowledge points for class: {}", masteryList.size(), classId);
        return masteryList;
    }

    /**
     * 识别问题学生
     * Identify problematic students
     * 
     * @param classId 班级ID
     * @return 问题学生列表
     */
    public List<StudentIssueDto> identifyProblematicStudents(String classId) {
        log.info("Identifying problematic students for classId: {}", classId);
        
        List<User> students = getStudentsInClass(classId);
        return identifyProblematicStudents(students);
    }

    /**
     * 识别问题学生（内部方法）
     */
    private List<StudentIssueDto> identifyProblematicStudents(List<User> students) {
        List<StudentIssueDto> problematicStudents = new ArrayList<>();
        
        for (User student : students) {
            List<StudentIssueDto> issues = analyzeStudentIssues(student);
            problematicStudents.addAll(issues);
        }
        
        // 按严重程度排序
        problematicStudents.sort((a, b) -> {
            int severityCompare = compareSeverity(b.getSeverity(), a.getSeverity());
            if (severityCompare != 0) return severityCompare;
            return Integer.compare(b.getDaysBehind() != null ? b.getDaysBehind() : 0,
                                 a.getDaysBehind() != null ? a.getDaysBehind() : 0);
        });
        
        log.info("Identified {} problematic students", problematicStudents.size());
        return problematicStudents;
    }

    /**
     * 分析单个学生的问题
     */
    private List<StudentIssueDto> analyzeStudentIssues(User student) {
        List<StudentIssueDto> issues = new ArrayList<>();
        String userId = student.getId();
        
        // 1. 检查进度缓慢
        Double avgProgress = progressRepository.getAverageProgressByUserId(userId);
        if (avgProgress != null && avgProgress < 30) {
            StudentIssueDto issue = StudentIssueDto.builder()
                    .studentId(userId)
                    .studentName(student.getUsername())
                    .studentNumber(getStudentNumber(student))
                    .issueType("SLOW_PROGRESS")
                    .severity(avgProgress < 15 ? "HIGH" : "MEDIUM")
                    .currentProgress(avgProgress.intValue())
                    .description(String.format("学习进度仅为 %.1f%%，明显落后", avgProgress))
                    .recommendations(Arrays.asList(
                            "建议与学生沟通了解学习困难",
                            "提供额外的学习资源和辅导",
                            "设置阶段性学习目标"
                    ))
                    .build();
            issues.add(issue);
        }
        
        // 2. 检查成绩低下
        double quizScore = learningBehaviorService.calculateAverageScore(userId, "QUIZ");
        double experimentScore = learningBehaviorService.calculateAverageScore(userId, "EXPERIMENT");
        double avgScore = (quizScore + experimentScore) / 2;
        
        if (avgScore > 0 && avgScore < 60) {
            StudentIssueDto issue = StudentIssueDto.builder()
                    .studentId(userId)
                    .studentName(student.getUsername())
                    .studentNumber(getStudentNumber(student))
                    .issueType("LOW_SCORE")
                    .severity(avgScore < 40 ? "HIGH" : "MEDIUM")
                    .averageScore(avgScore)
                    .description(String.format("平均成绩为 %.1f 分，需要提高", avgScore))
                    .recommendations(Arrays.asList(
                            "加强基础知识学习",
                            "增加练习和实验次数",
                            "参加答疑和辅导课程"
                    ))
                    .build();
            issues.add(issue);
        }
        
        // 3. 检查不活跃
        double activityLevel = learningBehaviorService.analyzeActivityLevel(userId, 7);
        List<LearningBehavior> recentBehaviors = learningBehaviorService.getRecentBehaviors(userId, 10);
        
        if (activityLevel < 20 || recentBehaviors.isEmpty()) {
            LocalDateTime lastActiveTime = recentBehaviors.isEmpty() ? null :
                    recentBehaviors.get(0).getTimestamp();
            
            int daysBehind = lastActiveTime != null ?
                    (int) java.time.Duration.between(lastActiveTime, LocalDateTime.now()).toDays() : 30;
            
            StudentIssueDto issue = StudentIssueDto.builder()
                    .studentId(userId)
                    .studentName(student.getUsername())
                    .studentNumber(getStudentNumber(student))
                    .issueType("INACTIVE")
                    .severity(daysBehind > 14 ? "HIGH" : "MEDIUM")
                    .lastActiveTime(lastActiveTime)
                    .daysBehind(daysBehind)
                    .description(String.format("已 %d 天未活跃，可能已放弃学习", daysBehind))
                    .recommendations(Arrays.asList(
                            "及时联系学生了解情况",
                            "提醒学生按时完成学习任务",
                            "提供学习动力和支持"
                    ))
                    .build();
            issues.add(issue);
        }
        
        // 4. 检查高失败率
        List<WeakPointDto> weakPoints = personalizationService.identifyWeakPoints(userId);
        List<WeakPointDto> highSeverityWeakPoints = weakPoints.stream()
                .filter(wp -> "HIGH".equals(wp.getSeverity()))
                .collect(Collectors.toList());
        
        if (!highSeverityWeakPoints.isEmpty()) {
            StudentIssueDto issue = StudentIssueDto.builder()
                    .studentId(userId)
                    .studentName(student.getUsername())
                    .studentNumber(getStudentNumber(student))
                    .issueType("HIGH_FAILURE_RATE")
                    .severity("HIGH")
                    .weakKnowledgePoints(highSeverityWeakPoints.stream()
                            .map(WeakPointDto::getResourceId)
                            .collect(Collectors.toList()))
                    .description(String.format("存在 %d 个严重薄弱知识点", highSeverityWeakPoints.size()))
                    .recommendations(Arrays.asList(
                            "针对薄弱知识点进行专项辅导",
                            "提供额外的练习材料",
                            "建议重新学习相关章节"
                    ))
                    .build();
            issues.add(issue);
        }
        
        return issues;
    }

    /**
     * 获取优秀学生列表
     */
    private List<StudentPerformanceDto> getTopPerformers(List<User> students, int limit) {
        List<StudentPerformanceDto> performances = new ArrayList<>();
        
        for (User student : students) {
            StudentPerformanceDto performance = calculateStudentPerformance(student);
            performances.add(performance);
        }
        
        // 按综合得分排序
        performances.sort((a, b) -> {
            double scoreA = calculateOverallScore(a);
            double scoreB = calculateOverallScore(b);
            return Double.compare(scoreB, scoreA);
        });
        
        // 设置排名
        for (int i = 0; i < performances.size(); i++) {
            performances.get(i).setRank(i + 1);
        }
        
        return performances.stream().limit(limit).collect(Collectors.toList());
    }

    /**
     * 计算学生表现
     */
    private StudentPerformanceDto calculateStudentPerformance(User student) {
        String userId = student.getId();
        
        Double avgProgress = progressRepository.getAverageProgressByUserId(userId);
        double learningHours = learningBehaviorService.calculateTotalLearningHours(userId);
        
        List<UserLearningProgress> completedProgress = progressRepository
                .findByUserIdAndCompletedTrue(userId);
        
        List<LearningBehavior> behaviors = learningBehaviorService.getUserBehaviors(userId);
        long quizCount = behaviors.stream()
                .filter(b -> b.getActionType() == ActivityType.SUBMIT_QUIZ)
                .count();
        long experimentCount = behaviors.stream()
                .filter(b -> b.getActionType() == ActivityType.SUBMIT_EXPERIMENT)
                .count();
        
        double quizScore = learningBehaviorService.calculateAverageScore(userId, "QUIZ");
        double experimentScore = learningBehaviorService.calculateAverageScore(userId, "EXPERIMENT");
        double avgScore = (quizScore + experimentScore) / 2;
        
        double activityScore = learningBehaviorService.analyzeActivityLevel(userId, 30);
        
        return StudentPerformanceDto.builder()
                .studentId(userId)
                .studentName(student.getUsername())
                .studentNumber(getStudentNumber(student))
                .progress(avgProgress != null ? avgProgress.intValue() : 0)
                .averageScore(avgScore)
                .learningHours(learningHours)
                .completedChapters(completedProgress.size())
                .completedQuizzes((int) quizCount)
                .completedExperiments((int) experimentCount)
                .activityScore(activityScore)
                .build();
    }

    /**
     * 计算综合得分（用于排名）
     */
    private double calculateOverallScore(StudentPerformanceDto performance) {
        double progressScore = performance.getProgress() * 0.3;
        double averageScore = performance.getAverageScore() * 0.4;
        double activityScore = performance.getActivityScore() * 0.3;
        return progressScore + averageScore + activityScore;
    }

    /**
     * 分析知识点掌握情况
     */
    private KnowledgePointMasteryDto analyzeKnowledgePointMastery(
            List<User> students, String knowledgePointId) {
        
        int masteredCount = 0;
        int learningCount = 0;
        int notStartedCount = 0;
        double totalScore = 0;
        int scoreCount = 0;
        int totalTime = 0;
        int timeCount = 0;
        
        for (User student : students) {
            Optional<UserLearningProgress> progressOpt = progressRepository
                    .findByUserIdAndNodeId(student.getId(), knowledgePointId);
            
            if (progressOpt.isPresent()) {
                UserLearningProgress progress = progressOpt.get();
                
                if (progress.getCompleted()) {
                    masteredCount++;
                } else if (progress.getProgress() > 0) {
                    learningCount++;
                } else {
                    notStartedCount++;
                }
                
                if (progress.getTimeSpent() != null) {
                    totalTime += progress.getTimeSpent();
                    timeCount++;
                }
                
                // 获取该知识点的得分
                List<LearningBehavior> behaviors = learningBehaviorService
                        .getUserBehaviorsOnResource(student.getId(), knowledgePointId);
                for (LearningBehavior behavior : behaviors) {
                    if (behavior.getScore() != null) {
                        totalScore += behavior.getScore();
                        scoreCount++;
                    }
                }
            } else {
                notStartedCount++;
            }
        }
        
        int totalStudents = students.size();
        double masteryPercentage = totalStudents > 0 ?
                (double) masteredCount / totalStudents * 100 : 0;
        double averageScore = scoreCount > 0 ? totalScore / scoreCount : 0;
        int averageTime = timeCount > 0 ? totalTime / timeCount : 0;
        
        return KnowledgePointMasteryDto.builder()
                .knowledgePointId(knowledgePointId)
                .knowledgePointName("Knowledge Point " + knowledgePointId)
                .masteryPercentage(masteryPercentage)
                .masteredStudents(masteredCount)
                .learningStudents(learningCount)
                .notStartedStudents(notStartedCount)
                .averageScore(averageScore)
                .averageLearningTime(averageTime)
                .build();
    }

    /**
     * 获取班级学生列表
     */
    private List<User> getStudentsInClass(String classId) {
        // 简化实现：如果classId为null，返回所有学生
        // 实际应该根据班级ID查询
        if (classId == null) {
            return userRepository.findByRole(com.learning.platform.enums.UserRole.STUDENT);
        }
        // TODO: 实现根据班级ID查询学生
        return userRepository.findByRole(com.learning.platform.enums.UserRole.STUDENT);
    }

    /**
     * 计算活跃学生数
     */
    private int calculateActiveStudents(List<User> students, Integer timeRange) {
        int days = timeRange != null ? timeRange : 7;
        int activeCount = 0;
        
        for (User student : students) {
            double activityLevel = learningBehaviorService.analyzeActivityLevel(student.getId(), days);
            if (activityLevel > 20) { // 活跃度阈值
                activeCount++;
            }
        }
        
        return activeCount;
    }

    /**
     * 计算平均学习进度
     */
    private double calculateAverageProgress(List<User> students) {
        double totalProgress = 0;
        int count = 0;
        
        for (User student : students) {
            Double avgProgress = progressRepository.getAverageProgressByUserId(student.getId());
            if (avgProgress != null) {
                totalProgress += avgProgress;
                count++;
            }
        }
        
        return count > 0 ? totalProgress / count : 0;
    }

    /**
     * 计算平均学习时长
     */
    private double calculateAverageLearningHours(List<User> students) {
        double totalHours = 0;
        
        for (User student : students) {
            totalHours += learningBehaviorService.calculateTotalLearningHours(student.getId());
        }
        
        return students.isEmpty() ? 0 : totalHours / students.size();
    }

    /**
     * 计算平均测验得分
     */
    private double calculateAverageQuizScore(List<User> students) {
        double totalScore = 0;
        int count = 0;
        
        for (User student : students) {
            double score = learningBehaviorService.calculateAverageScore(student.getId(), "QUIZ");
            if (score > 0) {
                totalScore += score;
                count++;
            }
        }
        
        return count > 0 ? totalScore / count : 0;
    }

    /**
     * 计算平均实验得分
     */
    private double calculateAverageExperimentScore(List<User> students) {
        double totalScore = 0;
        int count = 0;
        
        for (User student : students) {
            double score = learningBehaviorService.calculateAverageScore(student.getId(), "EXPERIMENT");
            if (score > 0) {
                totalScore += score;
                count++;
            }
        }
        
        return count > 0 ? totalScore / count : 0;
    }

    /**
     * 计算完成率
     */
    private double calculateCompletionRate(List<User> students) {
        int completedCount = 0;
        
        for (User student : students) {
            Double avgProgress = progressRepository.getAverageProgressByUserId(student.getId());
            if (avgProgress != null && avgProgress >= 80) { // 80%以上认为完成
                completedCount++;
            }
        }
        
        return students.isEmpty() ? 0 : (double) completedCount / students.size() * 100;
    }

    /**
     * 计算知识点掌握度分布
     */
    private Map<String, Double> calculateKnowledgePointMastery(List<User> students) {
        Map<String, Double> mastery = new HashMap<>();
        
        // 收集所有知识点
        Set<String> allKnowledgePoints = new HashSet<>();
        for (User student : students) {
            List<UserLearningProgress> progressList = progressRepository.findByUserId(student.getId());
            allKnowledgePoints.addAll(progressList.stream()
                    .map(UserLearningProgress::getNodeId)
                    .collect(Collectors.toSet()));
        }
        
        // 计算每个知识点的掌握度
        for (String kpId : allKnowledgePoints) {
            KnowledgePointMasteryDto kpMastery = analyzeKnowledgePointMastery(students, kpId);
            mastery.put(kpId, kpMastery.getMasteryPercentage());
        }
        
        return mastery;
    }

    /**
     * 计算学习进度分布
     */
    private Map<String, Integer> calculateProgressDistribution(List<User> students) {
        Map<String, Integer> distribution = new LinkedHashMap<>();
        distribution.put("0-20", 0);
        distribution.put("20-40", 0);
        distribution.put("40-60", 0);
        distribution.put("60-80", 0);
        distribution.put("80-100", 0);
        
        for (User student : students) {
            Double avgProgress = progressRepository.getAverageProgressByUserId(student.getId());
            if (avgProgress != null) {
                String range = getProgressRange(avgProgress);
                distribution.put(range, distribution.get(range) + 1);
            }
        }
        
        return distribution;
    }

    /**
     * 获取进度区间
     */
    private String getProgressRange(double progress) {
        if (progress < 20) return "0-20";
        if (progress < 40) return "20-40";
        if (progress < 60) return "40-60";
        if (progress < 80) return "60-80";
        return "80-100";
    }

    private Map<String, Object> parseMetadata(String metadata) {
        if (metadata == null || metadata.isBlank()) {
            return Collections.emptyMap();
        }

        try {
            return objectMapper.readValue(metadata, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            log.debug("Failed to parse learning behavior metadata: {}", metadata);
            return Collections.emptyMap();
        }
    }

    private String resolveChapterId(LearningBehavior behavior, Map<String, Object> metadata) {
        if (metadata.get("chapterId") != null) {
            return String.valueOf(metadata.get("chapterId"));
        }

        String resourceId = behavior.getResourceId();
        if (resourceId == null || resourceId.isBlank()) {
            return null;
        }

        if (resourceId.startsWith("chapter-quiz:")) {
            String[] parts = resourceId.split(":");
            if (parts.length >= 3) {
                return parts[2];
            }
        }

        if (resourceId.contains(":")) {
            String[] parts = resourceId.split(":");
            return parts[parts.length - 1];
        }

        return null;
    }

    private static class ChapterQuizAggregate {
        String chapterId;
        String chapterTitle;
        int attemptCount = 0;
        int passCount = 0;
        int lowScoreCount = 0;
        double totalScore = 0.0;
        Set<String> participantIds = new HashSet<>();
        LocalDateTime latestSubmitAt;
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
     * 获取学号
     */
    private String getStudentNumber(User student) {
        // 从用户profile中获取学号
        // 简化实现，实际应该从UserProfile中获取
        return "STU" + student.getId().substring(0, 8);
    }
}
