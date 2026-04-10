package com.learning.platform.enums;

/**
 * 实验报告提交状态枚举 (Submission Status Enumeration)
 * 
 * 定义实验报告在评测流程中的各个状态。
 * 状态流转：DRAFT -> SUBMITTED -> AI_GRADING -> AI_GRADED -> TEACHER_REVIEWED
 * 
 * Defines the various states of experiment reports in the assessment process.
 * State flow: DRAFT -> SUBMITTED -> AI_GRADING -> AI_GRADED -> TEACHER_REVIEWED
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
public enum SubmissionStatus {
    
    /**
     * 草稿状态 (Draft Status)
     * 
     * 学生正在编辑报告，尚未正式提交。
     * 此状态下可以随时修改，不会触发AI评测。
     * 
     * Student is editing the report, not yet formally submitted.
     * Can be modified at any time, will not trigger AI assessment.
     */
    DRAFT,
    
    /**
     * 已提交状态 (Submitted Status)
     * 
     * 学生已正式提交报告，等待AI评测。
     * 提交后会自动触发AI评测流程。
     * 
     * Student has formally submitted the report, waiting for AI assessment.
     * AI assessment process is automatically triggered after submission.
     */
    SUBMITTED,
    
    /**
     * AI评分中状态 (AI Grading Status)
     * 
     * AI正在对报告进行评测。
     * 此状态为临时状态，评测完成后会自动转换。
     * 
     * AI is currently assessing the report.
     * This is a temporary status, will automatically transition after assessment.
     */
    AI_GRADING,
    
    /**
     * AI评分完成状态 (AI Graded Status)
     * 
     * AI评测已完成，等待教师复查。
     * 学生可以查看AI评分和改进建议。
     * 
     * AI assessment is complete, waiting for teacher review.
     * Student can view AI score and improvement suggestions.
     */
    AI_GRADED,
    
    /**
     * 教师已复查状态 (Teacher Reviewed Status)
     * 
     * 教师已完成复查，评分结果为最终结果。
     * 此状态下不能再进行AI重新评测。
     * 
     * Teacher has completed review, score is final.
     * AI reassessment is not allowed in this status.
     */
    TEACHER_REVIEWED,
    
    /**
     * 已退回修改状态 (Returned Status)
     * 
     * 教师退回报告要求学生修改。
     * 学生修改后可以重新提交。
     * 
     * Teacher returned the report for student revision.
     * Student can resubmit after making modifications.
     */
    RETURNED
}
