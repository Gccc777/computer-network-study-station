package com.learning.platform.repository;

import com.learning.platform.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 测验数据访问接口
 */
@Repository
public interface QuizRepository extends JpaRepository<Quiz, String> {

    /**
     * 根据章节ID查找测验
     */
    List<Quiz> findByChapterId(String chapterId);

    /**
     * 根据章节ID查找启用的测验
     */
    List<Quiz> findByChapterIdAndEnabledTrue(String chapterId);

    /**
     * 查找测验及其题目
     */
    @Query("SELECT DISTINCT q FROM Quiz q LEFT JOIN FETCH q.questions WHERE q.id = :quizId")
    Optional<Quiz> findByIdWithQuestions(@Param("quizId") String quizId);

    /**
     * 根据章节ID统计测验数量
     */
    long countByChapterId(String chapterId);

    /**
     * 查找章节的所有测验及其题目
     */
    @Query("SELECT DISTINCT q FROM Quiz q LEFT JOIN FETCH q.questions WHERE q.chapterId = :chapterId AND q.enabled = true")
    List<Quiz> findByChapterIdWithQuestions(@Param("chapterId") String chapterId);
}
