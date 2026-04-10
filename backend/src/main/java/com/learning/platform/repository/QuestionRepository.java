package com.learning.platform.repository;

import com.learning.platform.entity.Question;
import com.learning.platform.enums.QuestionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 题目数据访问接口
 */
@Repository
public interface QuestionRepository extends JpaRepository<Question, String> {

    /**
     * 根据测验ID查找题目(按顺序排列)
     */
    List<Question> findByQuizIdOrderByOrderIndexAsc(String quizId);

    /**
     * 根据测验ID和题目类型查找题目
     */
    List<Question> findByQuizIdAndQuestionType(String quizId, QuestionType questionType);

    /**
     * 根据测验ID统计题目数量
     */
    long countByQuizId(String quizId);

    /**
     * 根据知识点ID查找题目
     */
    List<Question> findByKnowledgeNodeId(String knowledgeNodeId);

    /**
     * 获取测验中最大的排序索引
     */
    @Query("SELECT MAX(q.orderIndex) FROM Question q WHERE q.quiz.id = :quizId")
    Integer findMaxOrderIndexByQuizId(@Param("quizId") String quizId);

    /**
     * 计算测验总分
     */
    @Query("SELECT SUM(q.score) FROM Question q WHERE q.quiz.id = :quizId")
    Integer sumScoreByQuizId(@Param("quizId") String quizId);

    /**
     * 根据难度级别查找题目
     */
    List<Question> findByQuizIdAndDifficultyLevel(String quizId, Integer difficultyLevel);
}
