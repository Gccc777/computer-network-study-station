package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 报告模板数据传输对象
 * Report Template Data Transfer Object
 * 
 * 用于管理报告模板
 * Used for managing report templates
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportTemplateDto {
    
    /**
     * 模板ID
     */
    private String templateId;
    
    /**
     * 模板名称
     */
    private String templateName;
    
    /**
     * 模板描述
     */
    private String description;
    
    /**
     * 模板类型
     * STUDENT_REPORT: 学生报告
     * CLASS_REPORT: 班级报告
     * KNOWLEDGE_POINT_REPORT: 知识点报告
     * CUSTOM: 自定义
     */
    private String templateType;
    
    /**
     * 包含的数据字段
     */
    private List<String> includedFields;
    
    /**
     * 数据筛选条件
     */
    private DataFilterCriteria filterCriteria;
    
    /**
     * 导出格式
     * PDF, EXCEL, CSV, JSON
     */
    private String exportFormat;
    
    /**
     * 是否为默认模板
     */
    private Boolean isDefault;
    
    /**
     * 创建者ID
     */
    private String createdBy;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 最后修改时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 模板配置（JSON格式）
     */
    private Map<String, Object> configuration;
}
