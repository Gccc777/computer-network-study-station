package com.learning.platform.repository;

import com.learning.platform.entity.QuizAttempt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 测验答题记录数据访问接口
 */
@Repository
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, String> {

    /**
     * 根据用户ID和测验ID查找答题记录
     */
    List<QuizAttempt> findByUserIdAndQuizIdOrderByCreatedAtDesc(String userId, String quizId);

    /**
     * 根据用户ID查找所有答题记录
     */
    Page<QuizAttempt> findByUserId(String userId, Pageable pageable);

    /**
     * 根据测验ID查找所有答题记录
     */
    Page<QuizAttempt> findByQuizId(String quizId, Pageable pageable);

    /**
     * 统计用户在某测验的尝试次数
     */
    long countByUserIdAndQuizId(String userId, String quizId);

    /**
     * 查找用户在某测验的最高分记录
     */
    @Query("SELECT qa FROM QuizAttempt qa WHERE qa.userId = :userId AND qa.quizId = :quizId ORDER BY qa.score DESC LIMIT 1")
    Optional<QuizAttempt> findBestAttempt(@Param("userId") String userId, @Param("quizId") String quizId);

    /**
     * 查找用户在某测验的最近一次记录
     */
    @Query("SELECT qa FROM QuizAttempt qa WHERE qa.userId = :userId AND qa.quizId = :quizId ORDER BY qa.createdAt DESC LIMIT 1")
    Optional<QuizAttempt> findLatestAttempt(@Param("userId") String userId, @Param("quizId") String quizId);

    /**
     * 查找答题记录及其答案
     */
    @Query("SELECT DISTINCT qa FROM QuizAttempt qa LEFT JOIN FETCH qa.answers WHERE qa.id = :attemptId")
    Optional<QuizAttempt> findByIdWithAnswers(@Param("attemptId") String attemptId);

    /**
     * 统计测验的平均分
     */
    @Query("SELECT AVG(qa.score) FROM QuizAttempt qa WHERE qa.quizId = :quizId")
    Double calculateAverageScore(@Param("quizId") String quizId);

    /**
     * 统计测验的通过率
     */
    @Query("SELECT COUNT(qa) * 1.0 / (SELECT COUNT(qa2) FROM QuizAttempt qa2 WHERE qa2.quizId = :quizId) FROM QuizAttempt qa WHERE qa.quizId = :quizId AND qa.passed = true")
    Double calculatePassRate(@Param("quizId") String quizId);
}
