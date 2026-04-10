package com.learning.platform.enums;

/**
 * 难度级别枚举 (Difficulty Level Enumeration)
 * 
 * 定义课程内容、实验任务和知识点的难度等级。
 * 用于个性化学习路径推荐和内容分级展示。
 * 
 * Defines difficulty levels for course content, experiment tasks, and knowledge points.
 * Used for personalized learning path recommendations and content grading display.
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
public enum DifficultyLevel {
    
    /**
     * 初级难度 (Beginner Level)
     * 
     * 适合刚开始学习的学生，内容基础易懂。
     * 预计学习时间较短，概念相对简单。
     * 
     * Suitable for students just starting to learn, content is basic and easy to understand.
     * Expected learning time is shorter, concepts are relatively simple.
     */
    BEGINNER,
    
    /**
     * 中级难度 (Intermediate Level)
     * 
     * 适合有一定基础的学生，需要综合运用知识。
     * 包含一定的实践操作和分析思考。
     * 
     * Suitable for students with some foundation, requires comprehensive knowledge application.
     * Includes practical operations and analytical thinking.
     */
    INTERMEDIATE,
    
    /**
     * 高级难度 (Advanced Level)
     * 
     * 适合基础扎实的学生，内容深入复杂。
     * 需要较强的分析能力和创新思维。
     * 
     * Suitable for students with solid foundation, content is deep and complex.
     * Requires strong analytical skills and innovative thinking.
     */
    ADVANCED
}
