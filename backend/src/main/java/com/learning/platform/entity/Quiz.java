package com.learning.platform.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 测验实体类 (Quiz Entity)
 * 
 * 该类表示在线测验，包含测验的基本信息、题目列表、
 * 评分规则和答题限制等配置。
 * 
 * This class represents online quizzes, containing basic quiz
 * information, question list, grading rules, and answer restrictions.
 * 
 * 功能说明 (Features):
 * - 存储测验基本信息（标题、描述等）
 * - 管理测验题目列表
 * - 配置时间限制和及格分数
 * - 控制重试次数和答案显示
 * 
 * 验证: 需求 3.1 - 在线测验系统
 * Validation: Requirement 3.1 - Online Quiz System
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Entity
@Table(name = "quizzes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Quiz {

    /**
     * 测验唯一标识符 (Quiz unique identifier)
     * 使用UUID自动生成
     * Auto-generated UUID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 测验标题 (Quiz title)
     * 测验的名称，用于显示和搜索
     * Name of quiz for display and search
     */
    @Column(nullable = false, length = 255)
    private String title;

    /**
     * 测验描述 (Quiz description)
     * 测验内容和要求的说明
     * Description of quiz content and requirements
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * 关联的章节ID (Associated chapter ID)
     * 测验所属的章节
     * Chapter that this quiz belongs to
     */
    @Column(name = "chapter_id", nullable = false)
    private String chapterId;

    /**
     * 测验题目列表 (Quiz question list)
     * 一对多关系，按排序索引升序排列
     * One-to-many relationship, ordered by order index ascending
     */
    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderIndex ASC")
    @Builder.Default
    private List<Question> questions = new ArrayList<>();

    // ==================== 测验配置 (Quiz Configuration) ====================

    /**
     * 时间限制 (Time limit)
     * 答题时间限制（分钟），null表示不限时
     * Time limit for answering (minutes), null means no limit
     */
    @Column(name = "time_limit")
    private Integer timeLimit;

    /**
     * 及格分数 (Passing score)
     * 达到此分数视为通过测验
     * Score required to pass the quiz
     */
    @Column(name = "passing_score")
    @Builder.Default
    private Integer passingScore = 60;

    /**
     * 总分 (Total score)
     * 测验的满分值
     * Maximum score of the quiz
     */
    @Column(name = "total_score")
    @Builder.Default
    private Integer totalScore = 100;

    /**
     * 是否允许重复答题 (Allow retry)
     * true表示可以多次答题
     * true means multiple attempts are allowed
     */
    @Column(name = "allow_retry")
    @Builder.Default
    private Boolean allowRetry = true;

    /**
     * 最大尝试次数 (Max attempts)
     * 允许的最大答题次数，null表示不限制
     * Maximum number of attempts allowed, null means unlimited
     */
    @Column(name = "max_attempts")
    private Integer maxAttempts;

    /**
     * 是否显示正确答案 (Show answers)
     * 答题后是否显示正确答案和解析
     * Whether to show correct answers and explanations after answering
     */
    @Column(name = "show_answers")
    @Builder.Default
    private Boolean showAnswers = true;

    /**
     * 是否启用 (Enabled status)
     * false表示测验已禁用，学生无法访问
     * false means quiz is disabled, students cannot access
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean enabled = true;

    // ==================== 时间戳 (Timestamps) ====================

    /**
     * 创建时间 (Creation timestamp)
     * 记录测验创建的时间
     * Records when quiz was created
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间 (Update timestamp)
     * 记录测验最后更新的时间
     * Records when quiz was last updated
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ==================== 辅助方法 (Helper Methods) ====================

    /**
     * 添加题目 (Add question)
     * 
     * 向测验添加题目，并建立双向关联。
     * Adds question to quiz and establishes bidirectional relationship.
     * 
     * @param question 要添加的题目 (Question to add)
     */
    public void addQuestion(Question question) {
        questions.add(question);
        question.setQuiz(this);
    }

    /**
     * 移除题目 (Remove question)
     * 
     * 从测验移除题目，并解除双向关联。
     * Removes question from quiz and breaks bidirectional relationship.
     * 
     * @param question 要移除的题目 (Question to remove)
     */
    public void removeQuestion(Question question) {
        questions.remove(question);
        question.setQuiz(null);
    }
}
