package com.learning.platform.repository;

import com.learning.platform.entity.ScoreHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 评分历史记录仓库
 */
@Repository
public interface ScoreHistoryRepository extends JpaRepository<ScoreHistory, String> {

    /**
     * 根据提交ID查找评分历史
     */
    List<ScoreHistory> findBySubmissionIdOrderByCreatedAtDesc(String submissionId);

    /**
     * 根据操作人ID查找评分历史
     */
    List<ScoreHistory> findByOperatorIdOrderByCreatedAtDesc(String operatorId);

    /**
     * 根据操作类型查找评分历史
     */
    List<ScoreHistory> findByActionTypeOrderByCreatedAtDesc(String actionType);

    /**
     * 统计某提交的评分调整次数
     */
    long countBySubmissionId(String submissionId);
}
