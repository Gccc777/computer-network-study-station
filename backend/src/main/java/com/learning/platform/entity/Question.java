package com.learning.platform.entity;

import com.learning.platform.enums.QuestionType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 题目实体类
 */
@Entity
@Table(name = "questions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 所属测验
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Quiz quiz;

    /**
     * 题目类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "question_type", nullable = false)
    private QuestionType questionType;

    /**
     * 题目内容
     */
    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    /**
     * 选项列表(JSON格式存储)
     * 格式: [{"key": "A", "value": "选项内容"}, ...]
     */
    @Column(columnDefinition = "JSON")
    private String options;

    /**
     * 正确答案
     * 单选题: "A"
     * 多选题: "A,B,C"
     * 判断题: "true" 或 "false"
     * 填空题: "答案1|答案2" (多个可接受答案用|分隔)
     * 简答题: 参考答案
     */
    @Column(name = "correct_answer", nullable = false, columnDefinition = "TEXT")
    private String correctAnswer;

    /**
     * 答案解析
     */
    @Column(columnDefinition = "TEXT")
    private String explanation;

    /**
     * 题目分值
     */
    @Column(nullable = false)
    @Builder.Default
    private Integer score = 10;

    /**
     * 排序顺序
     */
    @Column(name = "order_index")
    @Builder.Default
    private Integer orderIndex = 0;

    /**
     * 关联的知识点ID
     */
    @Column(name = "knowledge_node_id")
    private String knowledgeNodeId;

    /**
     * 难度级别(1-5)
     */
    @Column(name = "difficulty_level")
    @Builder.Default
    private Integer difficultyLevel = 3;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
