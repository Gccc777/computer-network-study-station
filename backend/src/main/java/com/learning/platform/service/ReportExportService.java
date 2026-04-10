package com.learning.platform.service;

import com.learning.platform.dto.*;
import com.learning.platform.entity.LearningBehavior;
import com.learning.platform.entity.User;
import com.learning.platform.entity.UserLearningProgress;
import com.learning.platform.enums.ActivityType;
import com.learning.platform.repository.UserLearningProgressRepository;
import com.learning.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 报告导出服务类 (Report Export Service)
 * 
 * 提供学习报告导出和数据筛选功能
 * Provides learning report export and data filtering functionality
 * 
 * 验证: 需求 7.4, 7.5
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReportExportService {

    private final UserRepository userRepository;
    private final UserLearningProgressRepository progressRepository;
    private final LearningBehaviorService learningBehaviorService;
    private final PersonalizationService personalizationService;
    private final DataAnalysisService dataAnalysisService;

    // 存储报告模板（简化实现，实际应该使用数据库）
    private final Map<String, ReportTemplateDto> templates = new HashMap<>();

    /**
     * 生成学生学习报告
     * Generate student learning report
     * 
     * @param studentId 学生ID
     * @param filterCriteria 筛选条件
     * @return 学习报告
     */
    public LearningReportDto generateStudentReport(String studentId, DataFilterCriteria filterCriteria) {
        log.info("Generating student report for studentId: {}", studentId);
        
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found: " + studentId));
        
        // 应用时间筛选
        LocalDateTime startTime = filterCriteria != null && filterCriteria.getStartTime() != null ?
                filterCriteria.getStartTime() : LocalDateTime.now().minusMonths(1);
        LocalDateTime endTime = filterCriteria != null && filterCriteria.getEndTime() != null ?
                filterCriteria.getEndTime() : LocalDateTime.now();
        
        // 收集学生数据
        StudentPerformanceDto studentInfo = calculateStudentPerformance(student);
        Map<String, Object> behaviorSummary = generateBehaviorSummary(studentId, startTime, endTime);
        List<Map<String, Object>> progressDetails = generateProgressDetails(studentId, filterCriteria);
        List<Map<String, Object>> quizScores = generateQuizScores(studentId, startTime, endTime);
        List<Map<String, Object>> experimentScores = generateExperimentScores(studentId, startTime, endTime);
        List<WeakPointDto> weakPoints = personalizationService.identifyWeakPoints(studentId);
        List<String> recommendations = generateRecommendations(studentId);
        
        String timeRange = formatTimeRange(startTime, endTime);
        
        LearningReportDto report = LearningReportDto.builder()
                .reportId(UUID.randomUUID().toString())
                .reportType("STUDENT")
                .title(String.format("学生学习报告 - %s", student.getUsername()))
                .generatedAt(LocalDateTime.now())
                .timeRange(timeRange)
                .studentInfo(studentInfo)
                .behaviorSummary(behaviorSummary)
                .progressDetails(progressDetails)
                .quizScores(quizScores)
                .experimentScores(experimentScores)
                .weakPoints(weakPoints)
                .recommendations(recommendations)
                .build();
        
        log.info("Generated student report: {}", report.getReportId());
        return report;
    }

    /**
     * 生成班级学习报告
     * Generate class learning report
     * 
     * @param classId 班级ID
     * @param filterCriteria 筛选条件
     * @return 学习报告
     */
    public LearningReportDto generateClassReport(String classId, DataFilterCriteria filterCriteria) {
        log.info("Generating class report for classId: {}", classId);
        
        Integer timeRange = filterCriteria != null && filterCriteria.getStartTime() != null ?
                (int) java.time.Duration.between(filterCriteria.getStartTime(), LocalDateTime.now()).toDays() : 30;
        
        ClassStatisticsDto classStatistics = dataAnalysisService.getClassStatistics(classId, timeRange);
        
        LocalDateTime startTime = filterCriteria != null && filterCriteria.getStartTime() != null ?
                filterCriteria.getStartTime() : LocalDateTime.now().minusDays(timeRange);
        LocalDateTime endTime = filterCriteria != null && filterCriteria.getEndTime() != null ?
                filterCriteria.getEndTime() : LocalDateTime.now();
        
        String timeRangeStr = formatTimeRange(startTime, endTime);
        
        LearningReportDto report = LearningReportDto.builder()
                .reportId(UUID.randomUUID().toString())
                .reportType("CLASS")
                .title(String.format("班级学习报告 - %s", classStatistics.getClassName()))
                .generatedAt(LocalDateTime.now())
                .timeRange(timeRangeStr)
                .classStatistics(classStatistics)
                .build();
        
        log.info("Generated class report: {}", report.getReportId());
        return report;
    }

    /**
     * 根据筛选条件过滤学生数据
     * Filter student data based on criteria
     * 
     * @param filterCriteria 筛选条件
     * @return 筛选后的学生表现列表
     */
    public List<StudentPerformanceDto> filterStudentData(DataFilterCriteria filterCriteria) {
        log.info("Filtering student data with criteria: {}", filterCriteria);
        
        // 获取所有学生或指定学生
        List<User> students;
        if (filterCriteria.getStudentIds() != null && !filterCriteria.getStudentIds().isEmpty()) {
            students = userRepository.findAllById(filterCriteria.getStudentIds());
        } else if (filterCriteria.getClassIds() != null && !filterCriteria.getClassIds().isEmpty()) {
            // TODO: 根据班级ID获取学生
            students = userRepository.findByRole(com.learning.platform.enums.UserRole.STUDENT);
        } else {
            students = userRepository.findByRole(com.learning.platform.enums.UserRole.STUDENT);
        }
        
        // 计算每个学生的表现
        List<StudentPerformanceDto> performances = students.stream()
                .map(this::calculateStudentPerformance)
                .collect(Collectors.toList());
        
        // 应用筛选条件
        performances = applyFilters(performances, filterCriteria);
        
        // 应用排序
        performances = applySorting(performances, filterCriteria);
        
        // 应用分页
        performances = applyPagination(performances, filterCriteria);
        
        log.info("Filtered {} students", performances.size());
        return performances;
    }

    /**
     * 创建报告模板
     * Create report template
     * 
     * @param template 报告模板
     * @return 创建的模板
     */
    public ReportTemplateDto createReportTemplate(ReportTemplateDto template) {
        log.info("Creating report template: {}", template.getTemplateName());
        
        String templateId = UUID.randomUUID().toString();
        template.setTemplateId(templateId);
        template.setCreatedAt(LocalDateTime.now());
        template.setUpdatedAt(LocalDateTime.now());
        
        templates.put(templateId, template);
        
        log.info("Created report template: {}", templateId);
        return template;
    }

    /**
     * 获取报告模板
     * Get report template
     * 
     * @param templateId 模板ID
     * @return 报告模板
     */
    public ReportTemplateDto getReportTemplate(String templateId) {
        log.debug("Getting report template: {}", templateId);
        
        ReportTemplateDto template = templates.get(templateId);
        if (template == null) {
            throw new RuntimeException("Report template not found: " + templateId);
        }
        
        return template;
    }

    /**
     * 获取所有报告模板
     * Get all report templates
     * 
     * @return 报告模板列表
     */
    public List<ReportTemplateDto> getAllReportTemplates() {
        log.debug("Getting all report templates");
        return new ArrayList<>(templates.values());
    }

    /**
     * 更新报告模板
     * Update report template
     * 
     * @param templateId 模板ID
     * @param template 更新的模板数据
     * @return 更新后的模板
     */
    public ReportTemplateDto updateReportTemplate(String templateId, ReportTemplateDto template) {
        log.info("Updating report template: {}", templateId);
        
        ReportTemplateDto existingTemplate = templates.get(templateId);
        if (existingTemplate == null) {
            throw new RuntimeException("Report template not found: " + templateId);
        }
        
        template.setTemplateId(templateId);
        template.setCreatedAt(existingTemplate.getCreatedAt());
        template.setUpdatedAt(LocalDateTime.now());
        
        templates.put(templateId, template);
        
        log.info("Updated report template: {}", templateId);
        return template;
    }

    /**
     * 删除报告模板
     * Delete report template
     * 
     * @param templateId 模板ID
     */
    public void deleteReportTemplate(String templateId) {
        log.info("Deleting report template: {}", templateId);
        
        ReportTemplateDto template = templates.remove(templateId);
        if (template == null) {
            throw new RuntimeException("Report template not found: " + templateId);
        }
        
        log.info("Deleted report template: {}", templateId);
    }

    /**
     * 使用模板生成报告
     * Generate report using template
     * 
     * @param templateId 模板ID
     * @param targetId 目标ID（学生ID或班级ID）
     * @return 学习报告
     */
    public LearningReportDto generateReportFromTemplate(String templateId, String targetId) {
        log.info("Generating report from template: {} for target: {}", templateId, targetId);
        
        ReportTemplateDto template = getReportTemplate(templateId);
        DataFilterCriteria filterCriteria = template.getFilterCriteria();
        
        LearningReportDto report;
        switch (template.getTemplateType()) {
            case "STUDENT_REPORT":
                report = generateStudentReport(targetId, filterCriteria);
                break;
            case "CLASS_REPORT":
                report = generateClassReport(targetId, filterCriteria);
                break;
            default:
                throw new RuntimeException("Unsupported template type: " + template.getTemplateType());
        }
        
        log.info("Generated report from template: {}", report.getReportId());
        return report;
    }

    /**
     * 导出报告为指定格式
     * Export report in specified format
     * 
     * @param report 学习报告
     * @param format 导出格式（PDF, EXCEL, CSV, JSON）
     * @return 导出的数据（字节数组）
     */
    public byte[] exportReport(LearningReportDto report, String format) {
        log.info("Exporting report {} in format: {}", report.getReportId(), format);
        
        switch (format.toUpperCase()) {
            case "JSON":
                return exportAsJson(report);
            case "CSV":
                return exportAsCsv(report);
            case "EXCEL":
                // TODO: 实现Excel导出
                log.warn("Excel export not implemented yet");
                return exportAsJson(report);
            case "PDF":
                // TODO: 实现PDF导出
                log.warn("PDF export not implemented yet");
                return exportAsJson(report);
            default:
                throw new RuntimeException("Unsupported export format: " + format);
        }
    }

    // ========== 私有辅助方法 ==========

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
                .studentNumber("STU" + userId.substring(0, 8))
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
     * 生成行为摘要
     */
    private Map<String, Object> generateBehaviorSummary(
            String userId, LocalDateTime startTime, LocalDateTime endTime) {
        
        List<LearningBehavior> behaviors = learningBehaviorService
                .getUserBehaviorsInRange(userId, startTime, endTime);
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalBehaviors", behaviors.size());
        summary.put("learningHours", learningBehaviorService.calculateLearningHoursInRange(
                userId, startTime, endTime));
        
        Map<ActivityType, Long> actionDistribution = behaviors.stream()
                .collect(Collectors.groupingBy(
                        LearningBehavior::getActionType,
                        Collectors.counting()
                ));
        summary.put("actionDistribution", actionDistribution);
        
        return summary;
    }

    /**
     * 生成进度详情
     */
    private List<Map<String, Object>> generateProgressDetails(
            String userId, DataFilterCriteria filterCriteria) {
        
        List<UserLearningProgress> progressList = progressRepository.findByUserId(userId);
        
        // 应用知识点筛选
        if (filterCriteria != null && filterCriteria.getKnowledgePointIds() != null) {
            progressList = progressList.stream()
                    .filter(p -> filterCriteria.getKnowledgePointIds().contains(p.getNodeId()))
                    .collect(Collectors.toList());
        }
        
        // 应用进度筛选
        if (filterCriteria != null && filterCriteria.getMinProgress() != null) {
            progressList = progressList.stream()
                    .filter(p -> p.getProgress() >= filterCriteria.getMinProgress())
                    .collect(Collectors.toList());
        }
        if (filterCriteria != null && filterCriteria.getMaxProgress() != null) {
            progressList = progressList.stream()
                    .filter(p -> p.getProgress() <= filterCriteria.getMaxProgress())
                    .collect(Collectors.toList());
        }
        
        return progressList.stream()
                .map(p -> {
                    Map<String, Object> detail = new HashMap<>();
                    detail.put("nodeId", p.getNodeId());
                    detail.put("progress", p.getProgress());
                    detail.put("timeSpent", p.getTimeSpent());
                    detail.put("completed", p.getCompleted());
                    detail.put("lastAccessed", p.getLastAccessed());
                    return detail;
                })
                .collect(Collectors.toList());
    }

    /**
     * 生成测验成绩
     */
    private List<Map<String, Object>> generateQuizScores(
            String userId, LocalDateTime startTime, LocalDateTime endTime) {
        
        List<LearningBehavior> quizBehaviors = learningBehaviorService
                .getUserBehaviorsInRange(userId, startTime, endTime).stream()
                .filter(b -> b.getActionType() == ActivityType.SUBMIT_QUIZ)
                .collect(Collectors.toList());
        
        return quizBehaviors.stream()
                .map(b -> {
                    Map<String, Object> score = new HashMap<>();
                    score.put("quizId", b.getResourceId());
                    score.put("score", b.getScore());
                    score.put("timestamp", b.getTimestamp());
                    score.put("duration", b.getDurationSeconds());
                    return score;
                })
                .collect(Collectors.toList());
    }

    /**
     * 生成实验成绩
     */
    private List<Map<String, Object>> generateExperimentScores(
            String userId, LocalDateTime startTime, LocalDateTime endTime) {
        
        List<LearningBehavior> experimentBehaviors = learningBehaviorService
                .getUserBehaviorsInRange(userId, startTime, endTime).stream()
                .filter(b -> b.getActionType() == ActivityType.SUBMIT_EXPERIMENT)
                .collect(Collectors.toList());
        
        return experimentBehaviors.stream()
                .map(b -> {
                    Map<String, Object> score = new HashMap<>();
                    score.put("experimentId", b.getResourceId());
                    score.put("score", b.getScore());
                    score.put("timestamp", b.getTimestamp());
                    score.put("duration", b.getDurationSeconds());
                    return score;
                })
                .collect(Collectors.toList());
    }

    /**
     * 生成学习建议
     */
    private List<String> generateRecommendations(String userId) {
        List<LearningRecommendationDto> recommendations = personalizationService
                .generateRecommendations(userId);
        
        return recommendations.stream()
                .limit(5)
                .map(r -> r.getTitle() + ": " + r.getDescription())
                .collect(Collectors.toList());
    }

    /**
     * 应用筛选条件
     */
    private List<StudentPerformanceDto> applyFilters(
            List<StudentPerformanceDto> performances, DataFilterCriteria filterCriteria) {
        
        if (filterCriteria == null) {
            return performances;
        }
        
        // 进度筛选
        if (filterCriteria.getMinProgress() != null) {
            performances = performances.stream()
                    .filter(p -> p.getProgress() >= filterCriteria.getMinProgress())
                    .collect(Collectors.toList());
        }
        if (filterCriteria.getMaxProgress() != null) {
            performances = performances.stream()
                    .filter(p -> p.getProgress() <= filterCriteria.getMaxProgress())
                    .collect(Collectors.toList());
        }
        
        // 得分筛选
        if (filterCriteria.getMinScore() != null) {
            performances = performances.stream()
                    .filter(p -> p.getAverageScore() >= filterCriteria.getMinScore())
                    .collect(Collectors.toList());
        }
        if (filterCriteria.getMaxScore() != null) {
            performances = performances.stream()
                    .filter(p -> p.getAverageScore() <= filterCriteria.getMaxScore())
                    .collect(Collectors.toList());
        }
        
        // 活跃度筛选
        if (filterCriteria.getActivityFilter() != null) {
            switch (filterCriteria.getActivityFilter()) {
                case "ACTIVE":
                    performances = performances.stream()
                            .filter(p -> p.getActivityScore() >= 50)
                            .collect(Collectors.toList());
                    break;
                case "INACTIVE":
                    performances = performances.stream()
                            .filter(p -> p.getActivityScore() < 50)
                            .collect(Collectors.toList());
                    break;
            }
        }
        
        return performances;
    }

    /**
     * 应用排序
     */
    private List<StudentPerformanceDto> applySorting(
            List<StudentPerformanceDto> performances, DataFilterCriteria filterCriteria) {
        
        if (filterCriteria == null || filterCriteria.getSortBy() == null) {
            return performances;
        }
        
        Comparator<StudentPerformanceDto> comparator = null;
        
        switch (filterCriteria.getSortBy()) {
            case "progress":
                comparator = Comparator.comparing(StudentPerformanceDto::getProgress);
                break;
            case "averageScore":
                comparator = Comparator.comparing(StudentPerformanceDto::getAverageScore);
                break;
            case "learningHours":
                comparator = Comparator.comparing(StudentPerformanceDto::getLearningHours);
                break;
            case "activityScore":
                comparator = Comparator.comparing(StudentPerformanceDto::getActivityScore);
                break;
            default:
                return performances;
        }
        
        if ("DESC".equalsIgnoreCase(filterCriteria.getSortDirection())) {
            comparator = comparator.reversed();
        }
        
        return performances.stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    /**
     * 应用分页
     */
    private List<StudentPerformanceDto> applyPagination(
            List<StudentPerformanceDto> performances, DataFilterCriteria filterCriteria) {
        
        if (filterCriteria == null || filterCriteria.getPage() == null || 
            filterCriteria.getPageSize() == null) {
            return performances;
        }
        
        int page = filterCriteria.getPage();
        int pageSize = filterCriteria.getPageSize();
        int start = page * pageSize;
        int end = Math.min(start + pageSize, performances.size());
        
        if (start >= performances.size()) {
            return Collections.emptyList();
        }
        
        return performances.subList(start, end);
    }

    /**
     * 格式化时间范围
     */
    private String formatTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return String.format("%s 至 %s", 
                startTime.format(formatter), 
                endTime.format(formatter));
    }

    /**
     * 导出为JSON格式
     */
    private byte[] exportAsJson(LearningReportDto report) {
        try {
            // 简化实现：使用toString
            String json = report.toString();
            return json.getBytes("UTF-8");
        } catch (Exception e) {
            log.error("Error exporting report as JSON", e);
            throw new RuntimeException("Failed to export report as JSON", e);
        }
    }

    /**
     * 导出为CSV格式
     */
    private byte[] exportAsCsv(LearningReportDto report) {
        try {
            StringBuilder csv = new StringBuilder();
            csv.append("Report Type,").append(report.getReportType()).append("\n");
            csv.append("Title,").append(report.getTitle()).append("\n");
            csv.append("Generated At,").append(report.getGeneratedAt()).append("\n");
            csv.append("Time Range,").append(report.getTimeRange()).append("\n");
            
            // 添加更多数据...
            
            return csv.toString().getBytes("UTF-8");
        } catch (Exception e) {
            log.error("Error exporting report as CSV", e);
            throw new RuntimeException("Failed to export report as CSV", e);
        }
    }
}
