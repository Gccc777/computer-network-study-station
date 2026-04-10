package com.learning.platform.entity;

import com.learning.platform.enums.DifficultyLevel;
import com.learning.platform.enums.ExperimentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 实验任务实体类 (Experiment Entity)
 * 
 * 该类表示系统中的虚拟实验任务，是实践教学的核心组件。
 * 支持AI智能评分、教师复查、富文本报告提交等功能。
 * 
 * This class represents virtual experiment tasks in the system and is a core
 * component of practical teaching. Supports AI grading, teacher review,
 * and rich-text report submission.
 * 
 * 功能说明 (Features):
 * - 存储实验基本信息（标题、描述、指导书等）
 * - 管理实验与提交的一对多关系
 * - 支持AI自动评分和教师手动复查
 * - 配置评分标准和截止日期
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Entity
@Table(name = "experiments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Experiment {

    /**
     * 实验唯一标识符 (Experiment unique identifier)
     * 使用UUID自动生成，确保全局唯一性
     * Auto-generated UUID to ensure global uniqueness
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 实验标题 (Experiment title)
     * 实验的显示名称，不能为空，最大长度255字符
     * Display name of the experiment, cannot be null, max 255 characters
     */
    @Column(nullable = false, length = 255)
    private String title;

    /**
     * 实验描述 (Experiment description)
     * 实验的简要介绍和目标说明
     * Brief introduction and objective description of the experiment
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * 实验指导书内容 (Instruction content)
     * 详细的实验步骤和操作指南，支持富文本格式(HTML)
     * Detailed experiment steps and operation guide, supports rich text (HTML)
     */
    @Column(name = "instruction_content", columnDefinition = "LONGTEXT")
    private String instructionContent;

    /**
     * 实验指导书附件URL (Instruction attachment URL)
     * 可选的PDF或其他格式的指导书附件下载链接
     * Optional download link for PDF or other format instruction attachments
     */
    @Column(name = "instruction_attachment")
    private String instructionAttachment;

    /**
     * 所属课程ID (Course ID)
     * 实验所属的课程标识符
     * Identifier of the course this experiment belongs to
     */
    @Column(name = "course_id", nullable = false)
    private String courseId;

    /**
     * 关联章节ID (Chapter ID)
     * 实验关联的具体章节，可选
     * Specific chapter this experiment is associated with, optional
     */
    @Column(name = "chapter_id")
    private String chapterId;

    /**
     * 创建教师ID (Teacher ID)
     * 创建该实验任务的教师用户ID
     * ID of the teacher who created this experiment task
     */
    @Column(name = "teacher_id", nullable = false)
    private String teacherId;

    /**
     * 难度级别 (Difficulty level)
     * 实验的难度等级：BEGINNER(初级)、INTERMEDIATE(中级)、ADVANCED(高级)
     * Difficulty level: BEGINNER, INTERMEDIATE, ADVANCED
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty_level")
    @Builder.Default
    private DifficultyLevel difficultyLevel = DifficultyLevel.INTERMEDIATE;

    /**
     * 实验状态 (Experiment status)
     * 实验的发布状态：DRAFT(草稿)、PUBLISHED(已发布)、CLOSED(已关闭)
     * Publication status: DRAFT, PUBLISHED, CLOSED
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ExperimentStatus status = ExperimentStatus.DRAFT;

    /**
     * 预计完成时间 (Estimated completion time)
     * 完成实验预计需要的分钟数
     * Estimated minutes needed to complete the experiment
     */
    @Column(name = "estimated_minutes")
    private Integer estimatedMinutes;

    /**
     * 满分分数 (Maximum score)
     * 实验的满分值，默认为100分
     * Maximum score for the experiment, default is 100
     */
    @Column(name = "max_score")
    @Builder.Default
    private Integer maxScore = 100;

    /**
     * 截止日期 (Deadline)
     * 实验报告提交的截止时间
     * Deadline for experiment report submission
     */
    @Column(name = "deadline")
    private LocalDateTime deadline;

    /**
     * 是否启用AI评分 (AI grading enabled)
     * true表示启用AI自动评分，false表示仅人工评分
     * true enables AI auto-grading, false means manual grading only
     */
    @Column(name = "ai_grading_enabled")
    @Builder.Default
    private Boolean aiGradingEnabled = true;

    /**
     * 评分标准 (Grading rubric)
     * JSON格式存储的评分标准，包含各评分维度和权重
     * Grading criteria stored in JSON format, including dimensions and weights
     * 
     * 示例格式 (Example format):
     * {
     *   "purpose": {"weight": 20, "description": "实验目的理解"},
     *   "procedure": {"weight": 30, "description": "实验步骤完整性"},
     *   "analysis": {"weight": 30, "description": "结果分析准确性"},
     *   "conclusion": {"weight": 20, "description": "总结与思考"}
     * }
     */
    @Column(name = "grading_rubric", columnDefinition = "TEXT")
    private String gradingRubric;

    /**
     * 实验模板内容 (Template content)
     * 提供给学生的报告模板，帮助学生按照规范格式撰写报告
     * Report template provided to students for standardized report writing
     */
    @Column(name = "template_content", columnDefinition = "TEXT")
    private String templateContent;

    /**
     * 排序顺序 (Sort order)
     * 用于在实验列表中的显示顺序，数值越小越靠前
     * Display order in experiment list, smaller values appear first
     */
    @Column(name = "order_index")
    @Builder.Default
    private Integer orderIndex = 0;

    /**
     * 实验提交列表 (Experiment submissions list)
     * 学生提交的所有实验报告
     * 使用级联操作，删除实验时自动删除所有提交
     * All experiment reports submitted by students
     * Uses cascade operations, deleting experiment will delete all submissions
     */
    @OneToMany(mappedBy = "experiment", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ExperimentSubmission> submissions = new ArrayList<>();

    /**
     * 创建时间 (Creation timestamp)
     * 记录实验创建的时间，自动生成且不可更新
     * Records when the experiment was created, auto-generated and immutable
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间 (Update timestamp)
     * 记录实验信息最后更新的时间，每次更新自动刷新
     * Records when experiment info was last updated, auto-refreshed on each update
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * 添加提交 (Add submission)
     * 向实验中添加一个新的学生提交，并建立双向关联
     * Adds a new student submission to the experiment and establishes bidirectional association
     * 
     * @param submission 要添加的提交 (Submission to add)
     */
    public void addSubmission(ExperimentSubmission submission) {
        submissions.add(submission);
        submission.setExperiment(this);
    }

    /**
     * 移除提交 (Remove submission)
     * 从实验中移除一个提交，并解除双向关联
     * Removes a submission from the experiment and breaks bidirectional association
     * 
     * @param submission 要移除的提交 (Submission to remove)
     */
    public void removeSubmission(ExperimentSubmission submission) {
        submissions.remove(submission);
        submission.setExperiment(null);
    }
}
