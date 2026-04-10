package com.learning.platform.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learning.platform.dto.*;
import com.learning.platform.dto.ai.GradingRubric;
import com.learning.platform.entity.GradingRubricTemplate;
import com.learning.platform.exception.BusinessException;
import com.learning.platform.repository.GradingRubricTemplateRepository;
import com.learning.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 评分标准服务类 (Grading Rubric Service)
 * 
 * 该服务类提供评分标准模板的管理功能，包括模板的创建、更新、删除、
 * 复制、搜索，以及评分标准的验证和解析等功能。
 * 
 * This service class provides grading rubric template management,
 * including template creation, update, deletion, copying, searching,
 * and rubric validation and parsing.
 * 
 * 主要功能 (Main Features):
 * - 评分标准模板CRUD操作 (Rubric template CRUD operations)
 * - 模板复制与共享 (Template copying and sharing)
 * - 评分标准格式验证 (Rubric format validation)
 * - 评分标准解析与序列化 (Rubric parsing and serialization)
 * - 系统默认模板管理 (System default template management)
 * 
 * 验证: 需求 5.3 - 评分标准管理
 * Validation: Requirement 5.3 - Grading Rubric Management
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GradingRubricService {

    // ==================== 依赖注入 (Dependency Injection) ====================
    
    /** 评分标准模板数据仓库 (Grading rubric template repository) */
    private final GradingRubricTemplateRepository templateRepository;
    
    /** 用户数据仓库 (User repository) */
    private final UserRepository userRepository;
    
    /** JSON对象映射器 (JSON object mapper) */
    private final ObjectMapper objectMapper;

    // ==================== 模板管理 (Template Management) ====================

    /**
     * 创建评分标准模板 (Create Grading Rubric Template)
     * 
     * 创建新的评分标准模板，会验证评分标准内容的格式。
     * Creates a new grading rubric template, validates rubric content format.
     * 
     * 默认设置 (Default Settings):
     * - 总分: 100分 (Total score: 100)
     * - 公开: 否 (Public: no)
     * 
     * @param request 创建模板请求 (Create template request)
     * @param teacherId 教师ID (Teacher ID)
     * @return 创建的模板DTO (Created template DTO)
     * @throws BusinessException 当评分标准格式无效时 (When rubric format is invalid)
     */
    @Transactional
    public GradingRubricTemplateDto createTemplate(CreateGradingRubricTemplateRequest request, String teacherId) {
        // 验证评分标准格式 (Validate rubric content format)
        validateRubricContent(request.getRubricContent());

        // 构建模板实体 (Build template entity)
        GradingRubricTemplate template = GradingRubricTemplate.builder()
                .name(request.getName())
                .description(request.getDescription())
                .rubricContent(request.getRubricContent())
                .totalScore(request.getTotalScore() != null ? request.getTotalScore() : 100)
                .creatorId(teacherId)
                .isPublic(request.getIsPublic() != null ? request.getIsPublic() : false)
                .courseType(request.getCourseType())
                .build();

        template = templateRepository.save(template);
        log.info("评分标准模板已创建: {}", template.getId());

        return convertToDto(template);
    }

    /**
     * 更新评分标准模板 (Update Grading Rubric Template)
     * 
     * 更新现有的评分标准模板。系统默认模板不能修改。
     * Updates existing grading rubric template. System default templates cannot be modified.
     * 
     * @param templateId 模板ID (Template ID)
     * @param request 更新请求 (Update request)
     * @param teacherId 教师ID (Teacher ID)
     * @return 更新后的模板DTO (Updated template DTO)
     * @throws BusinessException 当模板不存在、无权限或是系统默认模板时 (When template not found, no permission, or is system default)
     */
    @Transactional
    public GradingRubricTemplateDto updateTemplate(String templateId, UpdateGradingRubricTemplateRequest request, String teacherId) {
        GradingRubricTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new BusinessException("模板不存在: " + templateId));

        // 验证权限 (Validate permission)
        if (!template.getCreatorId().equals(teacherId) && !template.getIsSystemDefault()) {
            throw new BusinessException("无权修改此模板");
        }

        // 系统默认模板不能修改 (System default templates cannot be modified)
        if (template.getIsSystemDefault()) {
            throw new BusinessException("系统默认模板不能修改");
        }

        // 更新字段 (Update fields)
        if (request.getName() != null) {
            template.setName(request.getName());
        }
        if (request.getDescription() != null) {
            template.setDescription(request.getDescription());
        }
        if (request.getRubricContent() != null) {
            validateRubricContent(request.getRubricContent());
            template.setRubricContent(request.getRubricContent());
        }
        if (request.getTotalScore() != null) {
            template.setTotalScore(request.getTotalScore());
        }
        if (request.getIsPublic() != null) {
            template.setIsPublic(request.getIsPublic());
        }
        if (request.getCourseType() != null) {
            template.setCourseType(request.getCourseType());
        }

        template = templateRepository.save(template);
        log.info("评分标准模板已更新: {}", templateId);

        return convertToDto(template);
    }

    /**
     * 删除评分标准模板 (Delete Grading Rubric Template)
     * 
     * 删除指定的评分标准模板。系统默认模板不能删除。
     * Deletes specified grading rubric template. System default templates cannot be deleted.
     * 
     * @param templateId 模板ID (Template ID)
     * @param teacherId 教师ID (Teacher ID)
     * @throws BusinessException 当模板不存在、无权限或是系统默认模板时 (When template not found, no permission, or is system default)
     */
    @Transactional
    public void deleteTemplate(String templateId, String teacherId) {
        GradingRubricTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new BusinessException("模板不存在: " + templateId));

        // 验证权限 (Validate permission)
        if (!template.getCreatorId().equals(teacherId)) {
            throw new BusinessException("无权删除此模板");
        }

        // 系统默认模板不能删除 (System default templates cannot be deleted)
        if (template.getIsSystemDefault()) {
            throw new BusinessException("系统默认模板不能删除");
        }

        templateRepository.delete(template);
        log.info("评分标准模板已删除: {}", templateId);
    }

    /**
     * 获取模板详情 (Get Template Details)
     * 
     * 获取指定评分标准模板的详细信息。
     * Gets detailed information of specified grading rubric template.
     * 
     * @param templateId 模板ID (Template ID)
     * @return 模板DTO (Template DTO)
     * @throws BusinessException 当模板不存在时 (When template not found)
     */
    public GradingRubricTemplateDto getTemplate(String templateId) {
        GradingRubricTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new BusinessException("模板不存在: " + templateId));
        return convertToDto(template);
    }

    // ==================== 模板查询 (Template Query) ====================

    /**
     * 获取教师的模板列表 (Get Teacher's Templates)
     * 
     * 获取指定教师创建的所有评分标准模板。
     * Gets all grading rubric templates created by specified teacher.
     * 
     * @param teacherId 教师ID (Teacher ID)
     * @return 模板列表 (List of templates)
     */
    public List<GradingRubricTemplateDto> getTeacherTemplates(String teacherId) {
        return templateRepository.findByCreatorIdOrderByCreatedAtDesc(teacherId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * 获取教师可用的所有模板 (Get Available Templates for Teacher)
     * 
     * 获取教师可以使用的所有模板，包括自己创建的、公开的和系统默认的。
     * Gets all templates available to teacher, including own, public, and system default.
     * 
     * @param teacherId 教师ID (Teacher ID)
     * @return 模板列表 (List of templates)
     */
    public List<GradingRubricTemplateDto> getAvailableTemplates(String teacherId) {
        return templateRepository.findAvailableTemplates(teacherId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * 获取系统默认模板 (Get System Default Templates)
     * 
     * 获取所有系统默认的评分标准模板。
     * Gets all system default grading rubric templates.
     * 
     * @return 模板列表 (List of templates)
     */
    public List<GradingRubricTemplateDto> getSystemDefaultTemplates() {
        return templateRepository.findByIsSystemDefaultTrueOrderByNameAsc()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * 获取公开模板 (Get Public Templates)
     * 
     * 分页获取所有公开的评分标准模板，按使用次数降序排列。
     * Gets paginated public grading rubric templates, ordered by usage count descending.
     * 
     * @param pageable 分页参数 (Pagination parameters)
     * @return 分页模板列表 (Paginated template list)
     */
    public Page<GradingRubricTemplateDto> getPublicTemplates(Pageable pageable) {
        return templateRepository.findByIsPublicTrueOrderByUsageCountDesc(pageable)
                .map(this::convertToDto);
    }

    /**
     * 搜索模板 (Search Templates)
     * 
     * 根据关键词搜索评分标准模板。
     * Searches grading rubric templates by keyword.
     * 
     * @param keyword 搜索关键词 (Search keyword)
     * @param teacherId 教师ID (Teacher ID)
     * @param pageable 分页参数 (Pagination parameters)
     * @return 分页搜索结果 (Paginated search results)
     */
    public Page<GradingRubricTemplateDto> searchTemplates(String keyword, String teacherId, Pageable pageable) {
        return templateRepository.searchTemplates(keyword, teacherId, pageable)
                .map(this::convertToDto);
    }

    /**
     * 使用模板 (Use Template)
     * 
     * 记录模板被使用，增加使用次数。
     * Records template usage, increments usage count.
     * 
     * @param templateId 模板ID (Template ID)
     * @return 更新后的模板DTO (Updated template DTO)
     * @throws BusinessException 当模板不存在时 (When template not found)
     */
    @Transactional
    public GradingRubricTemplateDto useTemplate(String templateId) {
        GradingRubricTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new BusinessException("模板不存在: " + templateId));

        // 增加使用次数 (Increment usage count)
        template.incrementUsageCount();
        template = templateRepository.save(template);

        return convertToDto(template);
    }

    /**
     * 复制模板 (Copy Template)
     * 
     * 复制现有模板创建新模板，新模板默认为私有。
     * Copies existing template to create new one, new template is private by default.
     * 
     * @param templateId 源模板ID (Source template ID)
     * @param teacherId 教师ID (Teacher ID)
     * @return 新创建的模板DTO (Newly created template DTO)
     * @throws BusinessException 当模板不存在时 (When template not found)
     */
    @Transactional
    public GradingRubricTemplateDto copyTemplate(String templateId, String teacherId) {
        GradingRubricTemplate sourceTemplate = templateRepository.findById(templateId)
                .orElseThrow(() -> new BusinessException("模板不存在: " + templateId));

        // 创建副本 (Create copy)
        GradingRubricTemplate newTemplate = GradingRubricTemplate.builder()
                .name(sourceTemplate.getName() + " (副本)")
                .description(sourceTemplate.getDescription())
                .rubricContent(sourceTemplate.getRubricContent())
                .totalScore(sourceTemplate.getTotalScore())
                .creatorId(teacherId)
                .isPublic(false)  // 副本默认私有 (Copy is private by default)
                .courseType(sourceTemplate.getCourseType())
                .build();

        newTemplate = templateRepository.save(newTemplate);
        log.info("评分标准模板已复制: {} -> {}", templateId, newTemplate.getId());

        return convertToDto(newTemplate);
    }

    /**
     * 获取默认评分标准 (Get Default Rubric)
     * 
     * 获取系统默认的评分标准对象。
     * Gets system default grading rubric object.
     * 
     * @return 默认评分标准 (Default grading rubric)
     */
    public GradingRubric getDefaultRubric() {
        return GradingRubric.createDefault();
    }

    // ==================== 评分标准验证与解析 (Rubric Validation and Parsing) ====================

    /**
     * 验证评分标准内容格式 (Validate Rubric Content Format)
     * 
     * 验证评分标准JSON内容的格式是否正确。
     * Validates if grading rubric JSON content format is correct.
     * 
     * 验证规则 (Validation Rules):
     * - 内容不能为空 (Content cannot be empty)
     * - 必须是有效的JSON格式 (Must be valid JSON format)
     * - 必须包含至少一个评分项 (Must contain at least one rubric item)
     * - 评分项名称不能为空 (Item name cannot be empty)
     * - 评分项分数必须大于0 (Item score must be greater than 0)
     * 
     * @param rubricContent 评分标准JSON内容 (Rubric JSON content)
     * @throws BusinessException 当格式无效时 (When format is invalid)
     */
    public void validateRubricContent(String rubricContent) {
        // 检查内容是否为空 (Check if content is empty)
        if (rubricContent == null || rubricContent.trim().isEmpty()) {
            throw new BusinessException("评分标准内容不能为空");
        }

        try {
            // 解析JSON (Parse JSON)
            GradingRubric rubric = objectMapper.readValue(rubricContent, GradingRubric.class);

            // 验证评分项 (Validate rubric items)
            if (rubric.getItems() == null || rubric.getItems().isEmpty()) {
                throw new BusinessException("评分标准必须包含至少一个评分项");
            }

            // 验证每个评分项 (Validate each rubric item)
            int totalWeight = 0;
            for (GradingRubric.RubricItem item : rubric.getItems()) {
                if (item.getName() == null || item.getName().trim().isEmpty()) {
                    throw new BusinessException("评分项名称不能为空");
                }
                if (item.getMaxScore() == null || item.getMaxScore() <= 0) {
                    throw new BusinessException("评分项分数必须大于0");
                }
                if (item.getWeight() != null) {
                    totalWeight += item.getWeight();
                }
            }

            // 如果设置了权重，验证权重总和 (If weights are set, validate total weight)
            if (totalWeight > 0 && totalWeight != 100) {
                log.warn("评分标准权重总和不等于100: {}", totalWeight);
            }

        } catch (JsonProcessingException e) {
            throw new BusinessException("评分标准格式无效: " + e.getMessage());
        }
    }

    /**
     * 解析评分标准 (Parse Rubric)
     * 
     * 将评分标准JSON字符串解析为对象。如果解析失败则返回默认标准。
     * Parses rubric JSON string to object. Returns default rubric if parsing fails.
     * 
     * @param rubricContent 评分标准JSON内容 (Rubric JSON content)
     * @return 评分标准对象 (Grading rubric object)
     */
    public GradingRubric parseRubric(String rubricContent) {
        // 空内容返回默认标准 (Return default for empty content)
        if (rubricContent == null || rubricContent.trim().isEmpty()) {
            return GradingRubric.createDefault();
        }

        try {
            return objectMapper.readValue(rubricContent, GradingRubric.class);
        } catch (JsonProcessingException e) {
            log.warn("解析评分标准失败，使用默认标准: {}", e.getMessage());
            return GradingRubric.createDefault();
        }
    }

    /**
     * 序列化评分标准 (Serialize Rubric)
     * 
     * 将评分标准对象序列化为JSON字符串。
     * Serializes grading rubric object to JSON string.
     * 
     * @param rubric 评分标准对象 (Grading rubric object)
     * @return JSON字符串 (JSON string)
     * @throws BusinessException 当序列化失败时 (When serialization fails)
     */
    public String serializeRubric(GradingRubric rubric) {
        try {
            return objectMapper.writeValueAsString(rubric);
        } catch (JsonProcessingException e) {
            throw new BusinessException("序列化评分标准失败: " + e.getMessage());
        }
    }

    // ==================== 转换方法 (Conversion Methods) ====================

    /**
     * 转换为DTO (Convert to DTO)
     * 
     * 将评分标准模板实体转换为DTO对象，包含创建者名称。
     * Converts grading rubric template entity to DTO object with creator name.
     * 
     * @param template 模板实体 (Template entity)
     * @return 模板DTO (Template DTO)
     */
    private GradingRubricTemplateDto convertToDto(GradingRubricTemplate template) {
        GradingRubricTemplateDto dto = GradingRubricTemplateDto.builder()
                .id(template.getId())
                .name(template.getName())
                .description(template.getDescription())
                .rubricContent(template.getRubricContent())
                .totalScore(template.getTotalScore())
                .creatorId(template.getCreatorId())
                .isSystemDefault(template.getIsSystemDefault())
                .isPublic(template.getIsPublic())
                .usageCount(template.getUsageCount())
                .courseType(template.getCourseType())
                .createdAt(template.getCreatedAt())
                .updatedAt(template.getUpdatedAt())
                .build();

        // 获取创建者名称 (Get creator name)
        userRepository.findById(template.getCreatorId())
                .ifPresent(user -> dto.setCreatorName(user.getUsername()));

        return dto;
    }
}
