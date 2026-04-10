package com.learning.platform.repository;

import com.learning.platform.entity.WrongQuestion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 错题本数据访问接口
 */
@Repository
public interface WrongQuestionRepository extends JpaRepository<WrongQuestion, String> {

    /**
     * 根据用户ID查找错题(未掌握的)
     */
    List<WrongQuestion> findByUserIdAndMasteredFalseOrderByLastWrongAtDesc(String userId);

    /**
     * 根据用户ID分页查找错题
     */
    Page<WrongQuestion> findByUserIdAndMasteredFalse(String userId, Pageable pageable);

    /**
     * 根据用户ID和题目ID查找错题记录
     */
    Optional<WrongQuestion> findByUserIdAndQuestionId(String userId, String questionId);

    /**
     * 根据用户ID和测验ID查找错题
     */
    List<WrongQuestion> findByUserIdAndQuizIdAndMasteredFalse(String userId, String quizId);

    /**
     * 统计用户的错题数量
     */
    long countByUserIdAndMasteredFalse(String userId);

    /**
     * 统计用户已掌握的错题数量
     */
    long countByUserIdAndMasteredTrue(String userId);

    /**
     * 查找用户错误次数最多的题目
     */
    @Query("SELECT wq FROM WrongQuestion wq WHERE wq.userId = :userId AND wq.mastered = false ORDER BY wq.wrongCount DESC")
    List<WrongQuestion> findMostWrongQuestions(@Param("userId") String userId, Pageable pageable);

    /**
     * 根据用户ID查找所有错题(包括已掌握的)
     */
    Page<WrongQuestion> findByUserId(String userId, Pageable pageable);
}
