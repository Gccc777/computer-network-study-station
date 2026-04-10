package com.learning.platform.repository;

import com.learning.platform.entity.SubmissionVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 提交版本历史数据访问接口
 */
@Repository
public interface SubmissionVersionRepository extends JpaRepository<SubmissionVersion, String> {

    /**
     * 根据提交ID查找所有版本
     */
    List<SubmissionVersion> findBySubmissionIdOrderByVersionDesc(String submissionId);

    /**
     * 根据提交ID和版本号查找
     */
    Optional<SubmissionVersion> findBySubmissionIdAndVersion(String submissionId, Integer version);

    /**
     * 获取最新版本号
     */
    Optional<SubmissionVersion> findFirstBySubmissionIdOrderByVersionDesc(String submissionId);

    /**
     * 删除提交的所有版本
     */
    void deleteBySubmissionId(String submissionId);
}
