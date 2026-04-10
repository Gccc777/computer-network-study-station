package com.learning.platform.repository;

import com.learning.platform.entity.ExperimentSubmission;
import com.learning.platform.enums.SubmissionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 实验提交数据访问接口
 */
@Repository
public interface ExperimentSubmissionRepository extends JpaRepository<ExperimentSubmission, String> {

    /**
     * 根据实验ID查找所有提交
     */
    List<ExperimentSubmission> findByExperimentIdOrderBySubmittedAtDesc(String experimentId);

    /**
     * 根据实验ID分页查找提交
     */
    Page<ExperimentSubmission> findByExperimentId(String experimentId, Pageable pageable);

    /**
     * 根据学生ID查找所有提交
     */
    List<ExperimentSubmission> findByStudentIdOrderByCreatedAtDesc(String studentId);

    /**
     * 根据学生ID分页查找提交
     */
    Page<ExperimentSubmission> findByStudentId(String studentId, Pageable pageable);

    /**
     * 根据实验ID和学生ID查找提交
     */
    Optional<ExperimentSubmission> findByExperimentIdAndStudentId(String experimentId, String studentId);

    /**
     * 根据实验ID和学生ID查找最新版本提交
     */
    @Query("SELECT s FROM ExperimentSubmission s WHERE s.experiment.id = :experimentId AND s.studentId = :studentId ORDER BY s.version DESC")
    List<ExperimentSubmission> findLatestByExperimentIdAndStudentId(
            @Param("experimentId") String experimentId, 
            @Param("studentId") String studentId);

    /**
     * 根据状态查找提交
     */
    List<ExperimentSubmission> findByStatusOrderBySubmittedAtAsc(SubmissionStatus status);

    /**
     * 根据实验ID和状态查找提交
     */
    List<ExperimentSubmission> findByExperimentIdAndStatus(String experimentId, SubmissionStatus status);

    /**
     * 查找提交及其附件
     */
    @Query("SELECT DISTINCT s FROM ExperimentSubmission s LEFT JOIN FETCH s.attachments WHERE s.id = :submissionId")
    Optional<ExperimentSubmission> findByIdWithAttachments(@Param("submissionId") String submissionId);

    /**
     * 查找提交及其实验和附件（用于AI评分）
     */
    @Query("SELECT DISTINCT s FROM ExperimentSubmission s " +
           "LEFT JOIN FETCH s.experiment e " +
           "LEFT JOIN FETCH s.attachments " +
           "WHERE s.id = :submissionId")
    Optional<ExperimentSubmission> findByIdWithExperimentAndAttachments(@Param("submissionId") String submissionId);

    /**
     * 统计实验的提交数量
     */
    long countByExperimentId(String experimentId);

    /**
     * 统计学生的提交数量
     */
    long countByStudentId(String studentId);

    /**
     * 统计实验中已评分的提交数量
     */
    @Query("SELECT COUNT(s) FROM ExperimentSubmission s WHERE s.experiment.id = :experimentId AND s.finalScore IS NOT NULL")
    long countGradedByExperimentId(@Param("experimentId") String experimentId);

    /**
     * 计算实验的平均分
     */
    @Query("SELECT AVG(s.finalScore) FROM ExperimentSubmission s WHERE s.experiment.id = :experimentId AND s.finalScore IS NOT NULL")
    Double calculateAverageScoreByExperimentId(@Param("experimentId") String experimentId);
}
