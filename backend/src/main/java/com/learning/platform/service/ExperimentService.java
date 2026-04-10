package com.learning.platform.service;

import com.learning.platform.dto.*;
import com.learning.platform.entity.*;
import com.learning.platform.enums.ExperimentStatus;
import com.learning.platform.enums.SubmissionStatus;
import com.learning.platform.exception.BusinessException;
import com.learning.platform.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 实验服务类 (Experiment Service)
 * 
 * 该服务类提供实验管理的核心业务逻辑，包括实验的创建、更新、发布、删除，
 * 以及实验报告的提交、评分、版本管理等功能。
 * 
 * This service class provides core business logic for experiment management,
 * including experiment creation, update, publishing, deletion, as well as
 * report submission, grading, and version management.
 * 
 * 主要功能 (Main Features):
 * - 实验CRUD操作 (Experiment CRUD operations)
 * - 实验模板管理 (Experiment template management)
 * - 实验报告提交与版本控制 (Report submission and version control)
 * - 附件上传与管理 (Attachment upload and management)
 * - 教师评阅与分数调整 (Teacher review and score adjustment)
 * - 评分历史记录 (Score history tracking)
 * 
 * 验证: 需求 4.1 - 实验任务管理
 * Validation: Requirement 4.1 - Experiment Task Management
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ExperimentService {

    // ==================== 依赖注入 (Dependency Injection) ====================
    
    /** 实验数据仓库 (Experiment repository) */
    private final ExperimentRepository experimentRepository;
    
    /** 实验提交数据仓库 (Experiment submission repository) */
    private final ExperimentSubmissionRepository submissionRepository;
    
    /** 提交附件数据仓库 (Submission attachment repository) */
    private final SubmissionAttachmentRepository attachmentRepository;
    
    /** 提交版本数据仓库 (Submission version repository) */
    private final SubmissionVersionRepository versionRepository;
    
    /** 课程数据仓库 (Course repository) */
    private final CourseRepository courseRepository;
    
    /** 章节数据仓库 (Chapter repository) */
    private final ChapterRepository chapterRepository;
    
    /** 用户数据仓库 (User repository) */
    private final UserRepository userRepository;
    
    /** 文件存储服务 (File storage service) */
    private final FileStorageService fileStorageService;
    
    /** 评分历史数据仓库 (Score history repository) */
    private final ScoreHistoryRepository scoreHistoryRepository;

    // ==================== 实验管理 (Experiment Management) ====================

    /**
     * 创建实验 (Create Experiment)
     * 
     * 根据请求参数创建新的实验任务，初始状态为草稿(DRAFT)。
     * Creates a new experiment task based on request parameters, initial status is DRAFT.
     * 
     * 业务规则 (Business Rules):
     * - 必须指定有效的课程ID (Must specify valid course ID)
     * - 章节ID为可选项 (Chapter ID is optional)
     * - 默认最高分为100分 (Default max score is 100)
     * - 默认启用AI评分 (AI grading enabled by default)
     * 
     * @param request 创建实验请求对象 (Create experiment request object)
     * @param teacherId 教师ID (Teacher ID)
     * @return 创建的实验DTO (Created experiment DTO)
     * @throws BusinessException 当课程或章节不存在时 (When course or chapter not found)
     */
    @Transactional
    public ExperimentDto createExperiment(CreateExperimentRequest request, String teacherId) {
        // 验证课程存在 (Validate course exists)
        courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new BusinessException("课程不存在: " + request.getCourseId()));

        // 验证章节存在(如果指定) (Validate chapter exists if specified)
        if (request.getChapterId() != null) {
            chapterRepository.findById(request.getChapterId())
                    .orElseThrow(() -> new BusinessException("章节不存在: " + request.getChapterId()));
        }

        // 构建实验实体 (Build experiment entity)
        Experiment experiment = Experiment.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .instructionContent(request.getInstructionContent())
                .instructionAttachment(request.getInstructionAttachment())
                .courseId(request.getCourseId())
                .chapterId(request.getChapterId())
                .teacherId(teacherId)
                .difficultyLevel(request.getDifficultyLevel())
                .estimatedMinutes(request.getEstimatedMinutes())
                .maxScore(request.getMaxScore() != null ? request.getMaxScore() : 100)
                .deadline(request.getDeadline())
                .aiGradingEnabled(request.getAiGradingEnabled() != null ? request.getAiGradingEnabled() : true)
                .gradingRubric(request.getGradingRubric())
                .templateContent(request.getTemplateContent())
                .orderIndex(request.getOrderIndex() != null ? request.getOrderIndex() : 0)
                .status(ExperimentStatus.DRAFT)
                .build();

        experiment = experimentRepository.save(experiment);
        log.info("实验已创建: {}", experiment.getId());

        return convertToDto(experiment);
    }

    /**
     * 更新实验 (Update Experiment)
     * 
     * 更新现有实验的信息，只有实验创建者才能修改。
     * Updates existing experiment information, only the creator can modify.
     * 
     * @param experimentId 实验ID (Experiment ID)
     * @param request 更新请求对象 (Update request object)
     * @param teacherId 教师ID，用于权限验证 (Teacher ID for permission validation)
     * @return 更新后的实验DTO (Updated experiment DTO)
     * @throws BusinessException 当实验不存在或无权限时 (When experiment not found or no permission)
     */
    @Transactional
    public ExperimentDto updateExperiment(String experimentId, UpdateExperimentRequest request, String teacherId) {
        Experiment experiment = experimentRepository.findById(experimentId)
                .orElseThrow(() -> new BusinessException("实验不存在: " + experimentId));

        // 验证权限 (Validate permission)
        if (!experiment.getTeacherId().equals(teacherId)) {
            throw new BusinessException("无权修改此实验");
        }

        // 更新字段 (Update fields) - 只更新非空字段 (Only update non-null fields)
        if (request.getTitle() != null) {
            experiment.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            experiment.setDescription(request.getDescription());
        }
        if (request.getInstructionContent() != null) {
            experiment.setInstructionContent(request.getInstructionContent());
        }
        if (request.getInstructionAttachment() != null) {
            experiment.setInstructionAttachment(request.getInstructionAttachment());
        }
        if (request.getChapterId() != null) {
            chapterRepository.findById(request.getChapterId())
                    .orElseThrow(() -> new BusinessException("章节不存在: " + request.getChapterId()));
            experiment.setChapterId(request.getChapterId());
        }
        if (request.getDifficultyLevel() != null) {
            experiment.setDifficultyLevel(request.getDifficultyLevel());
        }
        if (request.getStatus() != null) {
            experiment.setStatus(request.getStatus());
        }
        if (request.getEstimatedMinutes() != null) {
            experiment.setEstimatedMinutes(request.getEstimatedMinutes());
        }
        if (request.getMaxScore() != null) {
            experiment.setMaxScore(request.getMaxScore());
        }
        if (request.getDeadline() != null) {
            experiment.setDeadline(request.getDeadline());
        }
        if (request.getAiGradingEnabled() != null) {
            experiment.setAiGradingEnabled(request.getAiGradingEnabled());
        }
        if (request.getGradingRubric() != null) {
            experiment.setGradingRubric(request.getGradingRubric());
        }
        if (request.getTemplateContent() != null) {
            experiment.setTemplateContent(request.getTemplateContent());
        }
        if (request.getOrderIndex() != null) {
            experiment.setOrderIndex(request.getOrderIndex());
        }

        experiment = experimentRepository.save(experiment);
        log.info("实验已更新: {}", experiment.getId());

        return convertToDto(experiment);
    }

    /**
     * 发布实验 (Publish Experiment)
     * 
     * 将实验状态从草稿改为已发布，发布后学生可以查看和提交。
     * Changes experiment status from draft to published, students can view and submit after publishing.
     * 
     * @param experimentId 实验ID (Experiment ID)
     * @param teacherId 教师ID (Teacher ID)
     * @return 发布后的实验DTO (Published experiment DTO)
     * @throws BusinessException 当实验不存在或无权限时 (When experiment not found or no permission)
     */
    @Transactional
    public ExperimentDto publishExperiment(String experimentId, String teacherId) {
        Experiment experiment = experimentRepository.findById(experimentId)
                .orElseThrow(() -> new BusinessException("实验不存在: " + experimentId));

        if (!experiment.getTeacherId().equals(teacherId)) {
            throw new BusinessException("无权发布此实验");
        }

        experiment.setStatus(ExperimentStatus.PUBLISHED);
        experiment = experimentRepository.save(experiment);
        log.info("实验已发布: {}", experiment.getId());

        return convertToDto(experiment);
    }

    /**
     * 获取实验详情 (Get Experiment Details)
     * 
     * 根据实验ID获取实验的完整信息。
     * Gets complete experiment information by experiment ID.
     * 
     * @param experimentId 实验ID (Experiment ID)
     * @return 实验DTO (Experiment DTO)
     * @throws BusinessException 当实验不存在时 (When experiment not found)
     */
    public ExperimentDto getExperiment(String experimentId) {
        Experiment experiment = experimentRepository.findById(experimentId)
                .orElseThrow(() -> new BusinessException("实验不存在: " + experimentId));
        return convertToDto(experiment);
    }

    /**
     * 获取所有已发布的实验 (Get All Published Experiments)
     * 
     * 获取系统中所有已发布状态的实验列表，按创建时间降序排列。
     * Gets all experiments with published status, ordered by creation time descending.
     * 
     * @return 已发布实验列表 (List of published experiments)
     */
    public List<ExperimentDto> getAllPublishedExperiments() {
        return experimentRepository.findByStatusOrderByCreatedAtDesc(ExperimentStatus.PUBLISHED)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * 获取课程下的实验列表 (Get Experiments by Course)
     * 
     * 获取指定课程下的所有实验，按排序索引升序排列。
     * Gets all experiments under specified course, ordered by order index ascending.
     * 
     * @param courseId 课程ID (Course ID)
     * @return 实验列表 (List of experiments)
     */
    public List<ExperimentDto> getExperimentsByCourse(String courseId) {
        return experimentRepository.findByCourseIdOrderByOrderIndexAsc(courseId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * 获取课程下已发布的实验列表 (Get Published Experiments by Course)
     * 
     * 获取指定课程下所有已发布的实验，供学生查看。
     * Gets all published experiments under specified course for students to view.
     * 
     * @param courseId 课程ID (Course ID)
     * @return 已发布实验列表 (List of published experiments)
     */
    public List<ExperimentDto> getPublishedExperimentsByCourse(String courseId) {
        return experimentRepository.findByCourseIdAndStatusOrderByOrderIndexAsc(courseId, ExperimentStatus.PUBLISHED)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * 获取教师创建的实验列表 (Get Experiments by Teacher)
     * 
     * 分页获取指定教师创建的所有实验。
     * Gets all experiments created by specified teacher with pagination.
     * 
     * @param teacherId 教师ID (Teacher ID)
     * @param pageable 分页参数 (Pagination parameters)
     * @return 分页实验列表 (Paginated experiment list)
     */
    public Page<ExperimentDto> getExperimentsByTeacher(String teacherId, Pageable pageable) {
        return experimentRepository.findByTeacherId(teacherId, pageable)
                .map(this::convertToDto);
    }

    /**
     * 删除实验 (Delete Experiment)
     * 
     * 删除指定的实验，只有创建者才能删除。
     * Deletes specified experiment, only the creator can delete.
     * 
     * @param experimentId 实验ID (Experiment ID)
     * @param teacherId 教师ID (Teacher ID)
     * @throws BusinessException 当实验不存在或无权限时 (When experiment not found or no permission)
     */
    @Transactional
    public void deleteExperiment(String experimentId, String teacherId) {
        Experiment experiment = experimentRepository.findById(experimentId)
                .orElseThrow(() -> new BusinessException("实验不存在: " + experimentId));

        if (!experiment.getTeacherId().equals(teacherId)) {
            throw new BusinessException("无权删除此实验");
        }

        experimentRepository.delete(experiment);
        log.info("实验已删除: {}", experimentId);
    }

    // ==================== 实验模板管理 (Experiment Template Management) ====================

    /**
     * 从现有实验创建模板 (Create Template from Existing Experiment)
     * 
     * 将现有实验转换为模板，方便复用实验设计。
     * Converts existing experiment to template for reusing experiment design.
     * 
     * @param experimentId 源实验ID (Source experiment ID)
     * @param teacherId 教师ID (Teacher ID)
     * @return 实验模板DTO (Experiment template DTO)
     * @throws BusinessException 当实验不存在或无权限时 (When experiment not found or no permission)
     */
    public ExperimentTemplateDto createTemplateFromExperiment(String experimentId, String teacherId) {
        Experiment experiment = experimentRepository.findById(experimentId)
                .orElseThrow(() -> new BusinessException("实验不存在: " + experimentId));

        if (!experiment.getTeacherId().equals(teacherId)) {
            throw new BusinessException("无权访问此实验");
        }

        // 构建模板DTO (Build template DTO)
        ExperimentTemplateDto template = ExperimentTemplateDto.builder()
                .id(experiment.getId())
                .title(experiment.getTitle())
                .description(experiment.getDescription())
                .instructionContent(experiment.getInstructionContent())
                .difficultyLevel(experiment.getDifficultyLevel())
                .estimatedMinutes(experiment.getEstimatedMinutes())
                .gradingRubric(experiment.getGradingRubric())
                .templateContent(experiment.getTemplateContent())
                .teacherId(experiment.getTeacherId())
                .build();

        // 设置教师名称 (Set teacher name)
        userRepository.findById(experiment.getTeacherId())
                .ifPresent(teacher -> template.setTeacherName(teacher.getUsername()));

        return template;
    }

    /**
     * 从模板创建实验 (Create Experiment from Template)
     * 
     * 基于现有模板创建新实验，可以覆盖部分属性。
     * Creates new experiment based on existing template, can override some properties.
     * 
     * @param templateExperimentId 模板实验ID (Template experiment ID)
     * @param request 创建请求，包含覆盖属性 (Create request with override properties)
     * @param teacherId 教师ID (Teacher ID)
     * @return 新创建的实验DTO (Newly created experiment DTO)
     * @throws BusinessException 当模板或课程不存在时 (When template or course not found)
     */
    @Transactional
    public ExperimentDto createExperimentFromTemplate(String templateExperimentId, CreateExperimentRequest request, String teacherId) {
        Experiment templateExperiment = experimentRepository.findById(templateExperimentId)
                .orElseThrow(() -> new BusinessException("模板实验不存在: " + templateExperimentId));

        // 验证课程存在 (Validate course exists)
        courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new BusinessException("课程不存在: " + request.getCourseId()));

        // 使用模板数据创建新实验，请求中的值优先 (Create new experiment using template data, request values take priority)
        Experiment newExperiment = Experiment.builder()
                .title(request.getTitle() != null ? request.getTitle() : templateExperiment.getTitle())
                .description(request.getDescription() != null ? request.getDescription() : templateExperiment.getDescription())
                .instructionContent(request.getInstructionContent() != null ? request.getInstructionContent() : templateExperiment.getInstructionContent())
                .courseId(request.getCourseId())
                .chapterId(request.getChapterId())
                .teacherId(teacherId)
                .difficultyLevel(request.getDifficultyLevel() != null ? request.getDifficultyLevel() : templateExperiment.getDifficultyLevel())
                .estimatedMinutes(request.getEstimatedMinutes() != null ? request.getEstimatedMinutes() : templateExperiment.getEstimatedMinutes())
                .maxScore(request.getMaxScore() != null ? request.getMaxScore() : templateExperiment.getMaxScore())
                .deadline(request.getDeadline())
                .aiGradingEnabled(request.getAiGradingEnabled() != null ? request.getAiGradingEnabled() : templateExperiment.getAiGradingEnabled())
                .gradingRubric(request.getGradingRubric() != null ? request.getGradingRubric() : templateExperiment.getGradingRubric())
                .templateContent(request.getTemplateContent() != null ? request.getTemplateContent() : templateExperiment.getTemplateContent())
                .orderIndex(request.getOrderIndex() != null ? request.getOrderIndex() : 0)
                .status(ExperimentStatus.DRAFT)
                .build();

        newExperiment = experimentRepository.save(newExperiment);
        log.info("从模板创建实验: {}, 模板: {}", newExperiment.getId(), templateExperimentId);

        return convertToDto(newExperiment);
    }

    /**
     * 复制实验 (Copy Experiment)
     * 
     * 将实验复制到指定课程下，创建一个副本。
     * Copies experiment to specified course, creating a duplicate.
     * 
     * @param experimentId 源实验ID (Source experiment ID)
     * @param courseId 目标课程ID (Target course ID)
     * @param teacherId 教师ID (Teacher ID)
     * @return 复制后的实验DTO (Copied experiment DTO)
     * @throws BusinessException 当实验或课程不存在时 (When experiment or course not found)
     */
    @Transactional
    public ExperimentDto copyExperiment(String experimentId, String courseId, String teacherId) {
        Experiment sourceExperiment = experimentRepository.findById(experimentId)
                .orElseThrow(() -> new BusinessException("实验不存在: " + experimentId));

        // 验证目标课程存在 (Validate target course exists)
        courseRepository.findById(courseId)
                .orElseThrow(() -> new BusinessException("课程不存在: " + courseId));

        // 创建副本，标题添加"(副本)"后缀 (Create copy with "(副本)" suffix in title)
        Experiment copiedExperiment = Experiment.builder()
                .title(sourceExperiment.getTitle() + " (副本)")
                .description(sourceExperiment.getDescription())
                .instructionContent(sourceExperiment.getInstructionContent())
                .courseId(courseId)
                .teacherId(teacherId)
                .difficultyLevel(sourceExperiment.getDifficultyLevel())
                .estimatedMinutes(sourceExperiment.getEstimatedMinutes())
                .maxScore(sourceExperiment.getMaxScore())
                .aiGradingEnabled(sourceExperiment.getAiGradingEnabled())
                .gradingRubric(sourceExperiment.getGradingRubric())
                .templateContent(sourceExperiment.getTemplateContent())
                .orderIndex(0)
                .status(ExperimentStatus.DRAFT)
                .build();

        copiedExperiment = experimentRepository.save(copiedExperiment);
        log.info("实验已复制: {} -> {}", experimentId, copiedExperiment.getId());

        return convertToDto(copiedExperiment);
    }

    /**
     * 更新实验指导书 (Update Instruction Content)
     * 
     * 单独更新实验的指导书内容。
     * Updates experiment instruction content separately.
     * 
     * @param experimentId 实验ID (Experiment ID)
     * @param instructionContent 新的指导书内容 (New instruction content)
     * @param teacherId 教师ID (Teacher ID)
     * @return 更新后的实验DTO (Updated experiment DTO)
     * @throws BusinessException 当实验不存在或无权限时 (When experiment not found or no permission)
     */
    @Transactional
    public ExperimentDto updateInstructionContent(String experimentId, String instructionContent, String teacherId) {
        Experiment experiment = experimentRepository.findById(experimentId)
                .orElseThrow(() -> new BusinessException("实验不存在: " + experimentId));

        if (!experiment.getTeacherId().equals(teacherId)) {
            throw new BusinessException("无权修改此实验");
        }

        experiment.setInstructionContent(instructionContent);
        experiment = experimentRepository.save(experiment);
        log.info("实验指导书已更新: {}", experimentId);

        return convertToDto(experiment);
    }

    /**
     * 更新评分标准 (Update Grading Rubric)
     * 
     * 单独更新实验的评分标准。
     * Updates experiment grading rubric separately.
     * 
     * @param experimentId 实验ID (Experiment ID)
     * @param gradingRubric 新的评分标准 (New grading rubric)
     * @param teacherId 教师ID (Teacher ID)
     * @return 更新后的实验DTO (Updated experiment DTO)
     * @throws BusinessException 当实验不存在或无权限时 (When experiment not found or no permission)
     */
    @Transactional
    public ExperimentDto updateGradingRubric(String experimentId, String gradingRubric, String teacherId) {
        Experiment experiment = experimentRepository.findById(experimentId)
                .orElseThrow(() -> new BusinessException("实验不存在: " + experimentId));

        if (!experiment.getTeacherId().equals(teacherId)) {
            throw new BusinessException("无权修改此实验");
        }

        experiment.setGradingRubric(gradingRubric);
        experiment = experimentRepository.save(experiment);
        log.info("实验评分标准已更新: {}", experimentId);

        return convertToDto(experiment);
    }

    /**
     * 搜索实验 (Search Experiments)
     * 
     * 根据关键词搜索实验，支持分页。
     * Searches experiments by keyword with pagination support.
     * 
     * @param keyword 搜索关键词 (Search keyword)
     * @param pageable 分页参数 (Pagination parameters)
     * @return 分页搜索结果 (Paginated search results)
     */
    public Page<ExperimentDto> searchExperiments(String keyword, Pageable pageable) {
        return experimentRepository.searchExperiments(keyword, pageable)
                .map(this::convertToDto);
    }

    // ==================== 实验报告提交 (Experiment Report Submission) ====================

    /**
     * 保存或提交实验报告 (Save or Submit Experiment Report)
     * 
     * 学生保存草稿或正式提交实验报告。支持版本控制，每次修改自动保存历史版本。
     * Student saves draft or formally submits experiment report. Supports version control,
     * automatically saves history version on each modification.
     * 
     * 业务规则 (Business Rules):
     * - 实验必须已发布才能提交 (Experiment must be published to submit)
     * - 超过截止日期无法提交 (Cannot submit after deadline)
     * - 已被教师评阅的报告无法修改 (Cannot modify teacher-reviewed reports)
     * - 正式提交后如启用AI评分会触发AI评测 (Triggers AI assessment if enabled after formal submission)
     * 
     * 验证: 需求 4.2 - 实验报告提交
     * Validation: Requirement 4.2 - Experiment Report Submission
     * 
     * @param request 提交请求对象 (Submit request object)
     * @param studentId 学生ID (Student ID)
     * @return 提交DTO (Submission DTO)
     * @throws BusinessException 当实验不存在、未发布、已截止或已评阅时 (When experiment not found, not published, deadline passed, or already reviewed)
     */
    @Transactional
    public ExperimentSubmissionDto saveOrSubmitReport(SubmitExperimentReportRequest request, String studentId) {
        Experiment experiment = experimentRepository.findById(request.getExperimentId())
                .orElseThrow(() -> new BusinessException("实验不存在: " + request.getExperimentId()));

        // 检查实验是否已发布 (Check if experiment is published)
        if (experiment.getStatus() != ExperimentStatus.PUBLISHED) {
            throw new BusinessException("实验尚未发布");
        }

        // 检查截止日期 (Check deadline)
        if (experiment.getDeadline() != null && LocalDateTime.now().isAfter(experiment.getDeadline())) {
            throw new BusinessException("实验已截止提交");
        }

        // 查找现有提交或创建新提交 (Find existing submission or create new one)
        ExperimentSubmission submission = submissionRepository
                .findByExperimentIdAndStudentId(request.getExperimentId(), studentId)
                .orElse(null);

        boolean isNewSubmission = (submission == null);
        String previousContent = null;

        if (isNewSubmission) {
            // 创建新提交 (Create new submission)
            submission = ExperimentSubmission.builder()
                    .experiment(experiment)
                    .studentId(studentId)
                    .reportContent(request.getReportContent())
                    .status(SubmissionStatus.DRAFT)
                    .version(1)
                    .build();
        } else {
            // 检查是否可以修改 (Check if can modify)
            if (submission.getStatus() == SubmissionStatus.TEACHER_REVIEWED) {
                throw new BusinessException("报告已被教师评阅，无法修改");
            }
            
            // 保存当前版本到历史 (Save current version to history)
            previousContent = submission.getReportContent();
            if (previousContent != null && !previousContent.equals(request.getReportContent())) {
                saveVersionHistory(submission);
            }
            
            submission.setReportContent(request.getReportContent());
            submission.setVersion(submission.getVersion() + 1);
            
            // 如果是重新提交（不是草稿），清除之前的AI评分结果
            if (request.getIsDraft() == null || !request.getIsDraft()) {
                submission.setAiScore(null);
                submission.setAiFeedback(null);
                submission.setAiSuggestions(null);
                submission.setAiRubricScores(null);
                log.info("清除旧的AI评分结果，准备重新评测");
            }
        }

        // 设置状态 (Set status)
        boolean shouldTriggerAI = false;
        if (request.getIsDraft() == null || !request.getIsDraft()) {
            // 正式提交 (Formal submission)
            submission.setStatus(SubmissionStatus.SUBMITTED);
            submission.setSubmittedAt(LocalDateTime.now());
            // 如果实验启用了AI评分，标记需要触发AI评测 (Mark for AI assessment if enabled)
            shouldTriggerAI = experiment.getAiGradingEnabled();
        } else {
            // 保存草稿 (Save draft)
            submission.setStatus(SubmissionStatus.DRAFT);
        }

        submission = submissionRepository.save(submission);
        log.info("实验报告已保存: {}, 状态: {}, 版本: {}", submission.getId(), submission.getStatus(), submission.getVersion());

        ExperimentSubmissionDto dto = convertToSubmissionDto(submission);
        
        // 设置是否需要触发AI评测的标志(供控制器使用) (Set flag for AI assessment trigger for controller use)
        dto.setShouldTriggerAIAssessment(shouldTriggerAI);

        return dto;
    }

    /**
     * 保存版本历史 (Save Version History)
     * 
     * 将当前提交内容保存为历史版本，用于版本回溯。
     * Saves current submission content as history version for version rollback.
     * 
     * @param submission 当前提交对象 (Current submission object)
     */
    private void saveVersionHistory(ExperimentSubmission submission) {
        SubmissionVersion version = SubmissionVersion.builder()
                .submissionId(submission.getId())
                .version(submission.getVersion())
                .reportContent(submission.getReportContent())
                .versionNote("自动保存版本")
                .build();
        versionRepository.save(version);
        log.info("版本历史已保存: 提交{}, 版本{}", submission.getId(), submission.getVersion());
    }

    /**
     * 获取提交的版本历史 (Get Submission Version History)
     * 
     * 获取指定提交的所有历史版本，按版本号降序排列。
     * Gets all history versions of specified submission, ordered by version descending.
     * 
     * @param submissionId 提交ID (Submission ID)
     * @param userId 用户ID，用于权限验证 (User ID for permission validation)
     * @return 版本历史列表 (List of version history)
     * @throws BusinessException 当提交不存在或无权限时 (When submission not found or no permission)
     */
    public List<SubmissionVersionDto> getSubmissionVersions(String submissionId, String userId) {
        ExperimentSubmission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new BusinessException("提交不存在: " + submissionId));

        // 验证权限(学生本人或教师) (Validate permission - student or teacher)
        if (!submission.getStudentId().equals(userId) && 
            !submission.getExperiment().getTeacherId().equals(userId)) {
            throw new BusinessException("无权查看版本历史");
        }

        return versionRepository.findBySubmissionIdOrderByVersionDesc(submissionId)
                .stream()
                .map(this::convertToVersionDto)
                .collect(Collectors.toList());
    }

    /**
     * 恢复到指定版本 (Restore to Specified Version)
     * 
     * 将提交内容恢复到指定的历史版本。
     * Restores submission content to specified history version.
     * 
     * @param submissionId 提交ID (Submission ID)
     * @param targetVersion 目标版本号 (Target version number)
     * @param studentId 学生ID (Student ID)
     * @return 恢复后的提交DTO (Restored submission DTO)
     * @throws BusinessException 当提交不存在、无权限、已评阅或版本不存在时 (When submission not found, no permission, already reviewed, or version not found)
     */
    @Transactional
    public ExperimentSubmissionDto restoreVersion(String submissionId, Integer targetVersion, String studentId) {
        ExperimentSubmission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new BusinessException("提交不存在: " + submissionId));

        // 验证权限 (Validate permission)
        if (!submission.getStudentId().equals(studentId)) {
            throw new BusinessException("无权恢复版本");
        }

        // 检查是否可以修改 (Check if can modify)
        if (submission.getStatus() == SubmissionStatus.TEACHER_REVIEWED) {
            throw new BusinessException("报告已被教师评阅，无法修改");
        }

        // 获取目标版本 (Get target version)
        SubmissionVersion version = versionRepository.findBySubmissionIdAndVersion(submissionId, targetVersion)
                .orElseThrow(() -> new BusinessException("版本不存在: " + targetVersion));

        // 保存当前版本到历史 (Save current version to history)
        saveVersionHistory(submission);

        // 恢复内容 (Restore content)
        submission.setReportContent(version.getReportContent());
        submission.setVersion(submission.getVersion() + 1);
        submission = submissionRepository.save(submission);

        log.info("版本已恢复: 提交{}, 从版本{}恢复", submissionId, targetVersion);

        return convertToSubmissionDto(submission);
    }

    /**
     * 上传附件 (Upload Attachment)
     * 
     * 为实验提交上传附件文件。
     * Uploads attachment file for experiment submission.
     * 
     * @param submissionId 提交ID (Submission ID)
     * @param file 上传的文件 (Uploaded file)
     * @param studentId 学生ID (Student ID)
     * @return 附件DTO (Attachment DTO)
     * @throws BusinessException 当提交不存在或无权限时 (When submission not found or no permission)
     */
    @Transactional
    public SubmissionAttachmentDto uploadAttachment(String submissionId, MultipartFile file, String studentId) {
        ExperimentSubmission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new BusinessException("提交不存在: " + submissionId));

        // 验证权限 (Validate permission)
        if (!submission.getStudentId().equals(studentId)) {
            throw new BusinessException("无权上传附件");
        }

        // 存储文件 (Store file)
        String filePath = fileStorageService.storeFile(file, "submissions/" + submissionId);

        // 创建附件记录 (Create attachment record)
        SubmissionAttachment attachment = SubmissionAttachment.builder()
                .submission(submission)
                .originalName(file.getOriginalFilename())
                .storedName(filePath.substring(filePath.lastIndexOf("/") + 1))
                .filePath(filePath)
                .fileType(file.getContentType())
                .fileSize(file.getSize())
                .build();

        attachment = attachmentRepository.save(attachment);
        log.info("附件已上传: {}", attachment.getId());

        return convertToAttachmentDto(attachment);
    }

    /**
     * 删除附件 (Delete Attachment)
     * 
     * 删除实验提交的附件。
     * Deletes attachment from experiment submission.
     * 
     * @param attachmentId 附件ID (Attachment ID)
     * @param studentId 学生ID (Student ID)
     * @throws BusinessException 当附件不存在或无权限时 (When attachment not found or no permission)
     */
    @Transactional
    public void deleteAttachment(String attachmentId, String studentId) {
        SubmissionAttachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new BusinessException("附件不存在: " + attachmentId));

        // 验证权限 (Validate permission)
        if (!attachment.getSubmission().getStudentId().equals(studentId)) {
            throw new BusinessException("无权删除附件");
        }

        // 删除文件 (Delete file)
        fileStorageService.deleteFile(attachment.getFilePath());

        // 删除记录 (Delete record)
        attachmentRepository.delete(attachment);
        log.info("附件已删除: {}", attachmentId);
    }

    /**
     * 获取学生的提交 (Get Student Submission)
     * 
     * 获取学生在指定实验的提交记录。
     * Gets student's submission record for specified experiment.
     * 
     * @param experimentId 实验ID (Experiment ID)
     * @param studentId 学生ID (Student ID)
     * @return 提交DTO，如果不存在则返回null (Submission DTO, null if not exists)
     */
    public ExperimentSubmissionDto getStudentSubmission(String experimentId, String studentId) {
        return submissionRepository.findByExperimentIdAndStudentId(experimentId, studentId)
                .map(this::convertToSubmissionDto)
                .orElse(null);
    }

    /**
     * 获取学生的所有提交 (Get All Student Submissions)
     * 
     * 获取学生的所有实验提交记录，按创建时间降序排列。
     * Gets all experiment submission records of student, ordered by creation time descending.
     * 
     * @param studentId 学生ID (Student ID)
     * @return 提交列表 (List of submissions)
     */
    public List<ExperimentSubmissionDto> getStudentSubmissions(String studentId) {
        return submissionRepository.findByStudentIdOrderByCreatedAtDesc(studentId)
                .stream()
                .map(this::convertToSubmissionDto)
                .collect(Collectors.toList());
    }

    /**
     * 获取单个提交详情 (Get Submission Detail)
     * 
     * 获取指定提交的详细信息，包括报告内容、评分、附件等。
     * Gets detailed information of specified submission, including report content, scores, attachments, etc.
     * 
     * @param submissionId 提交ID (Submission ID)
     * @param userId 用户ID (User ID)
     * @return 提交DTO (Submission DTO)
     */
    public ExperimentSubmissionDto getSubmissionDetail(String submissionId, String userId) {
        ExperimentSubmission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new BusinessException("提交不存在: " + submissionId));
        
        // 权限检查：只有提交者本人或教师可以查看
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        boolean isStudent = submission.getStudentId().equals(userId);
        boolean isTeacher = user.getRole().name().equals("TEACHER") || user.getRole().name().equals("ADMIN");
        
        if (!isStudent && !isTeacher) {
            throw new BusinessException("无权查看此提交");
        }
        
        return convertToSubmissionDto(submission);
    }

    /**
     * 获取实验的所有提交(教师用) (Get All Experiment Submissions - For Teacher)
     * 
     * 分页获取指定实验的所有学生提交，供教师查看和评阅。
     * Gets all student submissions for specified experiment with pagination, for teacher review.
     * 
     * @param experimentId 实验ID (Experiment ID)
     * @param pageable 分页参数 (Pagination parameters)
     * @return 分页提交列表 (Paginated submission list)
     */
    public Page<ExperimentSubmissionDto> getExperimentSubmissions(String experimentId, Pageable pageable) {
        return submissionRepository.findByExperimentId(experimentId, pageable)
                .map(this::convertToSubmissionDto);
    }

    /**
     * 教师复查评分 (Teacher Review Submission)
     * 
     * 教师对学生提交进行复查评分，可以修改AI评分结果并添加反馈。
     * Teacher reviews student submission, can modify AI score and add feedback.
     * 
     * 业务规则 (Business Rules):
     * - 只有实验创建者才能评阅 (Only experiment creator can review)
     * - 评分历史会被记录 (Score history is recorded)
     * - 评阅后状态变为TEACHER_REVIEWED (Status changes to TEACHER_REVIEWED after review)
     * 
     * 验证: 需求 5.2 - 教师复查评分
     * Validation: Requirement 5.2 - Teacher Review Scoring
     * 
     * @param submissionId 提交ID (Submission ID)
     * @param request 评阅请求对象 (Review request object)
     * @param teacherId 教师ID (Teacher ID)
     * @return 评阅后的提交DTO (Reviewed submission DTO)
     * @throws BusinessException 当提交不存在或无权限时 (When submission not found or no permission)
     */
    @Transactional
    public ExperimentSubmissionDto reviewSubmission(String submissionId, TeacherReviewRequest request, String teacherId) {
        ExperimentSubmission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new BusinessException("提交不存在: " + submissionId));

        // 验证教师权限 (Validate teacher permission)
        Experiment experiment = submission.getExperiment();
        if (!experiment.getTeacherId().equals(teacherId)) {
            throw new BusinessException("无权评阅此提交");
        }

        // 获取教师名称 (Get teacher name)
        String teacherName = userRepository.findById(teacherId)
                .map(User::getUsername)
                .orElse("未知教师");

        // 保存评分历史 (Save score history)
        Double previousScore = submission.getFinalScore() != null ? submission.getFinalScore() : submission.getAiScore();
        String previousFeedback = submission.getTeacherFeedback() != null ? submission.getTeacherFeedback() : submission.getAiFeedback();
        
        ScoreHistory history = ScoreHistory.createTeacherReviewRecord(
                submissionId,
                teacherId,
                teacherName,
                previousScore,
                request.getFinalScore(),
                previousFeedback,
                request.getTeacherFeedback(),
                request.getReason() != null ? request.getReason() : "教师复查评分"
        );
        scoreHistoryRepository.save(history);

        // 更新提交记录 (Update submission record)
        submission.setFinalScore(request.getFinalScore());
        submission.setTeacherFeedback(request.getTeacherFeedback());
        submission.setReviewerId(teacherId);
        submission.setReviewedAt(LocalDateTime.now());
        submission.setStatus(SubmissionStatus.TEACHER_REVIEWED);

        submission = submissionRepository.save(submission);
        log.info("教师已评阅提交: {}, 分数: {} -> {}", submissionId, previousScore, request.getFinalScore());

        return convertToSubmissionDto(submission);
    }

    /**
     * 调整分数 (Adjust Score)
     * 
     * 仅调整分数，不改变提交状态。用于教师对已评阅的提交进行分数微调。
     * Only adjusts score without changing submission status. Used for teacher to fine-tune score of reviewed submission.
     * 
     * @param submissionId 提交ID (Submission ID)
     * @param request 分数调整请求 (Score adjustment request)
     * @param teacherId 教师ID (Teacher ID)
     * @return 调整后的提交DTO (Adjusted submission DTO)
     * @throws BusinessException 当提交不存在或无权限时 (When submission not found or no permission)
     */
    @Transactional
    public ExperimentSubmissionDto adjustScore(String submissionId, ScoreAdjustmentRequest request, String teacherId) {
        ExperimentSubmission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new BusinessException("提交不存在: " + submissionId));

        // 验证教师权限 (Validate teacher permission)
        Experiment experiment = submission.getExperiment();
        if (!experiment.getTeacherId().equals(teacherId)) {
            throw new BusinessException("无权调整此提交的分数");
        }

        // 获取教师名称 (Get teacher name)
        String teacherName = userRepository.findById(teacherId)
                .map(User::getUsername)
                .orElse("未知教师");

        // 获取当前分数 (Get current score)
        Double previousScore = submission.getFinalScore() != null ? submission.getFinalScore() : submission.getAiScore();

        // 保存评分历史 (Save score history)
        ScoreHistory history = ScoreHistory.createScoreAdjustmentRecord(
                submissionId,
                teacherId,
                teacherName,
                previousScore,
                request.getNewScore(),
                request.getReason() != null ? request.getReason() : "分数调整"
        );
        scoreHistoryRepository.save(history);

        // 更新分数 (Update score)
        submission.setFinalScore(request.getNewScore());
        if (request.getNewFeedback() != null && !request.getNewFeedback().isEmpty()) {
            submission.setTeacherFeedback(request.getNewFeedback());
        }
        submission.setReviewerId(teacherId);
        submission.setReviewedAt(LocalDateTime.now());

        submission = submissionRepository.save(submission);
        log.info("分数已调整: {}, {} -> {}", submissionId, previousScore, request.getNewScore());

        return convertToSubmissionDto(submission);
    }

    /**
     * 获取评分历史 (Get Score History)
     * 
     * 获取指定提交的所有评分历史记录，按创建时间降序排列。
     * Gets all score history records of specified submission, ordered by creation time descending.
     * 
     * @param submissionId 提交ID (Submission ID)
     * @param userId 用户ID，用于权限验证 (User ID for permission validation)
     * @return 评分历史列表 (List of score history)
     * @throws BusinessException 当提交不存在或无权限时 (When submission not found or no permission)
     */
    public List<ScoreHistoryDto> getScoreHistory(String submissionId, String userId) {
        ExperimentSubmission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new BusinessException("提交不存在: " + submissionId));

        // 验证权限(学生本人或教师) (Validate permission - student or teacher)
        if (!submission.getStudentId().equals(userId) && 
            !submission.getExperiment().getTeacherId().equals(userId)) {
            throw new BusinessException("无权查看评分历史");
        }

        return scoreHistoryRepository.findBySubmissionIdOrderByCreatedAtDesc(submissionId)
                .stream()
                .map(this::convertToScoreHistoryDto)
                .collect(Collectors.toList());
    }

    /**
     * 转换评分历史DTO (Convert Score History to DTO)
     * 
     * 将评分历史实体转换为DTO对象。
     * Converts score history entity to DTO object.
     * 
     * @param history 评分历史实体 (Score history entity)
     * @return 评分历史DTO (Score history DTO)
     */
    private ScoreHistoryDto convertToScoreHistoryDto(ScoreHistory history) {
        return ScoreHistoryDto.builder()
                .id(history.getId())
                .submissionId(history.getSubmissionId())
                .actionType(history.getActionType())
                .operatorId(history.getOperatorId())
                .operatorName(history.getOperatorName())
                .previousScore(history.getPreviousScore())
                .newScore(history.getNewScore())
                .previousFeedback(history.getPreviousFeedback())
                .newFeedback(history.getNewFeedback())
                .reason(history.getReason())
                .createdAt(history.getCreatedAt())
                .build();
    }

    // ==================== 转换方法 (Conversion Methods) ====================

    /**
     * 转换实验DTO (Convert Experiment to DTO)
     * 
     * 将实验实体转换为DTO对象，包含关联的课程、章节、教师信息。
     * Converts experiment entity to DTO object, including related course, chapter, teacher info.
     * 
     * @param experiment 实验实体 (Experiment entity)
     * @return 实验DTO (Experiment DTO)
     */
    private ExperimentDto convertToDto(Experiment experiment) {
        ExperimentDto dto = ExperimentDto.builder()
                .id(experiment.getId())
                .title(experiment.getTitle())
                .description(experiment.getDescription())
                .instructionContent(experiment.getInstructionContent())
                .instructionAttachment(experiment.getInstructionAttachment())
                .courseId(experiment.getCourseId())
                .chapterId(experiment.getChapterId())
                .teacherId(experiment.getTeacherId())
                .difficultyLevel(experiment.getDifficultyLevel())
                .status(experiment.getStatus())
                .estimatedMinutes(experiment.getEstimatedMinutes())
                .maxScore(experiment.getMaxScore())
                .deadline(experiment.getDeadline())
                .aiGradingEnabled(experiment.getAiGradingEnabled())
                .gradingRubric(experiment.getGradingRubric())
                .templateContent(experiment.getTemplateContent())
                .orderIndex(experiment.getOrderIndex())
                .submissionCount((int) submissionRepository.countByExperimentId(experiment.getId()))
                .createdAt(experiment.getCreatedAt())
                .updatedAt(experiment.getUpdatedAt())
                .build();

        // 获取课程名称 (Get course name)
        courseRepository.findById(experiment.getCourseId())
                .ifPresent(course -> dto.setCourseName(course.getTitle()));

        // 获取章节名称 (Get chapter name)
        if (experiment.getChapterId() != null) {
            chapterRepository.findById(experiment.getChapterId())
                    .ifPresent(chapter -> dto.setChapterName(chapter.getTitle()));
        }

        // 获取教师名称 (Get teacher name)
        userRepository.findById(experiment.getTeacherId())
                .ifPresent(teacher -> dto.setTeacherName(teacher.getUsername()));

        return dto;
    }

    /**
     * 转换提交DTO (Convert Submission to DTO)
     * 
     * 将实验提交实体转换为DTO对象，包含学生、评阅者信息和附件列表。
     * Converts experiment submission entity to DTO object, including student, reviewer info and attachment list.
     * 
     * @param submission 提交实体 (Submission entity)
     * @return 提交DTO (Submission DTO)
     */
    private ExperimentSubmissionDto convertToSubmissionDto(ExperimentSubmission submission) {
        ExperimentSubmissionDto dto = ExperimentSubmissionDto.builder()
                .id(submission.getId())
                .experimentId(submission.getExperiment().getId())
                .experimentTitle(submission.getExperiment().getTitle())
                .studentId(submission.getStudentId())
                .reportContent(submission.getReportContent())
                .status(submission.getStatus())
                .version(submission.getVersion())
                .aiScore(submission.getAiScore())
                .aiFeedback(submission.getAiFeedback())
                .aiSuggestions(submission.getAiSuggestions())
                .aiRubricScores(submission.getAiRubricScores())
                .finalScore(submission.getFinalScore())
                .teacherFeedback(submission.getTeacherFeedback())
                .reviewerId(submission.getReviewerId())
                .reviewedAt(submission.getReviewedAt())
                .submittedAt(submission.getSubmittedAt())
                .createdAt(submission.getCreatedAt())
                .updatedAt(submission.getUpdatedAt())
                .build();

        // 获取学生名称 (Get student name)
        userRepository.findById(submission.getStudentId())
                .ifPresent(student -> dto.setStudentName(student.getUsername()));

        // 获取复查教师名称 (Get reviewer name)
        if (submission.getReviewerId() != null) {
            userRepository.findById(submission.getReviewerId())
                    .ifPresent(reviewer -> dto.setReviewerName(reviewer.getUsername()));
        }

        // 获取附件列表 (Get attachment list)
        List<SubmissionAttachmentDto> attachments = attachmentRepository.findBySubmissionId(submission.getId())
                .stream()
                .map(this::convertToAttachmentDto)
                .collect(Collectors.toList());
        dto.setAttachments(attachments);

        return dto;
    }

    /**
     * 转换附件DTO (Convert Attachment to DTO)
     * 
     * 将提交附件实体转换为DTO对象，包含下载URL。
     * Converts submission attachment entity to DTO object, including download URL.
     * 
     * @param attachment 附件实体 (Attachment entity)
     * @return 附件DTO (Attachment DTO)
     */
    private SubmissionAttachmentDto convertToAttachmentDto(SubmissionAttachment attachment) {
        return SubmissionAttachmentDto.builder()
                .id(attachment.getId())
                .submissionId(attachment.getSubmission().getId())
                .originalName(attachment.getOriginalName())
                .storedName(attachment.getStoredName())
                .filePath(attachment.getFilePath())
                .fileType(attachment.getFileType())
                .fileSize(attachment.getFileSize())
                .downloadUrl("/api/experiments/attachments/" + attachment.getId() + "/download")
                .createdAt(attachment.getCreatedAt())
                .build();
    }

    /**
     * 转换版本DTO (Convert Version to DTO)
     * 
     * 将提交版本实体转换为DTO对象。
     * Converts submission version entity to DTO object.
     * 
     * @param version 版本实体 (Version entity)
     * @return 版本DTO (Version DTO)
     */
    private SubmissionVersionDto convertToVersionDto(SubmissionVersion version) {
        return SubmissionVersionDto.builder()
                .id(version.getId())
                .submissionId(version.getSubmissionId())
                .version(version.getVersion())
                .reportContent(version.getReportContent())
                .versionNote(version.getVersionNote())
                .createdAt(version.getCreatedAt())
                .build();
    }

    /**
     * 获取提交分析结果
     * 
     * @param submissionId 提交ID
     * @param userId 用户ID（学生或教师）
     * @return 分析结果
     */
    public SubmissionAnalysisDto getSubmissionAnalysis(String submissionId, String userId) {
        ExperimentSubmission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new BusinessException("提交不存在: " + submissionId));
        
        // 权限检查：只有提交者本人或教师可以查看
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        boolean isStudent = submission.getStudentId().equals(userId);
        boolean isTeacher = user.getRole().name().equals("TEACHER") || user.getRole().name().equals("ADMIN");
        
        if (!isStudent && !isTeacher) {
            throw new BusinessException("无权查看此提交");
        }
        
        Experiment experiment = submission.getExperiment();
        User student = userRepository.findById(submission.getStudentId())
                .orElseThrow(() -> new BusinessException("学生不存在"));
        
        // 构建评分总结
        SubmissionAnalysisDto.ScoreSummary scoreSummary = buildScoreSummary(submission, experiment);
        
        // 解析评分项得分
        List<SubmissionAnalysisDto.RubricItemScore> rubricScores = parseRubricScores(
                submission.getAiRubricScores(), 
                experiment.getGradingRubric()
        );
        
        // 构建AI分析
        SubmissionAnalysisDto.AIAnalysis aiAnalysis = buildAIAnalysis(submission);
        
        // 构建教师评价
        SubmissionAnalysisDto.TeacherReview teacherReview = buildTeacherReview(submission);
        
        // 生成改进建议
        List<SubmissionAnalysisDto.Suggestion> suggestions = generateSuggestions(submission, rubricScores);
        
        return SubmissionAnalysisDto.builder()
                .submissionId(submission.getId())
                .experimentTitle(experiment.getTitle())
                .studentName(student.getFirstName() + " " + student.getLastName())
                .scoreSummary(scoreSummary)
                .rubricScores(rubricScores)
                .aiAnalysis(aiAnalysis)
                .teacherReview(teacherReview)
                .suggestions(suggestions)
                .build();
    }
    
    private SubmissionAnalysisDto.ScoreSummary buildScoreSummary(ExperimentSubmission submission, Experiment experiment) {
        Double score = submission.getFinalScore() != null ? submission.getFinalScore() : submission.getAiScore();
        Integer maxScore = experiment.getMaxScore();
        Double scoreRate = score != null && maxScore != null ? (score / maxScore) * 100 : 0.0;
        
        String grade;
        if (scoreRate >= 90) {
            grade = "优秀";
        } else if (scoreRate >= 80) {
            grade = "良好";
        } else if (scoreRate >= 60) {
            grade = "及格";
        } else {
            grade = "不及格";
        }
        
        return SubmissionAnalysisDto.ScoreSummary.builder()
                .aiScore(submission.getAiScore())
                .finalScore(submission.getFinalScore())
                .maxScore(maxScore)
                .scoreRate(scoreRate)
                .grade(grade)
                .build();
    }
    
    private List<SubmissionAnalysisDto.RubricItemScore> parseRubricScores(String aiRubricScores, String gradingRubric) {
        List<SubmissionAnalysisDto.RubricItemScore> scores = new java.util.ArrayList<>();
        
        System.out.println("=== parseRubricScores 被调用 ===");
        System.out.println("aiRubricScores: " + aiRubricScores);
        System.out.println("gradingRubric: " + gradingRubric);
        log.info("=== 开始解析评分项 ===");
        log.info("aiRubricScores: {}", aiRubricScores);
        log.info("gradingRubric: {}", gradingRubric);
        
        if (aiRubricScores == null || gradingRubric == null) {
            System.out.println("数据为空！aiRubricScores=" + (aiRubricScores != null) + ", gradingRubric=" + (gradingRubric != null));
            log.warn("评分数据为空: aiRubricScores={}, gradingRubric={}", aiRubricScores != null, gradingRubric != null);
            return scores;
        }
        
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            com.fasterxml.jackson.databind.JsonNode rubricNode = mapper.readTree(gradingRubric);
            com.fasterxml.jackson.databind.JsonNode scoresNode = mapper.readTree(aiRubricScores);
            
            System.out.println("JSON解析成功！");
            System.out.println("rubricNode: " + rubricNode);
            System.out.println("scoresNode: " + scoresNode);
            log.info("解析成功，开始遍历评分项...");
            
            rubricNode.fields().forEachRemaining(entry -> {
                String key = entry.getKey();
                com.fasterxml.jackson.databind.JsonNode rubricItem = entry.getValue();
                
                Integer weight = rubricItem.has("weight") ? rubricItem.get("weight").asInt() : 0;
                String description = rubricItem.has("description") ? rubricItem.get("description").asText() : "";
                String criteria = rubricItem.has("criteria") ? rubricItem.get("criteria").asText() : "";
                
                Double score = scoresNode.has(key) ? scoresNode.get(key).asDouble() : 0.0;
                Double maxScore = weight.doubleValue();
                Double scoreRate = maxScore > 0 ? (score / maxScore) * 100 : 0.0;
                
                System.out.println("处理评分项: " + key + ", weight=" + weight + ", score=" + score);
                log.info("评分项: key={}, description={}, weight={}, score={}, maxScore={}", 
                        key, description, weight, score, maxScore);
                
                scores.add(SubmissionAnalysisDto.RubricItemScore.builder()
                        .name(key)
                        .description(description)
                        .weight(weight)
                        .score(score)
                        .maxScore(maxScore)
                        .scoreRate(scoreRate)
                        .criteria(criteria)
                        .build());
            });
            
            System.out.println("解析完成！共 " + scores.size() + " 个评分项");
            log.info("解析完成，共{}个评分项", scores.size());
        } catch (Exception e) {
            System.out.println("解析失败！异常: " + e.getMessage());
            e.printStackTrace();
            log.error("解析评分项失败", e);
        }
        
        return scores;
    }
    
    private SubmissionAnalysisDto.AIAnalysis buildAIAnalysis(ExperimentSubmission submission) {
        List<String> strengths = new java.util.ArrayList<>();
        List<String> weaknesses = new java.util.ArrayList<>();
        
        // 从AI反馈中提取优点和不足
        if (submission.getAiFeedback() != null) {
            String feedback = submission.getAiFeedback();
            // 简单的文本分析（实际应该用更复杂的NLP）
            if (feedback.contains("优点") || feedback.contains("做得好")) {
                strengths.add("报告结构完整");
            }
            if (feedback.contains("不足") || feedback.contains("需要改进")) {
                weaknesses.add("部分内容需要更详细的说明");
            }
        }
        
        return SubmissionAnalysisDto.AIAnalysis.builder()
                .overallFeedback(submission.getAiFeedback())
                .strengths(strengths)
                .weaknesses(weaknesses)
                .keywords(new java.util.HashMap<>())
                .build();
    }
    
    private SubmissionAnalysisDto.TeacherReview buildTeacherReview(ExperimentSubmission submission) {
        if (submission.getReviewerId() == null) {
            return null;
        }
        
        User reviewer = userRepository.findById(submission.getReviewerId()).orElse(null);
        String teacherName = reviewer != null ? reviewer.getFirstName() + " " + reviewer.getLastName() : "未知";
        
        return SubmissionAnalysisDto.TeacherReview.builder()
                .teacherName(teacherName)
                .feedback(submission.getTeacherFeedback())
                .reviewedAt(submission.getReviewedAt() != null ? submission.getReviewedAt().toString() : null)
                .build();
    }
    
    private List<SubmissionAnalysisDto.Suggestion> generateSuggestions(
            ExperimentSubmission submission, 
            List<SubmissionAnalysisDto.RubricItemScore> rubricScores) {
        
        List<SubmissionAnalysisDto.Suggestion> suggestions = new java.util.ArrayList<>();
        
        // 根据评分项生成建议
        for (SubmissionAnalysisDto.RubricItemScore rubricScore : rubricScores) {
            if (rubricScore.getScoreRate() < 60) {
                suggestions.add(SubmissionAnalysisDto.Suggestion.builder()
                        .priority("high")
                        .content("需要重点改进：" + rubricScore.getDescription())
                        .relatedRubric(rubricScore.getName())
                        .build());
            } else if (rubricScore.getScoreRate() < 80) {
                suggestions.add(SubmissionAnalysisDto.Suggestion.builder()
                        .priority("medium")
                        .content("可以进一步提升：" + rubricScore.getDescription())
                        .relatedRubric(rubricScore.getName())
                        .build());
            }
        }
        
        // 从AI建议中提取
        if (submission.getAiSuggestions() != null) {
            try {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                com.fasterxml.jackson.databind.JsonNode suggestionsNode = mapper.readTree(submission.getAiSuggestions());
                
                if (suggestionsNode.isArray()) {
                    suggestionsNode.forEach(node -> {
                        suggestions.add(SubmissionAnalysisDto.Suggestion.builder()
                                .priority("low")
                                .content(node.asText())
                                .relatedRubric(null)
                                .build());
                    });
                }
            } catch (Exception e) {
                log.error("解析AI建议失败", e);
            }
        }
        
        return suggestions;
    }
}

