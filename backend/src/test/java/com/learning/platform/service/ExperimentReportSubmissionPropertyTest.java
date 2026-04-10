package com.learning.platform.service;

import com.learning.platform.dto.*;
import com.learning.platform.entity.*;
import com.learning.platform.enums.DifficultyLevel;
import com.learning.platform.enums.ExperimentStatus;
import com.learning.platform.enums.SubmissionStatus;
import com.learning.platform.repository.*;
import com.learning.platform.repository.ScoreHistoryRepository;
import net.jqwik.api.*;
import net.jqwik.api.lifecycle.BeforeProperty;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 实验报告提交支持属性测试
 * Feature: network-security-learning-platform, Property 12: 实验报告提交支持
 * 验证: 需求 4.2
 * 
 * 属性 12: 实验报告提交支持
 * 对于任何学生完成的实验，系统应该支持富文本格式的实验报告提交
 */
class ExperimentReportSubmissionPropertyTest {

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
     * 属性 12: 实验报告提交支持 - 富文本内容保存完整性
     * 对于任何学生完成的实验，系统应该支持富文本格式的实验报告提交
     * 
     * Feature: network-security-learning-platform, Property 12: 实验报告提交支持
     * **验证: 需求 4.2**
     */
    @Property(tries = 100)
    void experimentReportSubmissionSupportsRichText(
            @ForAll("validExperimentIds") String experimentId,
            @ForAll("validStudentIds") String studentId,
            @ForAll("validRichTextContent") String reportContent
    ) {
        // Given: A published experiment and a student with rich text report content
        Experiment mockExperiment = createMockExperiment(experimentId);
        mockExperiment.setStatus(ExperimentStatus.PUBLISHED);
        mockExperiment.setDeadline(LocalDateTime.now().plusDays(7)); // Future deadline
        
        when(experimentRepository.findById(experimentId)).thenReturn(Optional.of(mockExperiment));
        when(submissionRepository.findByExperimentIdAndStudentId(experimentId, studentId))
                .thenReturn(Optional.empty()); // New submission
        
        // Mock student exists
        User mockStudent = new User();
        mockStudent.setId(studentId);
        mockStudent.setUsername("student_" + studentId.substring(0, Math.min(8, studentId.length())));
        when(userRepository.findById(studentId)).thenReturn(Optional.of(mockStudent));
        
        // Mock submission save
        when(submissionRepository.save(any(ExperimentSubmission.class))).thenAnswer(invocation -> {
            ExperimentSubmission sub = invocation.getArgument(0);
            sub.setId("sub-" + System.nanoTime());
            sub.setCreatedAt(LocalDateTime.now());
            sub.setUpdatedAt(LocalDateTime.now());
            return sub;
        });
        
        // Mock attachments
        when(attachmentRepository.findBySubmissionId(any())).thenReturn(new ArrayList<>());

        // Create submission request with rich text content
        SubmitExperimentReportRequest request = SubmitExperimentReportRequest.builder()
                .experimentId(experimentId)
                .reportContent(reportContent)
                .isDraft(false) // Submit, not draft
                .build();

        // When: Submit the experiment report
        ExperimentSubmissionDto result = experimentService.saveOrSubmitReport(request, studentId);

        // Then: Verify rich text content is preserved completely
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull().isNotEmpty();
        
        // 1. Report content should be preserved exactly as submitted (rich text support)
        assertThat(result.getReportContent()).isEqualTo(reportContent);
        
        // 2. Experiment ID should match
        assertThat(result.getExperimentId()).isEqualTo(experimentId);
        
        // 3. Student ID should match
        assertThat(result.getStudentId()).isEqualTo(studentId);
        
        // 4. Status should be SUBMITTED (not draft)
        assertThat(result.getStatus()).isEqualTo(SubmissionStatus.SUBMITTED);
        
        // 5. Submitted timestamp should be set
        assertThat(result.getSubmittedAt()).isNotNull();
        
        // 6. Version should be 1 for new submission
        assertThat(result.getVersion()).isEqualTo(1);
        
        // 7. Created timestamp should be set
        assertThat(result.getCreatedAt()).isNotNull();

        // Reset mocks for next iteration
        Mockito.reset(experimentRepository, submissionRepository, userRepository, attachmentRepository);
    }

    /**
     * 属性 12b: 实验报告草稿保存支持
     * 对于任何学生的实验报告，系统应该支持草稿保存功能
     * 
     * Feature: network-security-learning-platform, Property 12: 实验报告提交支持
     * **验证: 需求 4.2**
     */
    @Property(tries = 100)
    void experimentReportSupportsDraftSaving(
            @ForAll("validExperimentIds") String experimentId,
            @ForAll("validStudentIds") String studentId,
            @ForAll("validRichTextContent") String reportContent
    ) {
        // Given: A published experiment and a student saving draft
        Experiment mockExperiment = createMockExperiment(experimentId);
        mockExperiment.setStatus(ExperimentStatus.PUBLISHED);
        mockExperiment.setDeadline(LocalDateTime.now().plusDays(7));
        
        when(experimentRepository.findById(experimentId)).thenReturn(Optional.of(mockExperiment));
        when(submissionRepository.findByExperimentIdAndStudentId(experimentId, studentId))
                .thenReturn(Optional.empty());
        
        User mockStudent = new User();
        mockStudent.setId(studentId);
        mockStudent.setUsername("student");
        when(userRepository.findById(studentId)).thenReturn(Optional.of(mockStudent));
        
        when(submissionRepository.save(any(ExperimentSubmission.class))).thenAnswer(invocation -> {
            ExperimentSubmission sub = invocation.getArgument(0);
            sub.setId("sub-" + System.nanoTime());
            sub.setCreatedAt(LocalDateTime.now());
            sub.setUpdatedAt(LocalDateTime.now());
            return sub;
        });
        
        when(attachmentRepository.findBySubmissionId(any())).thenReturn(new ArrayList<>());

        // Create draft submission request
        SubmitExperimentReportRequest request = SubmitExperimentReportRequest.builder()
                .experimentId(experimentId)
                .reportContent(reportContent)
                .isDraft(true) // Save as draft
                .build();

        // When: Save as draft
        ExperimentSubmissionDto result = experimentService.saveOrSubmitReport(request, studentId);

        // Then: Verify draft is saved correctly
        assertThat(result).isNotNull();
        assertThat(result.getReportContent()).isEqualTo(reportContent);
        assertThat(result.getStatus()).isEqualTo(SubmissionStatus.DRAFT);
        assertThat(result.getSubmittedAt()).isNull(); // Draft should not have submitted timestamp

        // Reset mocks
        Mockito.reset(experimentRepository, submissionRepository, userRepository, attachmentRepository);
    }

    /**
     * 属性 12c: 实验报告版本更新支持
     * 对于任何已存在的实验报告提交，系统应该支持更新并增加版本号
     * 
     * Feature: network-security-learning-platform, Property 12: 实验报告提交支持
     * **验证: 需求 4.2**
     */
    @Property(tries = 100)
    void experimentReportSupportsVersionUpdate(
            @ForAll("validExperimentIds") String experimentId,
            @ForAll("validStudentIds") String studentId,
            @ForAll("validRichTextContent") String originalContent,
            @ForAll("validRichTextContent") String updatedContent
    ) {
        // Skip if contents are the same (no version update needed)
        Assume.that(!originalContent.equals(updatedContent));
        
        // Given: An existing submission that can be updated
        Experiment mockExperiment = createMockExperiment(experimentId);
        mockExperiment.setStatus(ExperimentStatus.PUBLISHED);
        mockExperiment.setDeadline(LocalDateTime.now().plusDays(7));
        
        ExperimentSubmission existingSubmission = ExperimentSubmission.builder()
                .id("existing-sub-123")
                .experiment(mockExperiment)
                .studentId(studentId)
                .reportContent(originalContent)
                .status(SubmissionStatus.DRAFT) // Can be updated
                .version(1)
                .createdAt(LocalDateTime.now().minusDays(1))
                .updatedAt(LocalDateTime.now().minusDays(1))
                .build();
        
        when(experimentRepository.findById(experimentId)).thenReturn(Optional.of(mockExperiment));
        when(submissionRepository.findByExperimentIdAndStudentId(experimentId, studentId))
                .thenReturn(Optional.of(existingSubmission));
        
        User mockStudent = new User();
        mockStudent.setId(studentId);
        mockStudent.setUsername("student");
        when(userRepository.findById(studentId)).thenReturn(Optional.of(mockStudent));
        
        // Mock version save
        when(versionRepository.save(any(SubmissionVersion.class))).thenAnswer(invocation -> {
            SubmissionVersion ver = invocation.getArgument(0);
            ver.setId("ver-" + System.nanoTime());
            ver.setCreatedAt(LocalDateTime.now());
            return ver;
        });
        
        when(submissionRepository.save(any(ExperimentSubmission.class))).thenAnswer(invocation -> {
            ExperimentSubmission sub = invocation.getArgument(0);
            sub.setUpdatedAt(LocalDateTime.now());
            return sub;
        });
        
        when(attachmentRepository.findBySubmissionId(any())).thenReturn(new ArrayList<>());

        // Create update request
        SubmitExperimentReportRequest request = SubmitExperimentReportRequest.builder()
                .experimentId(experimentId)
                .reportContent(updatedContent)
                .isDraft(false)
                .build();

        // When: Update the submission
        ExperimentSubmissionDto result = experimentService.saveOrSubmitReport(request, studentId);

        // Then: Verify version is incremented and content is updated
        assertThat(result).isNotNull();
        assertThat(result.getReportContent()).isEqualTo(updatedContent);
        assertThat(result.getVersion()).isEqualTo(2); // Version should be incremented
        assertThat(result.getStatus()).isEqualTo(SubmissionStatus.SUBMITTED);
        
        // Verify version history was saved
        verify(versionRepository).save(any(SubmissionVersion.class));

        // Reset mocks
        Mockito.reset(experimentRepository, submissionRepository, userRepository, 
                      attachmentRepository, versionRepository);
    }

    // ==================== Helper Methods ====================

    private Experiment createMockExperiment(String experimentId) {
        return Experiment.builder()
                .id(experimentId)
                .title("Test Experiment")
                .description("Test Description")
                .instructionContent("Test Instructions")
                .courseId("course-123")
                .teacherId("teacher-123")
                .difficultyLevel(DifficultyLevel.INTERMEDIATE)
                .status(ExperimentStatus.PUBLISHED)
                .maxScore(100)
                .aiGradingEnabled(true)
                .build();
    }

    // ==================== Generators ====================

    /**
     * Generator for valid experiment IDs (UUID format)
     */
    @Provide
    Arbitrary<String> validExperimentIds() {
        return Arbitraries.strings()
                .withCharRange('a', 'f')
                .withCharRange('0', '9')
                .ofLength(32)
                .map(s -> s.substring(0, 8) + "-" + s.substring(8, 12) + "-" + 
                         s.substring(12, 16) + "-" + s.substring(16, 20) + "-" + s.substring(20));
    }

    /**
     * Generator for valid student IDs (UUID format)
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
     * Generator for valid rich text content (HTML/Markdown format)
     * This tests the rich text support requirement (需求 4.2)
     */
    @Provide
    Arbitrary<String> validRichTextContent() {
        return Arbitraries.of(
                // HTML formatted content
                "<h1>实验报告</h1><h2>1. 实验目的</h2><p>本实验旨在理解网络安全基础知识。</p><h2>2. 实验步骤</h2><ol><li>配置环境</li><li>执行测试</li><li>分析结果</li></ol>",
                
                // Markdown formatted content
                "# 实验报告\n\n## 1. 实验目的\n\n本实验旨在掌握TCP/IP协议分析技术。\n\n## 2. 实验步骤\n\n1. 启动Wireshark\n2. 捕获网络流量\n3. 分析数据包\n\n## 3. 实验结果\n\n通过分析，我们发现...",
                
                // Mixed content with code blocks
                "# 密码学实验报告\n\n## 实验目的\n掌握AES加密算法的原理和应用。\n\n## 代码实现\n```java\npublic class AESEncryption {\n    public byte[] encrypt(byte[] data, SecretKey key) {\n        // 加密实现\n    }\n}\n```\n\n## 结论\n实验成功完成。",
                
                // Content with tables (HTML)
                "<h1>防火墙配置实验</h1><p>实验环境配置如下：</p><table><tr><th>项目</th><th>配置</th></tr><tr><td>操作系统</td><td>Linux</td></tr><tr><td>工具</td><td>iptables</td></tr></table><p>实验步骤详见下文...</p>",
                
                // Content with images reference
                "# 网络拓扑分析\n\n## 网络结构\n![网络拓扑图](topology.png)\n\n## 分析结果\n根据上图所示的网络拓扑结构，我们可以看出...\n\n## 安全建议\n1. 增加防火墙\n2. 配置入侵检测系统",
                
                // Long form content with multiple sections
                "<article><h1>信息安全综合实验报告</h1><section><h2>摘要</h2><p>本报告详细记录了信息安全综合实验的全过程。</p></section><section><h2>背景</h2><p>随着网络技术的发展，信息安全变得越来越重要。</p></section><section><h2>方法</h2><p>我们采用了多种安全测试方法...</p></section><section><h2>结果</h2><p>实验结果表明...</p></section><section><h2>结论</h2><p>通过本次实验，我们深入理解了信息安全的重要性。</p></section></article>",
                
                // Content with special characters and formulas
                "# 密码学数学基础\n\n## RSA算法原理\n\n选择两个大素数 p 和 q，计算 n = p × q\n\n欧拉函数: φ(n) = (p-1)(q-1)\n\n公钥: (e, n)，其中 gcd(e, φ(n)) = 1\n\n私钥: d，满足 e × d ≡ 1 (mod φ(n))\n\n## 加密过程\n\nC = M^e mod n\n\n## 解密过程\n\nM = C^d mod n"
        );
    }
}
