package com.learning.platform.service;

import com.learning.platform.dto.*;
import com.learning.platform.entity.LearningBehavior;
import com.learning.platform.entity.User;
import com.learning.platform.entity.UserLearningProgress;
import com.learning.platform.enums.ActivityType;
import com.learning.platform.enums.UserRole;
import com.learning.platform.repository.LearningBehaviorRepository;
import com.learning.platform.repository.UserLearningProgressRepository;
import com.learning.platform.repository.UserRepository;
import net.jqwik.api.*;
import net.jqwik.api.lifecycle.BeforeProperty;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 学习报告导出和筛选属性测�?
 * Feature: network-security-learning-platform, Property 22: 学习报告导出和筛�?
 * 验证: 需�?7.4, 7.5
 */
class ReportExportPropertyTest {

    private UserRepository userRepository;
    private UserLearningProgressRepository progressRepository;
    private LearningBehaviorRepository learningBehaviorRepository;
    private LearningBehaviorService learningBehaviorService;
    private PersonalizationService personalizationService;
    private DataAnalysisService dataAnalysisService;
    private ReportExportService reportExportService;

    @BeforeProperty
    void setUp() {
        userRepository = Mockito.mock(UserRepository.class);
        progressRepository = Mockito.mock(UserLearningProgressRepository.class);
        learningBehaviorRepository = Mockito.mock(LearningBehaviorRepository.class);
        
        learningBehaviorService = new LearningBehaviorService(learningBehaviorRepository);
        personalizationService = new PersonalizationService(
                learningBehaviorService,
                progressRepository,
                Mockito.mock(com.learning.platform.repository.KnowledgeNodeRepository.class)
        );
        dataAnalysisService = new DataAnalysisService(
                userRepository,
                progressRepository,
                learningBehaviorService,
                personalizationService
        );
        reportExportService = new ReportExportService(
                userRepository,
                progressRepository,
                learningBehaviorService,
                personalizationService,
                dataAnalysisService
        );
    }

    /**
     * 属�?22: 学习报告导出和筛�?
     * 对于任何教师的数据需求，系统应该提供可导出的学习报告并支持多维度数据筛�?
     * 
     * Feature: network-security-learning-platform, Property 22: 学习报告导出和筛�?
     * **验证: 需�?7.4, 7.5**
     */
    @Property(tries = 100)
    void learningReportExportAndFiltering(
            @ForAll("studentIds") String studentId,
            @ForAll("filterCriteria") DataFilterCriteria filterCriteria
    ) {
        // Given: A student with learning data and filter criteria
        User student = createStudent(studentId);
        when(userRepository.findById(studentId)).thenReturn(Optional.of(student));
        
        // Setup learning data
        setupStudentLearningData(studentId);

        // When: Generate student report with filter criteria
        LearningReportDto report = reportExportService.generateStudentReport(studentId, filterCriteria);

        // Then: Verify report export integrity
        // 1. Report should have valid basic information
        assertThat(report).isNotNull();
        assertThat(report.getReportId()).isNotNull();
        assertThat(report.getReportType()).isEqualTo("STUDENT");
        assertThat(report.getTitle()).isNotNull();
        assertThat(report.getTitle()).contains(student.getUsername());
        assertThat(report.getGeneratedAt()).isNotNull();
        assertThat(report.getGeneratedAt()).isBeforeOrEqualTo(LocalDateTime.now());
        
        // 2. Time range should be present and valid
        assertThat(report.getTimeRange()).isNotNull();
        assertThat(report.getTimeRange()).isNotEmpty();
        
        // 3. Student information should be complete
        assertThat(report.getStudentInfo()).isNotNull();
        assertThat(report.getStudentInfo().getStudentId()).isEqualTo(studentId);
        assertThat(report.getStudentInfo().getStudentName()).isEqualTo(student.getUsername());
        assertThat(report.getStudentInfo().getProgress()).isBetween(0, 100);
        assertThat(report.getStudentInfo().getAverageScore()).isBetween(0.0, 100.0);
        assertThat(report.getStudentInfo().getLearningHours()).isGreaterThanOrEqualTo(0.0);
        
        // 4. Behavior summary should be present
        assertThat(report.getBehaviorSummary()).isNotNull();
        assertThat(report.getBehaviorSummary()).containsKey("totalBehaviors");
        assertThat(report.getBehaviorSummary()).containsKey("learningHours");
        assertThat(report.getBehaviorSummary()).containsKey("actionDistribution");
        
        // 5. Progress details should be present and filtered correctly
        assertThat(report.getProgressDetails()).isNotNull();
        if (filterCriteria != null) {
            // Verify filtering is applied
            report.getProgressDetails().forEach(detail -> {
                // Check progress range filtering
                if (filterCriteria.getMinProgress() != null) {
                    assertThat((Integer) detail.get("progress"))
                            .isGreaterThanOrEqualTo(filterCriteria.getMinProgress());
                }
                if (filterCriteria.getMaxProgress() != null) {
                    assertThat((Integer) detail.get("progress"))
                            .isLessThanOrEqualTo(filterCriteria.getMaxProgress());
                }
                
                // Check knowledge point filtering
                if (filterCriteria.getKnowledgePointIds() != null && 
                    !filterCriteria.getKnowledgePointIds().isEmpty()) {
                    assertThat(filterCriteria.getKnowledgePointIds())
                            .contains((String) detail.get("nodeId"));
                }
            });
        }
        
        // 6. Quiz scores should be present
        assertThat(report.getQuizScores()).isNotNull();
        report.getQuizScores().forEach(score -> {
            assertThat(score).containsKey("quizId");
            assertThat(score).containsKey("score");
            assertThat(score).containsKey("timestamp");
            if (score.get("score") != null) {
                assertThat((Double) score.get("score")).isBetween(0.0, 100.0);
            }
        });
        
        // 7. Experiment scores should be present
        assertThat(report.getExperimentScores()).isNotNull();
        report.getExperimentScores().forEach(score -> {
            assertThat(score).containsKey("experimentId");
            assertThat(score).containsKey("score");
            assertThat(score).containsKey("timestamp");
            if (score.get("score") != null) {
                assertThat((Double) score.get("score")).isBetween(0.0, 100.0);
            }
        });
        
        // 8. Weak points should be present
        assertThat(report.getWeakPoints()).isNotNull();
        report.getWeakPoints().forEach(weakPoint -> {
            assertThat(weakPoint.getResourceId()).isNotNull();
            assertThat(weakPoint.getResourceType()).isNotNull();
            assertThat(weakPoint.getSeverity()).isIn("HIGH", "MEDIUM", "LOW");
        });
        
        // 9. Recommendations should be present
        assertThat(report.getRecommendations()).isNotNull();
        assertThat(report.getRecommendations().size()).isLessThanOrEqualTo(5);
        
        // Verify repository interactions
        verify(userRepository, atLeastOnce()).findById(studentId);
        
        // Reset mocks for next iteration
        Mockito.reset(userRepository, progressRepository, learningBehaviorRepository);
    }

    /**
     * 属性测试：班级报告导出
     * 验证班级报告导出的完整�?
     */
    @Property(tries = 100)
    void classReportExport(
            @ForAll("classIds") String classId,
            @ForAll("filterCriteria") DataFilterCriteria filterCriteria,
            @ForAll("studentList") List<User> students
    ) {
        // Given: A class with students
        when(userRepository.findByRole(UserRole.STUDENT)).thenReturn(students);
        
        // Setup learning data for all students
        for (User student : students) {
            setupStudentLearningData(student.getId());
        }

        // When: Generate class report
        LearningReportDto report = reportExportService.generateClassReport(classId, filterCriteria);

        // Then: Verify class report integrity
        // 1. Report should have valid basic information
        assertThat(report).isNotNull();
        assertThat(report.getReportId()).isNotNull();
        assertThat(report.getReportType()).isEqualTo("CLASS");
        assertThat(report.getTitle()).isNotNull();
        assertThat(report.getGeneratedAt()).isNotNull();
        assertThat(report.getTimeRange()).isNotNull();
        
        // 2. Class statistics should be present and complete
        assertThat(report.getClassStatistics()).isNotNull();
        assertThat(report.getClassStatistics().getClassId()).isEqualTo(classId);
        assertThat(report.getClassStatistics().getTotalStudents()).isEqualTo(students.size());
        assertThat(report.getClassStatistics().getAverageProgress()).isBetween(0.0, 100.0);
        assertThat(report.getClassStatistics().getAverageLearningHours()).isGreaterThanOrEqualTo(0.0);
        
        // Reset mocks
        Mockito.reset(userRepository, progressRepository, learningBehaviorRepository);
    }

    /**
     * 属性测试：数据筛选功�?
     * 验证多维度数据筛选的准确�?
     */
    @Property(tries = 100)
    void dataFilteringFunctionality(
            @ForAll("filterCriteria") DataFilterCriteria filterCriteria,
            @ForAll("studentList") List<User> students
    ) {
        // Given: Students with various performance levels
        when(userRepository.findByRole(UserRole.STUDENT)).thenReturn(students);
        when(userRepository.findAllById(anyList())).thenReturn(students);
        
        // Setup learning data for all students
        for (User student : students) {
            setupStudentLearningData(student.getId());
        }

        // When: Filter student data
        List<StudentPerformanceDto> filteredStudents = reportExportService
                .filterStudentData(filterCriteria);

        // Then: Verify filtering results
        assertThat(filteredStudents).isNotNull();
        
        // 1. All filtered students should meet the criteria
        filteredStudents.forEach(student -> {
            // Progress filtering
            if (filterCriteria.getMinProgress() != null) {
                assertThat(student.getProgress())
                        .isGreaterThanOrEqualTo(filterCriteria.getMinProgress());
            }
            if (filterCriteria.getMaxProgress() != null) {
                assertThat(student.getProgress())
                        .isLessThanOrEqualTo(filterCriteria.getMaxProgress());
            }
            
            // Score filtering
            if (filterCriteria.getMinScore() != null) {
                assertThat(student.getAverageScore())
                        .isGreaterThanOrEqualTo(filterCriteria.getMinScore());
            }
            if (filterCriteria.getMaxScore() != null) {
                assertThat(student.getAverageScore())
                        .isLessThanOrEqualTo(filterCriteria.getMaxScore());
            }
            
            // Activity filtering
            if ("ACTIVE".equals(filterCriteria.getActivityFilter())) {
                assertThat(student.getActivityScore()).isGreaterThanOrEqualTo(50.0);
            } else if ("INACTIVE".equals(filterCriteria.getActivityFilter())) {
                assertThat(student.getActivityScore()).isLessThan(50.0);
            }
        });
        
        // 2. Sorting should be applied correctly
        if (filterCriteria.getSortBy() != null && filteredStudents.size() > 1) {
            boolean isDescending = "DESC".equalsIgnoreCase(filterCriteria.getSortDirection());
            
            for (int i = 0; i < filteredStudents.size() - 1; i++) {
                StudentPerformanceDto current = filteredStudents.get(i);
                StudentPerformanceDto next = filteredStudents.get(i + 1);
                
                switch (filterCriteria.getSortBy()) {
                    case "progress":
                        if (isDescending) {
                            assertThat(current.getProgress()).isGreaterThanOrEqualTo(next.getProgress());
                        } else {
                            assertThat(current.getProgress()).isLessThanOrEqualTo(next.getProgress());
                        }
                        break;
                    case "averageScore":
                        if (isDescending) {
                            assertThat(current.getAverageScore()).isGreaterThanOrEqualTo(next.getAverageScore());
                        } else {
                            assertThat(current.getAverageScore()).isLessThanOrEqualTo(next.getAverageScore());
                        }
                        break;
                    case "learningHours":
                        if (isDescending) {
                            assertThat(current.getLearningHours()).isGreaterThanOrEqualTo(next.getLearningHours());
                        } else {
                            assertThat(current.getLearningHours()).isLessThanOrEqualTo(next.getLearningHours());
                        }
                        break;
                    case "activityScore":
                        if (isDescending) {
                            assertThat(current.getActivityScore()).isGreaterThanOrEqualTo(next.getActivityScore());
                        } else {
                            assertThat(current.getActivityScore()).isLessThanOrEqualTo(next.getActivityScore());
                        }
                        break;
                }
            }
        }
        
        // 3. Pagination should be applied correctly
        if (filterCriteria.getPage() != null && filterCriteria.getPageSize() != null) {
            assertThat(filteredStudents.size()).isLessThanOrEqualTo(filterCriteria.getPageSize());
        }
        
        // Reset mocks
        Mockito.reset(userRepository, progressRepository, learningBehaviorRepository);
    }

    /**
     * 属性测试：报告导出格式
     * 验证报告可以导出为不同格�?
     */
    @Property(tries = 50)
    void reportExportFormats(
            @ForAll("studentIds") String studentId,
            @ForAll("exportFormats") String format
    ) {
        // Given: A generated report
        User student = createStudent(studentId);
        when(userRepository.findById(studentId)).thenReturn(Optional.of(student));
        setupStudentLearningData(studentId);
        
        LearningReportDto report = reportExportService.generateStudentReport(studentId, null);

        // When: Export report in specified format
        byte[] exportedData = reportExportService.exportReport(report, format);

        // Then: Verify export result
        assertThat(exportedData).isNotNull();
        assertThat(exportedData.length).isGreaterThan(0);
        
        // Verify format-specific characteristics
        String content = new String(exportedData);
        switch (format.toUpperCase()) {
            case "JSON":
                // JSON should contain report data
                assertThat(content).isNotEmpty();
                break;
            case "CSV":
                // CSV should contain report type and title
                assertThat(content).contains("Report Type");
                assertThat(content).contains(report.getReportType());
                break;
        }
        
        // Reset mocks
        Mockito.reset(userRepository, progressRepository, learningBehaviorRepository);
    }

    /**
     * 属性测试：报告模板管理
     * 验证报告模板的创建、更新和使用
     */
    @Property(tries = 50)
    void reportTemplateManagement(
            @ForAll("reportTemplate") ReportTemplateDto template
    ) {
        // When: Create report template
        ReportTemplateDto createdTemplate = reportExportService.createReportTemplate(template);

        // Then: Verify template creation
        assertThat(createdTemplate).isNotNull();
        assertThat(createdTemplate.getTemplateId()).isNotNull();
        assertThat(createdTemplate.getTemplateName()).isEqualTo(template.getTemplateName());
        assertThat(createdTemplate.getTemplateType()).isEqualTo(template.getTemplateType());
        assertThat(createdTemplate.getCreatedAt()).isNotNull();
        assertThat(createdTemplate.getUpdatedAt()).isNotNull();
        
        // When: Get template
        ReportTemplateDto retrievedTemplate = reportExportService
                .getReportTemplate(createdTemplate.getTemplateId());
        
        // Then: Verify retrieval
        assertThat(retrievedTemplate).isNotNull();
        assertThat(retrievedTemplate.getTemplateId()).isEqualTo(createdTemplate.getTemplateId());
        assertThat(retrievedTemplate.getTemplateName()).isEqualTo(template.getTemplateName());
        
        // When: Update template
        ReportTemplateDto updatedTemplate = ReportTemplateDto.builder()
                .templateName(template.getTemplateName() + " Updated")
                .templateType(template.getTemplateType())
                .filterCriteria(template.getFilterCriteria())
                .build();
        
        ReportTemplateDto result = reportExportService.updateReportTemplate(
                createdTemplate.getTemplateId(), updatedTemplate);
        
        // Then: Verify update
        assertThat(result).isNotNull();
        assertThat(result.getTemplateName()).contains("Updated");
        assertThat(result.getUpdatedAt()).isAfter(result.getCreatedAt());
        
        // When: Delete template
        reportExportService.deleteReportTemplate(createdTemplate.getTemplateId());
        
        // Then: Verify deletion
        assertThat(reportExportService.getAllReportTemplates())
                .noneMatch(t -> t.getTemplateId().equals(createdTemplate.getTemplateId()));
    }

    // ==================== Generators ====================

    /**
     * Generator for student IDs
     */
    @Provide
    Arbitrary<String> studentIds() {
        return Arbitraries.strings()
                .alpha()
                .ofLength(10)
                .map(s -> "student-" + s);
    }

    /**
     * Generator for class IDs
     */
    @Provide
    Arbitrary<String> classIds() {
        return Arbitraries.strings()
                .withCharRange('A', 'Z')
                .withCharRange('0', '9')
                .ofMinLength(5)
                .ofMaxLength(10)
                .map(s -> "CLASS-" + s);
    }

    /**
     * Generator for student lists
     */
    @Provide
    Arbitrary<List<User>> studentList() {
        return Arbitraries.integers().between(1, 15)
                .flatMap(count -> {
                    List<Arbitrary<User>> userArbitraries = new ArrayList<>();
                    for (int i = 0; i < count; i++) {
                        userArbitraries.add(generateStudent());
                    }
                    return Combinators.combine(userArbitraries).as(users -> users);
                });
    }

    /**
     * Generator for a single student
     */
    private Arbitrary<User> generateStudent() {
        return Combinators.combine(
                Arbitraries.strings().alpha().ofLength(10),
                Arbitraries.strings().alpha().ofLength(8)
        ).as((id, name) -> createStudent("user-" + id, "student-" + name));
    }

    /**
     * Generator for filter criteria
     */
    @Provide
    Arbitrary<DataFilterCriteria> filterCriteria() {
        return Combinators.combine(
                Arbitraries.integers().between(0, 100).optional(),
                Arbitraries.integers().between(0, 100).optional(),
                Arbitraries.doubles().between(0.0, 100.0).optional(),
                Arbitraries.doubles().between(0.0, 100.0).optional(),
                Arbitraries.of("ACTIVE", "INACTIVE", "ALL", null),
                Arbitraries.of("progress", "averageScore", "learningHours", "activityScore", null),
                Arbitraries.of("ASC", "DESC", null),
                Arbitraries.integers().between(0, 5).optional()
        ).flatAs((minProgress, maxProgress, minScore, maxScore, activityFilter, 
                  sortBy, sortDirection, page) -> 
                Arbitraries.integers().between(5, 20).optional().map(pageSize -> {
            
            // Ensure min <= max
            Integer finalMinProgress = minProgress.orElse(null);
            Integer finalMaxProgress = maxProgress.orElse(null);
            if (finalMinProgress != null && finalMaxProgress != null && finalMinProgress > finalMaxProgress) {
                int temp = finalMinProgress;
                finalMinProgress = finalMaxProgress;
                finalMaxProgress = temp;
            }
            
            Double finalMinScore = minScore.orElse(null);
            Double finalMaxScore = maxScore.orElse(null);
            if (finalMinScore != null && finalMaxScore != null && finalMinScore > finalMaxScore) {
                double temp = finalMinScore;
                finalMinScore = finalMaxScore;
                finalMaxScore = temp;
            }
            
            LocalDateTime now = LocalDateTime.now();
            int daysBack = Arbitraries.integers().between(7, 90).sample();
            
            return DataFilterCriteria.builder()
                    .startTime(now.minusDays(daysBack))
                    .endTime(now)
                    .minProgress(finalMinProgress)
                    .maxProgress(finalMaxProgress)
                    .minScore(finalMinScore)
                    .maxScore(finalMaxScore)
                    .activityFilter(activityFilter)
                    .sortBy(sortBy)
                    .sortDirection(sortDirection)
                    .page(page.orElse(null))
                    .pageSize(pageSize.orElse(null))
                    .build();
        }));
    }

    /**
     * Generator for export formats
     */
    @Provide
    Arbitrary<String> exportFormats() {
        return Arbitraries.of("JSON", "CSV");
    }

    /**
     * Generator for report templates
     */
    @Provide
    Arbitrary<ReportTemplateDto> reportTemplate() {
        return Combinators.combine(
                Arbitraries.strings().alpha().ofLength(10),
                Arbitraries.of("STUDENT_REPORT", "CLASS_REPORT"),
                filterCriteria()
        ).as((name, type, criteria) -> ReportTemplateDto.builder()
                .templateName("Template-" + name)
                .templateType(type)
                .filterCriteria(criteria)
                .build());
    }

    // ==================== Helper Methods ====================

    /**
     * Create a student user
     */
    private User createStudent(String userId) {
        return createStudent(userId, "student-" + userId.substring(0, 8));
    }

    private User createStudent(String userId, String username) {
        User user = new User();
        user.setId(userId);
        user.setUsername(username);
        user.setRole(UserRole.STUDENT);
        return user;
    }

    /**
     * Setup learning data for a student
     */
    private void setupStudentLearningData(String userId) {
        // Mock average progress
        Double avgProgress = Arbitraries.doubles().between(0.0, 100.0).sample();
        when(progressRepository.getAverageProgressByUserId(userId)).thenReturn(avgProgress);
        
        // Mock learning progress list
        List<UserLearningProgress> progressList = generateProgressList(userId);
        when(progressRepository.findByUserId(userId)).thenReturn(progressList);
        when(progressRepository.findByUserIdAndCompletedTrue(userId))
                .thenReturn(progressList.stream()
                        .filter(UserLearningProgress::getCompleted)
                        .collect(Collectors.toList()));
        
        // Mock learning behaviors
        List<LearningBehavior> behaviors = generateBehaviors(userId);
        when(learningBehaviorRepository.findByUserId(userId)).thenReturn(behaviors);
        when(learningBehaviorRepository.findRecentBehaviors(userId)).thenReturn(behaviors);
        when(learningBehaviorRepository.findFailedBehaviors(userId))
                .thenReturn(behaviors.stream()
                        .filter(b -> Boolean.FALSE.equals(b.getIsSuccess()))
                        .collect(Collectors.toList()));
        
        // Mock activity level calculation
        when(learningBehaviorRepository.findByUserIdAndTimestampBetween(
                eq(userId), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(behaviors);
        
        // Mock learning duration
        long totalSeconds = behaviors.stream()
                .mapToLong(b -> b.getDurationSeconds() != null ? b.getDurationSeconds() : 0)
                .sum();
        when(learningBehaviorRepository.calculateTotalLearningDuration(userId))
                .thenReturn(totalSeconds);
        
        // Mock score calculations
        double quizScore = behaviors.stream()
                .filter(b -> b.getActionType() == ActivityType.SUBMIT_QUIZ && b.getScore() != null)
                .mapToDouble(LearningBehavior::getScore)
                .average()
                .orElse(0.0);
        double experimentScore = behaviors.stream()
                .filter(b -> b.getActionType() == ActivityType.SUBMIT_EXPERIMENT && b.getScore() != null)
                .mapToDouble(LearningBehavior::getScore)
                .average()
                .orElse(0.0);
        
        when(learningBehaviorRepository.calculateAverageScoreByResourceType(userId, "QUIZ")).thenReturn(quizScore);
        when(learningBehaviorRepository.calculateAverageScoreByResourceType(userId, "EXPERIMENT")).thenReturn(experimentScore);
    }

    /**
     * Generate learning progress list for a user
     */
    private List<UserLearningProgress> generateProgressList(String userId) {
        int count = Arbitraries.integers().between(3, 10).sample();
        List<UserLearningProgress> progressList = new ArrayList<>();
        
        for (int i = 0; i < count; i++) {
            int progress = Arbitraries.integers().between(0, 100).sample();
            UserLearningProgress up = UserLearningProgress.builder()
                    .userId(userId)
                    .nodeId("node-" + Arbitraries.strings().alpha().ofLength(8).sample())
                    .progress(progress)
                    .completed(progress >= 80)
                    .timeSpent(Arbitraries.integers().between(10, 180).sample())
                    .lastAccessed(LocalDateTime.now().minusDays(
                            Arbitraries.integers().between(0, 30).sample()))
                    .build();
            progressList.add(up);
        }
        
        return progressList;
    }

    /**
     * Generate learning behaviors for a user
     */
    private List<LearningBehavior> generateBehaviors(String userId) {
        int count = Arbitraries.integers().between(5, 20).sample();
        List<LearningBehavior> behaviors = new ArrayList<>();
        
        for (int i = 0; i < count; i++) {
            ActivityType actionType = Arbitraries.of(
                    ActivityType.VIEW_CONTENT,
                    ActivityType.SUBMIT_QUIZ,
                    ActivityType.SUBMIT_EXPERIMENT,
                    ActivityType.CREATE_DISCUSSION
            ).sample();
            
            Double score = null;
            Boolean isSuccess = true;
            
            if (actionType == ActivityType.SUBMIT_QUIZ || actionType == ActivityType.SUBMIT_EXPERIMENT) {
                score = Arbitraries.doubles().between(0.0, 100.0).sample();
                isSuccess = score >= 60.0;
            }
            
            LearningBehavior behavior = LearningBehavior.builder()
                    .userId(userId)
                    .actionType(actionType)
                    .resourceId("resource-" + Arbitraries.strings().alpha().ofLength(8).sample())
                    .timestamp(LocalDateTime.now().minusDays(
                            Arbitraries.integers().between(0, 30).sample()))
                    .durationSeconds(Arbitraries.integers().between(60, 3600).sample())
                    .score(score)
                    .isSuccess(isSuccess)
                    .build();
            behaviors.add(behavior);
        }
        
        return behaviors;
    }
}
