package com.learning.platform.service.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learning.platform.dto.ai.AIAssessmentRequest;
import com.learning.platform.dto.ai.AIAssessmentResult;
import com.learning.platform.entity.AIAssessmentHistory;
import com.learning.platform.entity.Experiment;
import com.learning.platform.entity.ExperimentSubmission;
import com.learning.platform.enums.SubmissionStatus;
import com.learning.platform.exception.BusinessException;
import com.learning.platform.repository.AIAssessmentHistoryRepository;
import com.learning.platform.repository.ExperimentSubmissionRepository;
import com.learning.platform.service.FileStorageService;
import com.learning.platform.service.PdfTextExtractorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

/**
 * AI评测服务 (AI Assessment Service)
 * 
 * 该服务负责协调整个AI评测流程，是智能评测系统的核心组件。
 * 包括评测请求构建、AI服务调用、结果解析和存储等功能。
 * 
 * This service coordinates the entire AI assessment process and is the core
 * component of the intelligent assessment system. Includes assessment request
 * building, AI service invocation, result parsing and storage.
 * 
 * 主要功能 (Main Features):
 * - 异步/同步评测实验报告
 * - 自动触发评测流程
 * - 评测结果存储和历史记录
 * - 重新评测支持
 * 
 * 验证需求 (Validates Requirements):
 * - 需求 4.3: WHEN 学生提交实验报告 THEN THE Platform SHALL 调用AI大模型进行自动评分
 * - 需求 4.4: WHEN AI完成评分 THEN THE Platform SHALL 生成详细的改进建议和薄弱点分析
 * - 需求 5.1: WHEN 系统接收学生作业 THEN THE Platform SHALL 使用AI大模型进行语义理解
 * - 需求 5.2: WHEN AI分析完成 THEN THE Platform SHALL 根据预设评分标准给出分数
 * - 需求 5.3: WHEN 生成评分结果 THEN THE Platform SHALL 提供详细的评价依据和改进建议
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AIAssessmentService {

    /** AI服务接口 (AI service interface for model invocation) */
    private final AIService aiService;
    
    /** 实验提交数据访问层 (Experiment submission repository) */
    private final ExperimentSubmissionRepository submissionRepository;
    
    /** AI评测历史数据访问层 (AI assessment history repository) */
    private final AIAssessmentHistoryRepository assessmentHistoryRepository;
    
    /** JSON对象映射器 (JSON object mapper for serialization) */
    private final ObjectMapper objectMapper;
    
    /** PDF文本提取服务 (PDF text extractor service) */
    private final PdfTextExtractorService pdfTextExtractorService;
    
    /** 文件存储服务 (File storage service) */
    private final FileStorageService fileStorageService;

    /**
     * 异步评测实验报告 (Assess Submission Asynchronously)
     * 
     * 在后台线程中执行评测，不阻塞主线程。
     * 适用于用户提交后立即返回响应的场景。
     * 
     * Executes assessment in background thread without blocking main thread.
     * Suitable for scenarios where immediate response is needed after submission.
     * 
     * @param submissionId 提交ID (Submission ID)
     * @return 评测结果的Future对象 (Future object containing assessment result)
     */
    @Async
    public CompletableFuture<AIAssessmentResult> assessSubmissionAsync(String submissionId) {
        return CompletableFuture.supplyAsync(() -> assessSubmission(submissionId));
    }

    /**
     * 同步评测实验报告 (Assess Submission Synchronously)
     * 
     * 执行完整的AI评测流程：
     * 1. 验证提交状态
     * 2. 构建评测请求
     * 3. 调用AI服务
     * 4. 解析和存储结果
     * 5. 记录评测历史
     * 
     * Executes complete AI assessment process:
     * 1. Validate submission status
     * 2. Build assessment request
     * 3. Call AI service
     * 4. Parse and store results
     * 5. Record assessment history
     * 
     * 验证: 需求 4.3, 5.1, 5.2
     * Validates: Requirements 4.3, 5.1, 5.2
     * 
     * @param submissionId 提交ID (Submission ID)
     * @return 评测结果 (Assessment result)
     * @throws BusinessException 当提交不存在或状态不允许评测时抛出
     *                          (Thrown when submission not found or status doesn't allow assessment)
     */
    @Transactional
    public AIAssessmentResult assessSubmission(String submissionId) {
        log.info("开始评测提交: {}", submissionId);
        long startTime = System.currentTimeMillis();

        // 获取提交信息 (Get submission information) - 使用JOIN FETCH避免懒加载问题
        ExperimentSubmission submission = submissionRepository.findByIdWithExperimentAndAttachments(submissionId)
                .orElseThrow(() -> new BusinessException("提交不存在: " + submissionId));

        // 检查是否可以评测 (Check if assessment is allowed)
        // 草稿状态的报告不能评测
        // Draft reports cannot be assessed
        if (submission.getStatus() == SubmissionStatus.DRAFT) {
            throw new BusinessException("草稿状态的报告不能评测");
        }

        // 获取实验信息 (Get experiment information)
        Experiment experiment = submission.getExperiment();
        
        // 立即加载实验的所有需要的字段，避免懒加载问题
        boolean aiGradingEnabled = experiment.getAiGradingEnabled();
        String experimentTitle = experiment.getTitle();
        String experimentDescription = experiment.getDescription();
        String instructionContent = experiment.getInstructionContent();
        String gradingRubric = experiment.getGradingRubric();
        Integer maxScore = experiment.getMaxScore();
        
        // 检查实验是否启用AI评分 (Check if AI grading is enabled for experiment)
        if (!aiGradingEnabled) {
            throw new BusinessException("该实验未启用AI评分");
        }

        // 更新状态为评分中 (Update status to AI_GRADING)
        submission.setStatus(SubmissionStatus.AI_GRADING);
        submissionRepository.save(submission);

        AIAssessmentResult result;
        try {
            // 构建评测请求 (Build assessment request)
            // 包含实验信息、报告内容、评分标准等
            // Contains experiment info, report content, grading rubric, etc.
            AIAssessmentRequest request = buildAssessmentRequest(submission, experiment);

            // 执行评测 (Execute assessment)
            // 调用AI大模型进行语义理解和评分
            // Calls AI model for semantic understanding and scoring
            result = aiService.assessExperimentReportSync(request);

            // 保存评测结果 (Save assessment result)
            // 验证: 需求 4.4, 5.3 - 生成详细的改进建议
            // Validates: Requirements 4.4, 5.3 - Generate detailed improvement suggestions
            saveAssessmentResult(submission, result);

            log.info("评测完成: submissionId={}, success={}, score={}",
                    submissionId, result.isSuccess(), result.getScore());

        } catch (Exception e) {
            log.error("评测失败: submissionId={}", submissionId, e);

            // 评测失败时，更新状态为已提交(等待重试或人工评测)
            // On failure, update status to SUBMITTED (waiting for retry or manual assessment)
            submission.setStatus(SubmissionStatus.SUBMITTED);
            submission.setAiFeedback("AI评测失败: " + e.getMessage());
            submissionRepository.save(submission);

            result = AIAssessmentResult.failure("评测失败: " + e.getMessage());
        }

        // 保存评测历史 (Save assessment history)
        // 用于后续分析和审计
        // For subsequent analysis and audit
        long processingTime = System.currentTimeMillis() - startTime;
        saveAssessmentHistory(submission, experiment, result, processingTime);

        return result;
    }

    /**
     * 重新评测 (Reassess Submission)
     * 
     * 清除之前的AI评测结果，重新执行评测。
     * 已被教师评阅的报告不能重新AI评测。
     * 
     * Clears previous AI assessment results and re-executes assessment.
     * Reports already reviewed by teacher cannot be reassessed by AI.
     * 
     * @param submissionId 提交ID (Submission ID)
     * @return 评测结果 (Assessment result)
     * @throws BusinessException 当提交不存在或已被教师评阅时抛出
     *                          (Thrown when submission not found or already teacher reviewed)
     */
    @Transactional
    public AIAssessmentResult reassessSubmission(String submissionId) {
        log.info("重新评测提交: {}", submissionId);

        ExperimentSubmission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new BusinessException("提交不存在: " + submissionId));

        // 检查是否已被教师评阅 (Check if already reviewed by teacher)
        // 教师评阅后的结果具有最终效力，不能被AI覆盖
        // Teacher review results are final and cannot be overwritten by AI
        if (submission.getStatus() == SubmissionStatus.TEACHER_REVIEWED) {
            throw new BusinessException("已被教师评阅的报告不能重新AI评测");
        }

        // 清除之前的AI评测结果 (Clear previous AI assessment results)
        submission.setAiScore(null);
        submission.setAiFeedback(null);
        submission.setAiSuggestions(null);
        submission.setAiRubricScores(null);
        submissionRepository.save(submission);

        return assessSubmission(submissionId);
    }

    /**
     * 触发提交后的自动评测 (Trigger Auto Assessment After Submission)
     * 
     * 在学生提交报告后自动触发AI评测。
     * 使用异步方式执行，不影响提交响应时间。
     * 
     * Automatically triggers AI assessment after student submits report.
     * Executes asynchronously without affecting submission response time.
     * 
     * @param submissionId 提交ID (Submission ID)
     */
    @Async
    public void triggerAutoAssessment(String submissionId) {
        log.info("=== 开始自动评测流程 ===");
        log.info("提交ID: {}", submissionId);
        try {
            // 延迟一小段时间确保事务提交 (Delay to ensure transaction commit)
            Thread.sleep(1000);
            log.info("开始执行AI评测...");
            AIAssessmentResult result = assessSubmission(submissionId);
            log.info("AI评测完成: success={}, score={}", result.isSuccess(), result.getScore());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("自动评测被中断: {}", submissionId);
        } catch (Exception e) {
            log.error("自动评测失败: submissionId={}", submissionId, e);
        }
    }

    /**
     * 检查AI服务状态 (Check AI Service Status)
     * 
     * 检查AI服务是否可用，用于前端显示和功能开关。
     * Checks if AI service is available, for frontend display and feature toggle.
     * 
     * @return 服务是否可用 (Whether service is available)
     */
    public boolean isAIServiceAvailable() {
        return aiService.isServiceAvailable();
    }

    /**
     * 获取AI服务名称 (Get AI Service Name)
     * 
     * 返回当前使用的AI服务名称（如千问、文心一言等）。
     * Returns the name of currently used AI service (e.g., Qwen, Wenxin, etc.).
     * 
     * @return 服务名称 (Service name)
     */
    public String getAIServiceName() {
        return aiService.getServiceName();
    }

    /**
     * 构建评测请求 (Build Assessment Request)
     * 
     * 将提交信息和实验信息组装成AI评测请求对象。
     * 如果有PDF附件，会提取PDF内容并合并到报告中。
     * 
     * Assembles submission and experiment info into AI assessment request object.
     * If PDF attachments exist, extracts PDF content and merges into report.
     * 
     * @param submission 实验提交 (Experiment submission)
     * @param experiment 实验任务 (Experiment task)
     * @return 评测请求对象 (Assessment request object)
     */
    private AIAssessmentRequest buildAssessmentRequest(ExperimentSubmission submission, Experiment experiment) {
        // 获取报告内容
        String reportContent = submission.getReportContent();
        
        // 提取并合并PDF附件内容
        String pdfContent = extractPdfContent(submission);
        if (pdfContent != null && !pdfContent.trim().isEmpty()) {
            reportContent = mergeReportContent(reportContent, pdfContent);
        }
        
        return AIAssessmentRequest.builder()
                .submissionId(submission.getId())
                .experimentId(experiment.getId())
                .experimentTitle(experiment.getTitle())
                .experimentDescription(experiment.getDescription())
                .instructionContent(experiment.getInstructionContent())
                .reportContent(reportContent)
                .gradingRubric(experiment.getGradingRubric())
                .maxScore(experiment.getMaxScore())
                .studentId(submission.getStudentId())
                .build();
    }

    /**
     * 提取PDF附件内容
     * 
     * 遍历提交的所有附件，提取PDF文件的文本内容。
     * Iterates through all attachments and extracts text from PDF files.
     * 
     * @param submission 实验提交
     * @return 合并后的PDF文本内容
     */
    private String extractPdfContent(ExperimentSubmission submission) {
        if (submission.getAttachments() == null || submission.getAttachments().isEmpty()) {
            return null;
        }

        StringBuilder pdfContent = new StringBuilder();
        int pdfCount = 0;

        for (var attachment : submission.getAttachments()) {
            String filename = attachment.getOriginalName();
            
            // 检查是否为PDF文件
            if (!pdfTextExtractorService.isPdfFile(filename)) {
                continue;
            }

            try {
                // 获取PDF文件的完整路径
                String filePath = attachment.getFilePath();
                // 构建完整的文件系统路径
                String fullPath = fileStorageService.getFileStorageLocation().resolve(filePath).toString();
                
                log.info("尝试提取PDF: {}, 完整路径: {}", filename, fullPath);
                
                // 提取PDF文本
                String text = pdfTextExtractorService.extractText(fullPath);
                
                if (text != null && !text.trim().isEmpty()) {
                    pdfCount++;
                    pdfContent.append("\n\n=== PDF附件").append(pdfCount)
                             .append(": ").append(filename).append(" ===\n\n");
                    pdfContent.append(text);
                }
                
                log.info("成功提取PDF内容: {}, 长度: {}", filename, text.length());
                
            } catch (Exception e) {
                log.warn("提取PDF内容失败: {}, 错误: {}", filename, e.getMessage());
                // 继续处理其他附件，不中断评分流程
            }
        }

        return pdfContent.length() > 0 ? pdfContent.toString() : null;
    }

    /**
     * 合并报告内容
     * 
     * 将文字报告和PDF内容合并。
     * Merges text report and PDF content.
     * 
     * @param textReport 文字报告
     * @param pdfContent PDF内容
     * @return 合并后的内容
     */
    private String mergeReportContent(String textReport, String pdfContent) {
        StringBuilder merged = new StringBuilder();
        
        // 添加文字报告部分
        if (textReport != null && !textReport.trim().isEmpty()) {
            merged.append("=== 文字报告 ===\n\n");
            merged.append(textReport);
        }
        
        // 添加PDF内容部分
        if (pdfContent != null && !pdfContent.trim().isEmpty()) {
            if (merged.length() > 0) {
                merged.append("\n\n");
            }
            merged.append(pdfContent);
        }
        
        return merged.toString();
    }

    /**
     * 构建评测请求 (Build Assessment Request) - 旧版本保留用于兼容
     * 
     * @deprecated 使用新版本，支持PDF提取
     */
    @Deprecated
    private AIAssessmentRequest buildAssessmentRequestOld(ExperimentSubmission submission, Experiment experiment) {
        return AIAssessmentRequest.builder()
                .submissionId(submission.getId())
                .experimentId(experiment.getId())
                .experimentTitle(experiment.getTitle())
                .experimentDescription(experiment.getDescription())
                .instructionContent(experiment.getInstructionContent())
                .reportContent(submission.getReportContent())
                .gradingRubric(experiment.getGradingRubric())
                .maxScore(experiment.getMaxScore())
                .studentId(submission.getStudentId())
                .build();
    }

    /**
     * 保存评测结果 (Save Assessment Result)
     * 
     * 将AI评测结果保存到提交记录中，包括：
     * - 评分分数
     * - 评价反馈
     * - 改进建议列表
     * - 各维度得分详情
     * 
     * Saves AI assessment result to submission record, including:
     * - Assessment score
     * - Feedback comments
     * - Improvement suggestions list
     * - Detailed scores for each dimension
     * 
     * @param submission 实验提交 (Experiment submission)
     * @param result 评测结果 (Assessment result)
     */
    private void saveAssessmentResult(ExperimentSubmission submission, AIAssessmentResult result) {
        if (result.isSuccess()) {
            // 保存评分和反馈 (Save score and feedback)
            submission.setAiScore(result.getScore());
            submission.setAiFeedback(result.getFeedback());

            // 将建议列表转为JSON (Convert suggestions list to JSON)
            if (result.getSuggestions() != null) {
                try {
                    submission.setAiSuggestions(objectMapper.writeValueAsString(result.getSuggestions()));
                } catch (JsonProcessingException e) {
                    log.warn("序列化建议列表失败", e);
                }
            }

            // 将各项得分转为JSON (Convert rubric scores to JSON)
            if (result.getRubricScores() != null) {
                try {
                    submission.setAiRubricScores(objectMapper.writeValueAsString(result.getRubricScores()));
                } catch (JsonProcessingException e) {
                    log.warn("序列化评分详情失败", e);
                }
            }

            // 更新状态为AI已评分 (Update status to AI_GRADED)
            submission.setStatus(SubmissionStatus.AI_GRADED);
        } else {
            // 评测失败时记录错误信息 (Record error message on failure)
            submission.setAiFeedback("AI评测失败: " + result.getErrorMessage());
            submission.setStatus(SubmissionStatus.SUBMITTED);
        }

        submissionRepository.save(submission);
    }

    /**
     * 保存评测历史记录 (Save Assessment History)
     * 
     * 记录每次AI评测的详细信息，用于：
     * - 评测质量分析
     * - 系统性能监控
     * - 问题排查和审计
     * 
     * Records detailed information of each AI assessment for:
     * - Assessment quality analysis
     * - System performance monitoring
     * - Troubleshooting and audit
     * 
     * @param submission 实验提交 (Experiment submission)
     * @param experiment 实验任务 (Experiment task)
     * @param result 评测结果 (Assessment result)
     * @param processingTimeMs 处理时间(毫秒) (Processing time in milliseconds)
     */
    private void saveAssessmentHistory(ExperimentSubmission submission, Experiment experiment, 
                                       AIAssessmentResult result, long processingTimeMs) {
        try {
            // 构建历史记录实体 (Build history record entity)
            AIAssessmentHistory history = AIAssessmentHistory.builder()
                    .submissionId(submission.getId())
                    .experimentId(experiment.getId())
                    .studentId(submission.getStudentId())
                    .aiServiceName(aiService.getServiceName())
                    .aiModelName(result.getModelName())
                    .isSuccess(result.isSuccess())
                    .score(result.getScore())
                    .feedback(result.getFeedback())
                    .errorMessage(result.getErrorMessage())
                    .rawResponse(result.getRawResponse())
                    .processingTimeMs(processingTimeMs)
                    .build();

            // 序列化列表字段 (Serialize list fields)
            if (result.getSuggestions() != null) {
                history.setSuggestions(objectMapper.writeValueAsString(result.getSuggestions()));
            }
            if (result.getRubricScores() != null) {
                history.setRubricScores(objectMapper.writeValueAsString(result.getRubricScores()));
            }
            if (result.getWeakPoints() != null) {
                history.setWeakPoints(objectMapper.writeValueAsString(result.getWeakPoints()));
            }
            if (result.getStrengths() != null) {
                history.setStrengths(objectMapper.writeValueAsString(result.getStrengths()));
            }

            assessmentHistoryRepository.save(history);
            log.debug("评测历史已保存: submissionId={}", submission.getId());

        } catch (Exception e) {
            // 历史记录保存失败不影响主流程 (History save failure doesn't affect main process)
            log.warn("保存评测历史失败: {}", e.getMessage());
        }
    }
}
