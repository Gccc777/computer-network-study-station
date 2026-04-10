package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 学习报告数据传输对象
 * Learning Report Data Transfer Object
 * 
 * 用于导出学生或班级的学习报告
 * Used to export student or class learning reports
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LearningReportDto {
    
    /**
     * 报告ID
     */
    private String reportId;
    
    /**
     * 报告类型
     * STUDENT: 学生个人报告
     * CLASS: 班级报告
     * KNOWLEDGE_POINT: 知识点报告
     */
    private String reportType;
    
    /**
     * 报告标题
     */
    private String title;
    
    /**
     * 生成时间
     */
    private LocalDateTime generatedAt;
    
    /**
     * 时间范围
     */
    private String timeRange;
    
    /**
     * 学生信息（学生报告）
     */
    private StudentPerformanceDto studentInfo;
    
    /**
     * 班级统计（班级报告）
     */
    private ClassStatisticsDto classStatistics;
    
    /**
     * 学习行为摘要
     */
    private Map<String, Object> behaviorSummary;
    
    /**
     * 学习进度详情
     */
    private List<Map<String, Object>> progressDetails;
    
    /**
     * 测验成绩列表
     */
    private List<Map<String, Object>> quizScores;
    
    /**
     * 实验成绩列表
     */
    private List<Map<String, Object>> experimentScores;
    
    /**
     * 薄弱知识点
     */
    private List<WeakPointDto> weakPoints;
    
    /**
     * 学习建议
     */
    private List<String> recommendations;
    
    /**
     * 附加数据
     */
    private Map<String, Object> additionalData;
}
