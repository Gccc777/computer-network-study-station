package com.learning.platform.service;

import com.learning.platform.dto.ScoreAdjustmentRequest;
import com.learning.platform.dto.ScoreHistoryDto;
import com.learning.platform.dto.TeacherReviewRequest;
import com.learning.platform.dto.ExperimentSubmissionDto;
import com.learning.platform.entity.*;
import com.learning.platform.enums.DifficultyLevel;
import com.learning.platform.enums.ExperimentStatus;
import com.learning.platform.enums.SubmissionStatus;
import com.learning.platform.exception.BusinessException;
import com.learning.platform.repository.*;
import net.jqwik.api.*;
import net.jqwik.api.lifecycle.BeforeProperty;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 教师复查和调整权限属性测试
 * Feature: network-security-learning-platform, Property 14: 教师复查和调整权限
 * 验证: 需求 4.5, 5.4
 * 
 * 属性 14: 教师复查和调整权限
 * 对于任何AI评分结果，教师应该能够查看评分过程并进行人工调整
 */
class TeacherReviewPropertyTest {

    private ExperimentRepository experimentRepository;
    private ExperimentSubmissionRepository submissionRepository;
    private SubmissionAttachmentRepository attachmentRepository;
    private SubmissionVersionRepository versionRepository;
    private CourseRepository courseRepository;
    private ChapterRepository chapterRepository;
    private UserRepository userRepository;
    private FileStorageService fileStorageService;
    private ScoreHistoryRepository scoreHistoryRepository;
    private ExperimentService experimentService;

    @BeforeProperty
    void setUp() {
        experimentRepository = Mockito.mock(ExperimentRepository.class);
        submissionRepository = Mockito.mock(ExperimentSubmissionRepository.class);
        attachmentRepository = Mockito.mock(SubmissionAttachmentRepository.class);
        versionRepository = Mockito.mock(SubmissionVersionRepository.class);
        courseRepository = Mockito.mock(CourseRepository.class);
        chapterRepository = Mockito.mock(ChapterRepository.class);
        userRepository = Mockito.mock(UserRepository.class);
        fileStorageService = Mockito.mock(FileStorageService.class);
        scoreHistoryRepository = Mockito.mock(ScoreHistoryRepository.class);

        experimentService = new ExperimentService(
                experimentRepository,
                submissionRepository,
                attachmentRepository,
                versionRepository,
                courseRepository,
                chapterRepository,
                userRepository,
                fileStorageService,
                scoreHistoryRepository
        );
    }

    /**
     * 属性 14a: 教师复查权限验证
     * 对于任何AI评分完成的提交，只有该实验的教师才能进行复查评分
     * 
     * Feature: network-security-learning-platform, Property 14: 教师复查和调整权限
     * **验证: 需求 4.5**
     */
    @Property(tries = 100)
    void teacherCanReviewOwnExperimentSubmissions(
            @ForAll("validSubmissionIds") String submissionId,
            @ForAll("validTeacherIds") String teacherId,
            @ForAll("validAIScores") Double aiScore,
            @ForAll("validFinalScores") Double finalScore,
            @ForAll("validFeedback") String teacherFeedback
    ) {
        // Given: An AI-graded submission belonging to the teacher's experiment
        Experiment mockExperiment = createMockExperiment(teacherId);
        ExperimentSubmission mockSubmission = createMockAIGradedSubmission(submissionId, mockExperiment, aiScore);
        User mockTeacher = createMockTeacher(teacherId);

        when(submissionRepository.findById(submissionId)).thenReturn(Optional.of(mockSubmission));
        when(userRepository.findById(teacherId)).thenReturn(Optional.of(mockTeacher));
        when(scoreHistoryRepository.save(any(ScoreHistory.class))).thenAnswer(invocation -> {
            ScoreHistory history = invocation.getArgument(0);
            history.setId("history-" + System.nanoTime());
            return history;
        });
        when(submissionRepository.save(any(ExperimentSubmission.class))).thenAnswer(invocation -> {
            ExperimentSubmission sub = invocation.getArgument(0);
            sub.setUpdatedAt(LocalDateTime.now());
            return sub;
        });
        when(attachmentRepository.findBySubmissionId(submissionId)).thenReturn(List.of());

        TeacherReviewRequest request = TeacherReviewRequest.builder()
                .finalScore(finalScore)
                .teacherFeedback(teacherFeedback)
                .reason("教师复查评分")
                .build();

        // When: Teacher reviews the submission
        ExperimentSubmissionDto result = experimentService.reviewSubmission(submissionId, request, teacherId);

        // Then: Review should be successful
        // 1. Final score should be updated (需求 4.5 - 人工调整AI评分)
        assertThat(result).isNotNull();
        assertThat(result.getFinalScore()).isEqualTo(finalScore);
        
        // 2. Teacher feedback should be saved
        assertThat(result.getTeacherFeedback()).isEqualTo(teacherFeedback);
        
        // 3. Reviewer ID should be recorded
        assertThat(result.getReviewerId()).isEqualTo(teacherId);
        
        // 4. Review time should be recorded
        assertThat(result.getReviewedAt()).isNotNull();
        
        // 5. Status should be updated to TEACHER_REVIEWED
        assertThat(result.getStatus()).isEqualTo(SubmissionStatus.TEACHER_REVIEWED);

        // 6. Score history should be saved
        verify(scoreHistoryRepository).save(any(ScoreHistory.class));

        // Reset mocks for next iteration
        Mockito.reset(submissionRepository, userRepository, scoreHistoryRepository, attachmentRepository);
    }

    /**
     * 属性 14b: 非授权教师无法复查
     * 对于任何提交，非该实验的教师不能进行复查评分
     * 
     * Feature: network-security-learning-platform, Property 14: 教师复查和调整权限
     * **验证: 需求 4.5**
     */
    @Property(tries = 100)
    void unauthorizedTeacherCannotReview(
            @ForAll("validSubmissionIds") String submissionId,
            @ForAll("validTeacherIds") String experimentTeacherId,
            @ForAll("validTeacherIds") String unauthorizedTeacherId,
            @ForAll("validFinalScores") Double finalScore
    ) {
        // Ensure the two teacher IDs are different
        Assume.that(!experimentTeacherId.equals(unauthorizedTeacherId));

        // Given: A submission belonging to a different teacher's experiment
        Experiment mockExperiment = createMockExperiment(experimentTeacherId);
        ExperimentSubmission mockSubmission = createMockAIGradedSubmission(submissionId, mockExperiment, 75.0);

        when(submissionRepository.findById(submissionId)).thenReturn(Optional.of(mockSubmission));

        TeacherReviewRequest request = TeacherReviewRequest.builder()
                .finalScore(finalScore)
                .teacherFeedback("评价")
                .build();

        // When & Then: Unauthorized teacher should be rejected
        assertThatThrownBy(() -> experimentService.reviewSubmission(submissionId, request, unauthorizedTeacherId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("无权评阅此提交");

        // Verify no changes were made
        verify(submissionRepository, never()).save(any(ExperimentSubmission.class));
        verify(scoreHistoryRepository, never()).save(any(ScoreHistory.class));

        // Reset mocks for next iteration
        Mockito.reset(submissionRepository, scoreHistoryRepository);
    }

    /**
     * 属性 14c: 评分历史记录完整性
     * 对于任何教师复查操作，系统应该保存完整的评分历史记录
     * 
     * Feature: network-security-learning-platform, Property 14: 教师复查和调整权限
     * **验证: 需求 5.4**
     */
    @Property(tries = 100)
    void teacherReviewSavesCompleteHistory(
            @ForAll("validSubmissionIds") String submissionId,
            @ForAll("validTeacherIds") String teacherId,
            @ForAll("validAIScores") Double aiScore,
            @ForAll("validFinalScores") Double finalScore,
            @ForAll("validFeedback") String aiFeedback,
            @ForAll("validFeedback") String teacherFeedback,
            @ForAll("validReasons") String reason
    ) {
        // Given: An AI-graded submission
        Experiment mockExperiment = createMockExperiment(teacherId);
        ExperimentSubmission mockSubmission = createMockAIGradedSubmission(submissionId, mockExperiment, aiScore);
        mockSubmission.setAiFeedback(aiFeedback);
        User mockTeacher = createMockTeacher(teacherId);

        when(submissionRepository.findById(submissionId)).thenReturn(Optional.of(mockSubmission));
        when(userRepository.findById(teacherId)).thenReturn(Optional.of(mockTeacher));
        when(submissionRepository.save(any(ExperimentSubmission.class))).thenAnswer(invocation -> {
            ExperimentSubmission sub = invocation.getArgument(0);
            sub.setUpdatedAt(LocalDateTime.now());
            return sub;
        });
        when(attachmentRepository.findBySubmissionId(submissionId)).thenReturn(List.of());

        // Capture the saved history record
        ArgumentCaptor<ScoreHistory> historyCaptor = ArgumentCaptor.forClass(ScoreHistory.class);
        when(scoreHistoryRepository.save(historyCaptor.capture())).thenAnswer(invocation -> {
            ScoreHistory history = invocation.getArgument(0);
            history.setId("history-" + System.nanoTime());
            return history;
        });

        TeacherReviewRequest request = TeacherReviewRequest.builder()
                .finalScore(finalScore)
                .teacherFeedback(teacherFeedback)
                .reason(reason)
                .build();

        // When: Teacher reviews the submission
        experimentService.reviewSubmission(submissionId, request, teacherId);

        // Then: Verify complete history record is saved (需求 5.4 - 显示AI评分过程)
        ScoreHistory capturedHistory = historyCaptor.getValue();
        
        // 1. Submission ID should be recorded
        assertThat(capturedHistory.getSubmissionId()).isEqualTo(submissionId);
        
        // 2. Action type should be TEACHER_REVIEW
        assertThat(capturedHistory.getActionType()).isEqualTo("TEACHER_REVIEW");
        
        // 3. Operator ID should be the teacher
        assertThat(capturedHistory.getOperatorId()).isEqualTo(teacherId);
        
        // 4. Operator name should be recorded
        assertThat(capturedHistory.getOperatorName()).isNotNull();
        
        // 5. Previous score (AI score) should be recorded
        assertThat(capturedHistory.getPreviousScore()).isEqualTo(aiScore);
        
        // 6. New score should be recorded
        assertThat(capturedHistory.getNewScore()).isEqualTo(finalScore);
        
        // 7. Previous feedback should be recorded
        assertThat(capturedHistory.getPreviousFeedback()).isEqualTo(aiFeedback);
        
        // 8. New feedback should be recorded
        assertThat(capturedHistory.getNewFeedback()).isEqualTo(teacherFeedback);
        
        // 9. Reason should be recorded
        assertThat(capturedHistory.getReason()).isEqualTo(reason);

        // Reset mocks for next iteration
        Mockito.reset(submissionRepository, userRepository, scoreHistoryRepository, attachmentRepository);
    }

    /**
     * 属性 14d: 分数调整功能
     * 对于任何已评分的提交，教师应该能够调整分数并记录调整原因
     * 
     * Feature: network-security-learning-platform, Property 14: 教师复查和调整权限
     * **验证: 需求 4.5**
     */
    @Property(tries = 100)
    void teacherCanAdjustScore(
            @ForAll("validSubmissionIds") String submissionId,
            @ForAll("validTeacherIds") String teacherId,
            @ForAll("validAIScores") Double originalScore,
            @ForAll("validFinalScores") Double newScore,
            @ForAll("validReasons") String reason
    ) {
        // Given: A submission with existing score
        Experiment mockExperiment = createMockExperiment(teacherId);
        ExperimentSubmission mockSubmission = createMockAIGradedSubmission(submissionId, mockExperiment, originalScore);
        User mockTeacher = createMockTeacher(teacherId);

        when(submissionRepository.findById(submissionId)).thenReturn(Optional.of(mockSubmission));
        when(userRepository.findById(teacherId)).thenReturn(Optional.of(mockTeacher));
        when(scoreHistoryRepository.save(any(ScoreHistory.class))).thenAnswer(invocation -> {
            ScoreHistory history = invocation.getArgument(0);
            history.setId("history-" + System.nanoTime());
            return history;
        });
        when(submissionRepository.save(any(ExperimentSubmission.class))).thenAnswer(invocation -> {
            ExperimentSubmission sub = invocation.getArgument(0);
            sub.setUpdatedAt(LocalDateTime.now());
            return sub;
        });
        when(attachmentRepository.findBySubmissionId(submissionId)).thenReturn(List.of());

        ScoreAdjustmentRequest request = ScoreAdjustmentRequest.builder()
                .newScore(newScore)
                .reason(reason)
                .build();

        // When: Teacher adjusts the score
        ExperimentSubmissionDto result = experimentService.adjustScore(submissionId, request, teacherId);

        // Then: Score adjustment should be successful
        // 1. Final score should be updated (需求 4.5 - 人工调整)
        assertThat(result).isNotNull();
        assertThat(result.getFinalScore()).isEqualTo(newScore);
        
        // 2. Reviewer ID should be recorded
        assertThat(result.getReviewerId()).isEqualTo(teacherId);
        
        // 3. Review time should be recorded
        assertThat(result.getReviewedAt()).isNotNull();

        // 4. Score history should be saved with SCORE_ADJUSTMENT type
        ArgumentCaptor<ScoreHistory> historyCaptor = ArgumentCaptor.forClass(ScoreHistory.class);
        verify(scoreHistoryRepository).save(historyCaptor.capture());
        
        ScoreHistory capturedHistory = historyCaptor.getValue();
        assertThat(capturedHistory.getActionType()).isEqualTo("SCORE_ADJUSTMENT");
        assertThat(capturedHistory.getPreviousScore()).isEqualTo(originalScore);
        assertThat(capturedHistory.getNewScore()).isEqualTo(newScore);
        assertThat(capturedHistory.getReason()).isEqualTo(reason);

        // Reset mocks for next iteration
        Mockito.reset(submissionRepository, userRepository, scoreHistoryRepository, attachmentRepository);
    }

    /**
     * 属性 14e: 评分历史查询
     * 对于任何提交，教师和学生应该能够查看完整的评分历史
     * 
     * Feature: network-security-learning-platform, Property 14: 教师复查和调整权限
     * **验证: 需求 5.4**
     */
    @Property(tries = 100)
    void authorizedUsersCanViewScoreHistory(
            @ForAll("validSubmissionIds") String submissionId,
            @ForAll("validTeacherIds") String teacherId,
            @ForAll("validStudentIds") String studentId,
            @ForAll("validScoreHistoryList") List<ScoreHistory> historyList
    ) {
        // Given: A submission with score history
        Experiment mockExperiment = createMockExperiment(teacherId);
        ExperimentSubmission mockSubmission = createMockAIGradedSubmission(submissionId, mockExperiment, 80.0);
        mockSubmission.setStudentId(studentId);

        when(submissionRepository.findById(submissionId)).thenReturn(Optional.of(mockSubmission));
        when(scoreHistoryRepository.findBySubmissionIdOrderByCreatedAtDesc(submissionId)).thenReturn(historyList);

        // When: Teacher views score history
        List<ScoreHistoryDto> teacherResult = experimentService.getScoreHistory(submissionId, teacherId);

        // Then: Teacher should see complete history (需求 5.4 - 显示AI评分过程)
        assertThat(teacherResult).isNotNull();
        assertThat(teacherResult).hasSize(historyList.size());

        // When: Student views score history
        List<ScoreHistoryDto> studentResult = experimentService.getScoreHistory(submissionId, studentId);

        // Then: Student should also see complete history
        assertThat(studentResult).isNotNull();
        assertThat(studentResult).hasSize(historyList.size());

        // Reset mocks for next iteration
        Mockito.reset(submissionRepository, scoreHistoryRepository);
    }

    /**
     * 属性 14f: 非授权用户无法查看评分历史
     * 对于任何提交，非相关用户不能查看评分历史
     * 
     * Feature: network-security-learning-platform, Property 14: 教师复查和调整权限
     * **验证: 需求 5.4**
     */
    @Property(tries = 100)
    void unauthorizedUsersCannotViewScoreHistory(
            @ForAll("validSubmissionIds") String submissionId,
            @ForAll("validTeacherIds") String teacherId,
            @ForAll("validStudentIds") String studentId,
            @ForAll("validStudentIds") String unauthorizedUserId
    ) {
        // Ensure the unauthorized user is different from both teacher and student
        Assume.that(!unauthorizedUserId.equals(teacherId) && !unauthorizedUserId.equals(studentId));

        // Given: A submission belonging to a specific teacher and student
        Experiment mockExperiment = createMockExperiment(teacherId);
        ExperimentSubmission mockSubmission = createMockAIGradedSubmission(submissionId, mockExperiment, 80.0);
        mockSubmission.setStudentId(studentId);

        when(submissionRepository.findById(submissionId)).thenReturn(Optional.of(mockSubmission));

        // When & Then: Unauthorized user should be rejected
        assertThatThrownBy(() -> experimentService.getScoreHistory(submissionId, unauthorizedUserId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("无权查看评分历史");

        // Reset mocks for next iteration
        Mockito.reset(submissionRepository);
    }

    // ==================== Helper Methods ====================

    private Experiment createMockExperiment(String teacherId) {
        return Experiment.builder()
                .id("exp-" + System.nanoTime())
                .title("网络安全实验")
                .description("实验描述")
                .instructionContent("实验指导书内容")
                .courseId("course-123")
                .teacherId(teacherId)
                .difficultyLevel(DifficultyLevel.INTERMEDIATE)
                .status(ExperimentStatus.PUBLISHED)
                .maxScore(100)
                .gradingRubric("{\"purpose\": 20, \"procedure\": 30, \"analysis\": 30, \"conclusion\": 20}")
                .aiGradingEnabled(true)
                .build();
    }

    private ExperimentSubmission createMockAIGradedSubmission(String submissionId, Experiment experiment, Double aiScore) {
        return ExperimentSubmission.builder()
                .id(submissionId)
                .experiment(experiment)
                .studentId("student-" + System.nanoTime())
                .reportContent("# 实验报告\n\n实验内容...")
                .status(SubmissionStatus.AI_GRADED)
                .version(1)
                .aiScore(aiScore)
                .aiFeedback("AI评价内容")
                .createdAt(LocalDateTime.now())
                .build();
    }

    private User createMockTeacher(String teacherId) {
        User teacher = new User();
        teacher.setId(teacherId);
        teacher.setUsername("teacher_" + teacherId.substring(0, 8));
        return teacher;
    }

    // ==================== Generators ====================

    /**
     * Generator for valid submission IDs (UUID format)
     */
    @Provide
    Arbitrary<String> validSubmissionIds() {
        return Arbitraries.strings()
                .withCharRange('a', 'f')
                .withCharRange('0', '9')
                .ofLength(32)
                .map(s -> s.substring(0, 8) + "-" + s.substring(8, 12) + "-" +
                        s.substring(12, 16) + "-" + s.substring(16, 20) + "-" + s.substring(20));
    }

    /**
     * Generator for valid teacher IDs
     */
    @Provide
    Arbitrary<String> validTeacherIds() {
        return Arbitraries.strings()
                .withCharRange('a', 'f')
                .withCharRange('0', '9')
                .ofLength(32)
                .map(s -> "teacher-" + s.substring(0, 8));
    }

    /**
     * Generator for valid student IDs
     */
    @Provide
    Arbitrary<String> validStudentIds() {
        return Arbitraries.strings()
                .withCharRange('a', 'f')
                .withCharRange('0', '9')
                .ofLength(32)
                .map(s -> "student-" + s.substring(0, 8));
    }

    /**
     * Generator for valid AI scores (0-100)
     */
    @Provide
    Arbitrary<Double> validAIScores() {
        return Arbitraries.doubles().between(0.0, 100.0);
    }

    /**
     * Generator for valid final scores (0-100)
     */
    @Provide
    Arbitrary<Double> validFinalScores() {
        return Arbitraries.doubles().between(0.0, 100.0);
    }

    /**
     * Generator for valid feedback
     */
    @Provide
    Arbitrary<String> validFeedback() {
        return Arbitraries.of(
                "报告结构清晰，实验步骤描述详细，但结果分析部分可以更深入。",
                "实验目的理解准确，步骤完整，建议增加更多的数据分析和图表展示。",
                "整体完成度较高，实验过程记录详细，总结部分有独立思考。",
                "报告内容充实，但格式需要改进，建议使用更规范的学术写作风格。",
                "实验完成质量良好，分析深入，但需要补充更多的参考文献。"
        );
    }

    /**
     * Generator for valid reasons
     */
    @Provide
    Arbitrary<String> validReasons() {
        return Arbitraries.of(
                "教师复查评分",
                "AI评分偏低，根据实际情况调整",
                "补充评分，考虑学生的创新点",
                "修正评分标准理解偏差",
                "根据答辩表现调整分数"
        );
    }

    /**
     * Generator for valid score history list
     */
    @Provide
    Arbitrary<List<ScoreHistory>> validScoreHistoryList() {
        return Arbitraries.of(
                List.of(
                        ScoreHistory.createAIGradingRecord("sub-1", 75.0, "AI评价"),
                        ScoreHistory.createTeacherReviewRecord("sub-1", "teacher-1", "张老师", 75.0, 80.0, "AI评价", "教师评价", "复查调整")
                ),
                List.of(
                        ScoreHistory.createAIGradingRecord("sub-2", 85.0, "AI评价内容")
                ),
                List.of(
                        ScoreHistory.createAIGradingRecord("sub-3", 70.0, "AI评价"),
                        ScoreHistory.createScoreAdjustmentRecord("sub-3", "teacher-2", "李老师", 70.0, 75.0, "分数调整"),
                        ScoreHistory.createTeacherReviewRecord("sub-3", "teacher-2", "李老师", 75.0, 78.0, "调整后评价", "最终评价", "最终复查")
                )
        );
    }
}
