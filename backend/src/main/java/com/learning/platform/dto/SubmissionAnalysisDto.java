package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 实验报告分析结果DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionAnalysisDto {
    
    /**
     * 提交ID
     */
    private String submissionId;
    
    /**
     * 实验标题
     */
    private String experimentTitle;
    
    /**
     * 学生姓名
     */
    private String studentName;
    
    /**
     * 总体评分
     */
    private ScoreSummary scoreSummary;
    
    /**
     * 各评分项详情
     */
    private List<RubricItemScore> rubricScores;
    
    /**
     * AI分析结果
     */
    private AIAnalysis aiAnalysis;
    
    /**
     * 教师评价
     */
    private TeacherReview teacherReview;
    
    /**
     * 改进建议
     */
    private List<Suggestion> suggestions;
    
    /**
     * 评分总结
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScoreSummary {
        /**
         * AI评分
         */
        private Double aiScore;
        
        /**
         * 教师最终评分
         */
        private Double finalScore;
        
        /**
         * 满分
         */
        private Integer maxScore;
        
        /**
         * 得分率
         */
        private Double scoreRate;
        
        /**
         * 评分等级 (优秀/良好/及格/不及格)
         */
        private String grade;
    }
    
    /**
     * 评分项得分
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RubricItemScore {
        /**
         * 评分项名称
         */
        private String name;
        
        /**
         * 评分项描述
         */
        private String description;
        
        /**
         * 权重
         */
        private Integer weight;
        
        /**
         * 得分
         */
        private Double score;
        
        /**
         * 满分
         */
        private Double maxScore;
        
        /**
         * 得分率
         */
        private Double scoreRate;
        
        /**
         * 评价标准
         */
        private String criteria;
    }
    
    /**
     * AI分析结果
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AIAnalysis {
        /**
         * 总体评价
         */
        private String overallFeedback;
        
        /**
         * 优点
         */
        private List<String> strengths;
        
        /**
         * 不足
         */
        private List<String> weaknesses;
        
        /**
         * 关键词分析
         */
        private Map<String, Integer> keywords;
    }
    
    /**
     * 教师评价
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TeacherReview {
        /**
         * 教师姓名
         */
        private String teacherName;
        
        /**
         * 评语
         */
        private String feedback;
        
        /**
         * 评阅时间
         */
        private String reviewedAt;
    }
    
    /**
     * 改进建议
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Suggestion {
        /**
         * 建议类型 (优先级: high/medium/low)
         */
        private String priority;
        
        /**
         * 建议内容
         */
        private String content;
        
        /**
         * 相关评分项
         */
        private String relatedRubric;
    }
}
