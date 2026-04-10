package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 问题学生数据传输对象
 * Student Issue Data Transfer Object
 * 
 * 用于标识和描述学习进度落后或存在问题的学生
 * Used to identify and describe students with learning issues
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentIssueDto {
    
    /**
     * 学生ID
     */
    private String studentId;
    
    /**
     * 学生姓名
     */
    private String studentName;
    
    /**
     * 学号
     */
    private String studentNumber;
    
    /**
     * 问题类型
     * SLOW_PROGRESS: 进度缓慢
     * LOW_SCORE: 成绩低下
     * INACTIVE: 不活跃
     * HIGH_FAILURE_RATE: 高失败率
     */
    private String issueType;
    
    /**
     * 问题严重程度
     * HIGH, MEDIUM, LOW
     */
    private String severity;
    
    /**
     * 当前学习进度（0-100）
     */
    private Integer currentProgress;
    
    /**
     * 平均得分
     */
    private Double averageScore;
    
    /**
     * 最后活跃时间
     */
    private LocalDateTime lastActiveTime;
    
    /**
     * 落后天数
     */
    private Integer daysBehind;
    
    /**
     * 薄弱知识点列表
     */
    private List<String> weakKnowledgePoints;
    
    /**
     * 问题描述
     */
    private String description;
    
    /**
     * 建议措施
     */
    private List<String> recommendations;
}
