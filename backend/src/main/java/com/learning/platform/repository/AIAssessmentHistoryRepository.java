package com.learning.platform.repository;

import com.learning.platform.entity.AIAssessmentHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * AI评测历史记录仓库
 */
@Repository
public interface AIAssessmentHistoryRepository extends JpaRepository<AIAssessmentHistory, String> {

    /**
     * 根据提交ID查找评测历史
     */
    List<AIAssessmentHistory> findBySubmissionIdOrderByAssessedAtDesc(String submissionId);

    /**
     * 根据提交ID查找最新的评测记录
     */
    Optional<AIAssessmentHistory> findFirstBySubmissionIdOrderByAssessedAtDesc(String submissionId);

    /**
     * 根据学生ID查找评测历史
     */
    Page<AIAssessmentHistory> findByStudentIdOrderByAssessedAtDesc(String studentId, Pageable pageable);

    /**
     * 根据实验ID查找评测历史
     */
    Page<AIAssessmentHistory> findByExperimentIdOrderByAssessedAtDesc(String experimentId, Pageable pageable);

    /**
     * 统计某实验的评测次数
     */
    long countByExperimentId(String experimentId);

    /**
     * 统计某实验的成功评测次数
     */
    long countByExperimentIdAndIsSuccessTrue(String experimentId);

    /**
     * 获取某实验的平均分
     */
    @Query("SELECT AVG(h.score) FROM AIAssessmentHistory h WHERE h.experimentId = :experimentId AND h.isSuccess = true")
    Double getAverageScoreByExperimentId(String experimentId);

    /**
     * 获取某时间段内的评测记录
     */
    List<AIAssessmentHistory> findByAssessedAtBetween(LocalDateTime start, LocalDateTime end);

    /**
     * 获取失败的评测记录
     */
    Page<AIAssessmentHistory> findByIsSuccessFalseOrderByAssessedAtDesc(Pageable pageable);
}
