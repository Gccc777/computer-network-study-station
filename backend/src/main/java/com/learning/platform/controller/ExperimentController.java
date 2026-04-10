package com.learning.platform.controller;

import com.learning.platform.common.ApiResponse;
import com.learning.platform.dto.*;
import com.learning.platform.entity.User;
import com.learning.platform.exception.BusinessException;
import com.learning.platform.service.ExperimentService;
import com.learning.platform.service.FileStorageService;
import com.learning.platform.service.ai.AIAssessmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 实验管理控制器
 */
@RestController
@RequestMapping("/experiments")
@RequiredArgsConstructor
@Slf4j
public class ExperimentController {

    private final ExperimentService experimentService;
    private final FileStorageService fileStorageService;
    private final AIAssessmentService aiAssessmentService;

    // ==================== 实验管理接口 ====================

    /**
     * 创建实验(教师)
     */
    @PostMapping
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<ExperimentDto> createExperiment(
            @Valid @RequestBody CreateExperimentRequest request,
            @AuthenticationPrincipal User user) {
        log.info("创建实验: {}, 教师: {}", request.getTitle(), user.getId());
        ExperimentDto experiment = experimentService.createExperiment(request, user.getId());
        return ApiResponse.success(experiment, "实验创建成功");
    }

    /**
     * 更新实验(教师)
     */
    @PutMapping("/{experimentId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<ExperimentDto> updateExperiment(
            @PathVariable String experimentId,
            @Valid @RequestBody UpdateExperimentRequest request,
            @AuthenticationPrincipal User user) {
        log.info("更新实验: {}, 教师: {}", experimentId, user.getId());
        ExperimentDto experiment = experimentService.updateExperiment(experimentId, request, user.getId());
        return ApiResponse.success(experiment, "实验更新成功");
    }

    /**
     * 发布实验(教师)
     */
    @PostMapping("/{experimentId}/publish")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<ExperimentDto> publishExperiment(
            @PathVariable String experimentId,
            @AuthenticationPrincipal User user) {
        log.info("发布实验: {}, 教师: {}", experimentId, user.getId());
        ExperimentDto experiment = experimentService.publishExperiment(experimentId, user.getId());
        return ApiResponse.success(experiment, "实验发布成功");
    }

    /**
     * 获取实验详情
     */
    @GetMapping("/{experimentId}")
    public ApiResponse<ExperimentDto> getExperiment(@PathVariable String experimentId) {
        ExperimentDto experiment = experimentService.getExperiment(experimentId);
        return ApiResponse.success(experiment);
    }

    /**
     * 获取所有已发布的实验
     */
    @GetMapping
    public ApiResponse<List<ExperimentDto>> getAllPublishedExperiments() {
        List<ExperimentDto> experiments = experimentService.getAllPublishedExperiments();
        return ApiResponse.success(experiments);
    }

    /**
     * 获取课程下的实验列表
     */
    @GetMapping("/course/{courseId}")
    public ApiResponse<List<ExperimentDto>> getExperimentsByCourse(@PathVariable String courseId) {
        List<ExperimentDto> experiments = experimentService.getExperimentsByCourse(courseId);
        return ApiResponse.success(experiments);
    }

    /**
     * 获取课程下已发布的实验列表(学生用)
     */
    @GetMapping("/course/{courseId}/published")
    public ApiResponse<List<ExperimentDto>> getPublishedExperimentsByCourse(@PathVariable String courseId) {
        List<ExperimentDto> experiments = experimentService.getPublishedExperimentsByCourse(courseId);
        return ApiResponse.success(experiments);
    }

    /**
     * 获取教师创建的实验列表
     */
    @GetMapping("/teacher")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<Page<ExperimentDto>> getTeacherExperiments(
            @AuthenticationPrincipal User user,
            Pageable pageable) {
        Page<ExperimentDto> experiments = experimentService.getExperimentsByTeacher(user.getId(), pageable);
        return ApiResponse.success(experiments);
    }

    /**
     * 删除实验(教师)
     */
    @DeleteMapping("/{experimentId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<Void> deleteExperiment(
            @PathVariable String experimentId,
            @AuthenticationPrincipal User user) {
        log.info("删除实验: {}, 教师: {}", experimentId, user.getId());
        experimentService.deleteExperiment(experimentId, user.getId());
        return ApiResponse.success(null, "实验删除成功");
    }

    // ==================== 实验模板接口 ====================

    /**
     * 从现有实验创建模板
     */
    @GetMapping("/{experimentId}/template")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<ExperimentTemplateDto> getExperimentAsTemplate(
            @PathVariable String experimentId,
            @AuthenticationPrincipal User user) {
        ExperimentTemplateDto template = experimentService.createTemplateFromExperiment(experimentId, user.getId());
        return ApiResponse.success(template);
    }

    /**
     * 从模板创建实验
     */
    @PostMapping("/from-template/{templateId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<ExperimentDto> createFromTemplate(
            @PathVariable String templateId,
            @Valid @RequestBody CreateExperimentRequest request,
            @AuthenticationPrincipal User user) {
        log.info("从模板创建实验: 模板{}, 教师: {}", templateId, user.getId());
        ExperimentDto experiment = experimentService.createExperimentFromTemplate(templateId, request, user.getId());
        return ApiResponse.success(experiment, "实验创建成功");
    }

    /**
     * 复制实验
     */
    @PostMapping("/{experimentId}/copy")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<ExperimentDto> copyExperiment(
            @PathVariable String experimentId,
            @RequestParam String courseId,
            @AuthenticationPrincipal User user) {
        log.info("复制实验: {}, 目标课程: {}, 教师: {}", experimentId, courseId, user.getId());
        ExperimentDto experiment = experimentService.copyExperiment(experimentId, courseId, user.getId());
        return ApiResponse.success(experiment, "实验复制成功");
    }

    /**
     * 更新实验指导书
     */
    @PutMapping("/{experimentId}/instruction")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<ExperimentDto> updateInstruction(
            @PathVariable String experimentId,
            @RequestBody String instructionContent,
            @AuthenticationPrincipal User user) {
        log.info("更新实验指导书: {}, 教师: {}", experimentId, user.getId());
        ExperimentDto experiment = experimentService.updateInstructionContent(experimentId, instructionContent, user.getId());
        return ApiResponse.success(experiment, "指导书更新成功");
    }

    /**
     * 更新评分标准
     */
    @PutMapping("/{experimentId}/rubric")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<ExperimentDto> updateRubric(
            @PathVariable String experimentId,
            @RequestBody String gradingRubric,
            @AuthenticationPrincipal User user) {
        log.info("更新评分标准: {}, 教师: {}", experimentId, user.getId());
        ExperimentDto experiment = experimentService.updateGradingRubric(experimentId, gradingRubric, user.getId());
        return ApiResponse.success(experiment, "评分标准更新成功");
    }

    /**
     * 搜索实验
     */
    @GetMapping("/search")
    public ApiResponse<Page<ExperimentDto>> searchExperiments(
            @RequestParam String keyword,
            Pageable pageable) {
        Page<ExperimentDto> experiments = experimentService.searchExperiments(keyword, pageable);
        return ApiResponse.success(experiments);
    }

    // ==================== 实验报告提交接口 ====================

    /**
     * 保存或提交实验报告(学生)
     */
    @PostMapping("/submissions")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ApiResponse<ExperimentSubmissionDto> submitReport(
            @Valid @RequestBody SubmitExperimentReportRequest request,
            @AuthenticationPrincipal User user) {
        log.info("提交实验报告: 实验{}, 学生: {}, 是否草稿: {}", 
                request.getExperimentId(), user.getId(), request.getIsDraft());
        ExperimentSubmissionDto submission = experimentService.saveOrSubmitReport(request, user.getId());
        
        log.info("提交保存完成: submissionId={}, status={}, shouldTriggerAI={}", 
                submission.getId(), submission.getStatus(), submission.getShouldTriggerAIAssessment());
        
        // 如果需要触发AI评测，异步执行
        boolean aiServiceAvailable = aiAssessmentService.isAIServiceAvailable();
        log.info("AI服务可用性检查: {}", aiServiceAvailable);
        
        if (Boolean.TRUE.equals(submission.getShouldTriggerAIAssessment()) && aiServiceAvailable) {
            log.info("=== 触发AI评测 ===");
            log.info("submissionId: {}", submission.getId());
            log.info("AI服务名称: {}", aiAssessmentService.getAIServiceName());
            aiAssessmentService.triggerAutoAssessment(submission.getId());
        } else {
            log.warn("未触发AI评测 - shouldTrigger: {}, aiAvailable: {}", 
                    submission.getShouldTriggerAIAssessment(), aiServiceAvailable);
        }
        
        return ApiResponse.success(submission, submission.getStatus().name().equals("DRAFT") ? "草稿已保存" : "报告已提交");
    }

    /**
     * 上传附件(学生)
     */
    @PostMapping("/submissions/{submissionId}/attachments")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ApiResponse<SubmissionAttachmentDto> uploadAttachment(
            @PathVariable String submissionId,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal User user) {
        log.info("上传附件: 提交{}, 学生: {}", submissionId, user.getId());
        SubmissionAttachmentDto attachment = experimentService.uploadAttachment(submissionId, file, user.getId());
        return ApiResponse.success(attachment, "附件上传成功");
    }

    /**
     * 删除附件(学生)
     */
    @DeleteMapping("/attachments/{attachmentId}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ApiResponse<Void> deleteAttachment(
            @PathVariable String attachmentId,
            @AuthenticationPrincipal User user) {
        log.info("删除附件: {}, 学生: {}", attachmentId, user.getId());
        experimentService.deleteAttachment(attachmentId, user.getId());
        return ApiResponse.success(null, "附件删除成功");
    }

    /**
     * 下载附件
     */
    @GetMapping("/attachments/{attachmentId}/download")
    public ResponseEntity<Resource> downloadAttachment(@PathVariable String attachmentId) {
        // 这里需要从数据库获取附件信息，简化处理
        // 实际应该通过service获取附件路径
        Resource resource = fileStorageService.loadFileAsResource("submissions/" + attachmentId);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    /**
     * 获取学生在某实验的提交
     */
    @GetMapping("/{experimentId}/my-submission")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ApiResponse<ExperimentSubmissionDto> getMySubmission(
            @PathVariable String experimentId,
            @AuthenticationPrincipal User user) {
        ExperimentSubmissionDto submission = experimentService.getStudentSubmission(experimentId, user.getId());
        return ApiResponse.success(submission);
    }

    /**
     * 获取学生的所有提交
     */
    @GetMapping("/my-submissions")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ApiResponse<List<ExperimentSubmissionDto>> getMySubmissions(@AuthenticationPrincipal User user) {
        List<ExperimentSubmissionDto> submissions = experimentService.getStudentSubmissions(user.getId());
        return ApiResponse.success(submissions);
    }

    /**
     * 获取实验的所有提交(教师用)
     */
    @GetMapping("/{experimentId}/submissions")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<Page<ExperimentSubmissionDto>> getExperimentSubmissions(
            @PathVariable String experimentId,
            Pageable pageable) {
        Page<ExperimentSubmissionDto> submissions = experimentService.getExperimentSubmissions(experimentId, pageable);
        return ApiResponse.success(submissions);
    }

    /**
     * 获取单个提交详情
     */
    @GetMapping("/submissions/{submissionId}")
    public ApiResponse<ExperimentSubmissionDto> getSubmissionDetail(
            @PathVariable String submissionId,
            @AuthenticationPrincipal User user) {
        log.info("获取提交详情: {}, 用户: {}", submissionId, user.getId());
        ExperimentSubmissionDto submission = experimentService.getSubmissionDetail(submissionId, user.getId());
        return ApiResponse.success(submission);
    }

    /**
     * 教师复查评分
     */
    @PostMapping("/submissions/{submissionId}/review")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<ExperimentSubmissionDto> reviewSubmission(
            @PathVariable String submissionId,
            @Valid @RequestBody TeacherReviewRequest request,
            @AuthenticationPrincipal User user) {
        log.info("教师评阅: 提交{}, 教师: {}", submissionId, user.getId());
        ExperimentSubmissionDto submission = experimentService.reviewSubmission(submissionId, request, user.getId());
        return ApiResponse.success(submission, "评阅完成");
    }

    /**
     * 调整分数
     */
    @PostMapping("/submissions/{submissionId}/adjust-score")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<ExperimentSubmissionDto> adjustScore(
            @PathVariable String submissionId,
            @Valid @RequestBody ScoreAdjustmentRequest request,
            @AuthenticationPrincipal User user) {
        log.info("调整分数: 提交{}, 教师: {}", submissionId, user.getId());
        ExperimentSubmissionDto submission = experimentService.adjustScore(submissionId, request, user.getId());
        return ApiResponse.success(submission, "分数调整成功");
    }

    /**
     * 获取评分历史
     */
    @GetMapping("/submissions/{submissionId}/score-history")
    public ApiResponse<List<ScoreHistoryDto>> getScoreHistory(
            @PathVariable String submissionId,
            @AuthenticationPrincipal User user) {
        List<ScoreHistoryDto> history = experimentService.getScoreHistory(submissionId, user.getId());
        return ApiResponse.success(history);
    }

    // ==================== 版本管理接口 ====================

    /**
     * 获取提交的版本历史
     */
    @GetMapping("/submissions/{submissionId}/versions")
    public ApiResponse<List<SubmissionVersionDto>> getSubmissionVersions(
            @PathVariable String submissionId,
            @AuthenticationPrincipal User user) {
        List<SubmissionVersionDto> versions = experimentService.getSubmissionVersions(submissionId, user.getId());
        return ApiResponse.success(versions);
    }

    /**
     * 恢复到指定版本
     */
    @PostMapping("/submissions/{submissionId}/versions/{version}/restore")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ApiResponse<ExperimentSubmissionDto> restoreVersion(
            @PathVariable String submissionId,
            @PathVariable Integer version,
            @AuthenticationPrincipal User user) {
        log.info("恢复版本: 提交{}, 版本{}, 学生: {}", submissionId, version, user.getId());
        ExperimentSubmissionDto submission = experimentService.restoreVersion(submissionId, version, user.getId());
        return ApiResponse.success(submission, "版本已恢复");
    }

    // ==================== 文件上传接口 ====================

    /**
     * 上传实验指导书附件(教师)
     */
    @PostMapping("/{experimentId}/instruction-attachment")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<String> uploadInstructionAttachment(
            @PathVariable String experimentId,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal User user) {
        log.info("上传实验指导书: 实验{}, 教师: {}", experimentId, user.getId());
        String filePath = fileStorageService.storeFile(file, "experiments/" + experimentId);
        
        // 更新实验的指导书附件路径
        UpdateExperimentRequest updateRequest = new UpdateExperimentRequest();
        updateRequest.setInstructionAttachment(filePath);
        experimentService.updateExperiment(experimentId, updateRequest, user.getId());
        
        return ApiResponse.success(filePath, "指导书上传成功");
    }

    /**
     * 下载实验指导书附件
     */
    @GetMapping("/instructions/{filename:.+}")
    public ResponseEntity<Resource> downloadInstructionFile(@PathVariable String filename) {
        log.info("下载实验指导书: {}", filename);
        Resource resource = fileStorageService.loadFileAsResource("experiments/instructions/" + filename);
        
        String contentType = "application/pdf";
        try {
            if (filename.toLowerCase().endsWith(".pdf")) {
                contentType = "application/pdf";
            } else if (filename.toLowerCase().endsWith(".doc")) {
                contentType = "application/msword";
            } else if (filename.toLowerCase().endsWith(".docx")) {
                contentType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            }
        } catch (Exception e) {
            log.warn("无法确定文件类型: {}", filename);
        }
        
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    /**
     * 获取提交分析结果
     */
    @GetMapping("/submissions/{submissionId}/analysis")
    public ApiResponse<SubmissionAnalysisDto> getSubmissionAnalysis(
            @PathVariable String submissionId,
            @AuthenticationPrincipal User user) {
        if (user == null) {
            log.error("用户未登录，无法获取分析结果");
            throw new BusinessException("请先登录");
        }
        log.info("获取提交分析: {}, 用户: {}", submissionId, user.getId());
        SubmissionAnalysisDto analysis = experimentService.getSubmissionAnalysis(submissionId, user.getId());
        return ApiResponse.success(analysis);
    }
}
