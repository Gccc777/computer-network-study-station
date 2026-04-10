package com.learning.platform.service;

import com.learning.platform.dto.CreateExperimentRequest;
import com.learning.platform.dto.ExperimentDto;
import com.learning.platform.entity.Chapter;
import com.learning.platform.entity.Course;
import com.learning.platform.entity.Experiment;
import com.learning.platform.entity.User;
import com.learning.platform.enums.DifficultyLevel;
import com.learning.platform.enums.ExperimentStatus;
import com.learning.platform.repository.*;
import com.learning.platform.repository.ScoreHistoryRepository;
import net.jqwik.api.*;
import net.jqwik.api.lifecycle.BeforeProperty;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 实验任务创建完整性属性测试
 * Feature: network-security-learning-platform, Property 11: 实验任务创建完整性
 * 验证: 需求 4.1
 */
class ExperimentTaskCreationPropertyTest {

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
     * 属性 11: 实验任务创建完整性
     * 对于任何教师创建的实验任务，系统应该提供完整的实验指导书和详细说明
     * 
     * Feature: network-security-learning-platform, Property 11: 实验任务创建完整性
     * **验证: 需求 4.1**
     */
    @Property(tries = 100)
    void experimentTaskCreationIntegrity(
            @ForAll("validExperimentTitles") String title,
            @ForAll("validDescriptions") String description,
            @ForAll("validInstructionContent") String instructionContent,
            @ForAll("validCourseIds") String courseId,
            @ForAll("validTeacherIds") String teacherId,
            @ForAll DifficultyLevel difficultyLevel,
            @ForAll("validEstimatedMinutes") Integer estimatedMinutes,
            @ForAll("validMaxScores") Integer maxScore,
            @ForAll("validGradingRubrics") String gradingRubric,
            @ForAll("validTemplateContent") String templateContent
    ) {
        // Given: Valid experiment creation request with instruction content
        CreateExperimentRequest request = CreateExperimentRequest.builder()
                .title(title)
                .description(description)
                .instructionContent(instructionContent)
                .courseId(courseId)
                .difficultyLevel(difficultyLevel)
                .estimatedMinutes(estimatedMinutes)
                .maxScore(maxScore)
                .gradingRubric(gradingRubric)
                .templateContent(templateContent)
                .aiGradingEnabled(true)
                .build();

        // Mock course exists
        Course mockCourse = Course.builder()
                .id(courseId)
                .title("Test Course")
                .build();
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(mockCourse));

        // Mock teacher exists
        User mockTeacher = new User();
        mockTeacher.setId(teacherId);
        mockTeacher.setUsername("teacher_" + teacherId.substring(0, Math.min(8, teacherId.length())));
        when(userRepository.findById(teacherId)).thenReturn(Optional.of(mockTeacher));

        // Mock experiment save
        when(experimentRepository.save(any(Experiment.class))).thenAnswer(invocation -> {
            Experiment exp = invocation.getArgument(0);
            exp.setId("exp-" + System.nanoTime());
            exp.setCreatedAt(LocalDateTime.now());
            exp.setUpdatedAt(LocalDateTime.now());
            return exp;
        });

        // Mock submission count
        when(submissionRepository.countByExperimentId(any())).thenReturn(0L);

        // When: Create experiment
        ExperimentDto result = experimentService.createExperiment(request, teacherId);

        // Then: Verify experiment task creation integrity
        // 1. Experiment should be created with non-null ID
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull().isNotEmpty();

        // 2. Title should match input exactly
        assertThat(result.getTitle()).isEqualTo(title);

        // 3. Description should match input exactly
        assertThat(result.getDescription()).isEqualTo(description);

        // 4. Instruction content (实验指导书) should be preserved completely
        assertThat(result.getInstructionContent()).isEqualTo(instructionContent);
        assertThat(result.getInstructionContent()).isNotNull();
        assertThat(result.getInstructionContent()).isNotEmpty();

        // 5. Course ID should match input
        assertThat(result.getCourseId()).isEqualTo(courseId);

        // 6. Teacher ID should match input
        assertThat(result.getTeacherId()).isEqualTo(teacherId);

        // 7. Difficulty level should match input
        assertThat(result.getDifficultyLevel()).isEqualTo(difficultyLevel);

        // 8. Estimated minutes should match input
        assertThat(result.getEstimatedMinutes()).isEqualTo(estimatedMinutes);

        // 9. Max score should match input
        assertThat(result.getMaxScore()).isEqualTo(maxScore);

        // 10. Grading rubric (评分标准) should be preserved
        assertThat(result.getGradingRubric()).isEqualTo(gradingRubric);

        // 11. Template content should be preserved
        assertThat(result.getTemplateContent()).isEqualTo(templateContent);

        // 12. Initial status should be DRAFT
        assertThat(result.getStatus()).isEqualTo(ExperimentStatus.DRAFT);

        // 13. AI grading should be enabled as requested
        assertThat(result.getAiGradingEnabled()).isTrue();

        // 14. Created timestamp should be set
        assertThat(result.getCreatedAt()).isNotNull();

        // Reset mocks for next iteration
        Mockito.reset(experimentRepository, courseRepository, userRepository, submissionRepository, chapterRepository);
    }

    /**
     * 属性 11b: 实验任务创建时章节关联完整性
     * 对于任何指定章节的实验任务，系统应该正确关联章节并保持完整性
     * 
     * Feature: network-security-learning-platform, Property 11: 实验任务创建完整性
     * **验证: 需求 4.1**
     */
    @Property(tries = 100)
    void experimentTaskCreationWithChapterIntegrity(
            @ForAll("validExperimentTitles") String title,
            @ForAll("validInstructionContent") String instructionContent,
            @ForAll("validCourseIds") String courseId,
            @ForAll("validChapterIds") String chapterId,
            @ForAll("validTeacherIds") String teacherId
    ) {
        // Given: Experiment creation request with chapter association
        CreateExperimentRequest request = CreateExperimentRequest.builder()
                .title(title)
                .instructionContent(instructionContent)
                .courseId(courseId)
                .chapterId(chapterId)
                .difficultyLevel(DifficultyLevel.INTERMEDIATE)
                .build();

        // Mock course exists
        Course mockCourse = Course.builder()
                .id(courseId)
                .title("Test Course")
                .build();
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(mockCourse));

        // Mock chapter exists
        Chapter mockChapter = Chapter.builder()
                .id(chapterId)
                .title("Test Chapter")
                .course(mockCourse)
                .build();
        when(chapterRepository.findById(chapterId)).thenReturn(Optional.of(mockChapter));

        // Mock teacher exists
        User mockTeacher = new User();
        mockTeacher.setId(teacherId);
        mockTeacher.setUsername("teacher");
        when(userRepository.findById(teacherId)).thenReturn(Optional.of(mockTeacher));

        // Mock experiment save
        when(experimentRepository.save(any(Experiment.class))).thenAnswer(invocation -> {
            Experiment exp = invocation.getArgument(0);
            exp.setId("exp-" + System.nanoTime());
            exp.setCreatedAt(LocalDateTime.now());
            exp.setUpdatedAt(LocalDateTime.now());
            return exp;
        });

        // Mock submission count
        when(submissionRepository.countByExperimentId(any())).thenReturn(0L);

        // When: Create experiment with chapter
        ExperimentDto result = experimentService.createExperiment(request, teacherId);

        // Then: Verify chapter association integrity
        assertThat(result).isNotNull();
        assertThat(result.getChapterId()).isEqualTo(chapterId);
        assertThat(result.getCourseId()).isEqualTo(courseId);
        assertThat(result.getInstructionContent()).isEqualTo(instructionContent);

        // Reset mocks for next iteration
        Mockito.reset(experimentRepository, courseRepository, chapterRepository, userRepository, submissionRepository);
    }

    // ==================== Generators ====================

    /**
     * Generator for valid experiment titles (1-255 characters)
     */
    @Provide
    Arbitrary<String> validExperimentTitles() {
        return Arbitraries.strings()
                .withCharRange('a', 'z')
                .withCharRange('A', 'Z')
                .withCharRange('0', '9')
                .withChars(' ', '-', '_')
                .ofMinLength(5)
                .ofMaxLength(100)
                .filter(s -> s.trim().length() >= 5);
    }

    /**
     * Generator for valid descriptions
     */
    @Provide
    Arbitrary<String> validDescriptions() {
        return Arbitraries.strings()
                .withCharRange('a', 'z')
                .withCharRange('A', 'Z')
                .withCharRange('0', '9')
                .withChars(' ', '.', ',')
                .ofMinLength(10)
                .ofMaxLength(500);
    }

    /**
     * Generator for valid instruction content (实验指导书)
     * This is the key field for requirement 4.1
     */
    @Provide
    Arbitrary<String> validInstructionContent() {
        return Arbitraries.of(
                "## Experiment Purpose\nThis experiment aims to help students understand network security basics.\n\n## Steps\n1. Configure environment\n2. Execute security test\n3. Analyze results",
                "# Lab Guide\n\n## Background\nNetwork security is an important branch of computer science.\n\n## Requirements\nComplete the following tasks and submit report.",
                "Experiment: TCP/IP Protocol Analysis\n\nObjectives:\n- Understand TCP three-way handshake\n- Analyze packet structure\n\nSteps:\n1. Start Wireshark\n2. Capture network traffic",
                "## Cryptography Lab\n\n### Purpose\nMaster symmetric encryption algorithm principles and applications.\n\n### Content\n1. AES encryption implementation\n2. Key management\n3. Security analysis",
                "# Firewall Configuration Lab\n\n## Environment\n- OS: Linux\n- Tool: iptables\n\n## Steps\nConfigure firewall rules in detail..."
        );
    }

    /**
     * Generator for valid course IDs (UUID format)
     */
    @Provide
    Arbitrary<String> validCourseIds() {
        return Arbitraries.strings()
                .withCharRange('a', 'f')
                .withCharRange('0', '9')
                .ofLength(32)
                .map(s -> s.substring(0, 8) + "-" + s.substring(8, 12) + "-" + 
                         s.substring(12, 16) + "-" + s.substring(16, 20) + "-" + s.substring(20));
    }

    /**
     * Generator for valid chapter IDs (UUID format)
     */
    @Provide
    Arbitrary<String> validChapterIds() {
        return Arbitraries.strings()
                .withCharRange('a', 'f')
                .withCharRange('0', '9')
                .ofLength(32)
                .map(s -> "ch-" + s.substring(0, 8) + "-" + s.substring(8, 12));
    }

    /**
     * Generator for valid teacher IDs (UUID format)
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
     * Generator for valid estimated minutes (15-480 minutes)
     */
    @Provide
    Arbitrary<Integer> validEstimatedMinutes() {
        return Arbitraries.integers().between(15, 480);
    }

    /**
     * Generator for valid max scores (10-100)
     */
    @Provide
    Arbitrary<Integer> validMaxScores() {
        return Arbitraries.integers().between(10, 100);
    }

    /**
     * Generator for valid grading rubrics (JSON format)
     */
    @Provide
    Arbitrary<String> validGradingRubrics() {
        return Arbitraries.of(
                "{\"purpose\": 20, \"procedure\": 30, \"analysis\": 30, \"conclusion\": 20}",
                "{\"understanding\": 25, \"implementation\": 35, \"documentation\": 25, \"creativity\": 15}",
                "{\"theory\": 30, \"practice\": 40, \"report\": 30}",
                "{\"design\": 25, \"coding\": 35, \"testing\": 20, \"presentation\": 20}"
        );
    }

    /**
     * Generator for valid template content
     */
    @Provide
    Arbitrary<String> validTemplateContent() {
        return Arbitraries.of(
                "# Lab Report Template\n\n## Student Info\nName:\nID:\n\n## Purpose\n\n## Steps\n\n## Results\n\n## Summary",
                "## Report Template\n\n1. Background\n2. Process\n3. Analysis\n4. Conclusion",
                "# Lab Report\n\n## Overview\n\n## Process\n\n## Results\n\n## Reflection"
        );
    }
}
