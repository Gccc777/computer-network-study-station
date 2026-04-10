package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 知识点掌握度数据传输对象
 * Knowledge Point Mastery Data Transfer Object
 * 
 * 用于展示班级或个人对特定知识点的掌握情况
 * Used to display class or individual mastery of specific knowledge points
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgePointMasteryDto {
    
    /**
     * 知识点ID
     */
    private String knowledgePointId;
    
    /**
     * 知识点名称
     */
    private String knowledgePointName;
    
    /**
     * 掌握度百分比（0-100）
     */
    private Double masteryPercentage;
    
    /**
     * 已掌握学生数
     */
    private Integer masteredStudents;
    
    /**
     * 学习中学生数
     */
    private Integer learningStudents;
    
    /**
     * 未开始学生数
     */
    private Integer notStartedStudents;
    
    /**
     * 平均得分
     */
    private Double averageScore;
    
    /**
     * 平均学习时长（分钟）
     */
    private Integer averageLearningTime;
    
    /**
     * 难度等级
     */
    private String difficultyLevel;
}
