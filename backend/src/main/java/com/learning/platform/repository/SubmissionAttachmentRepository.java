package com.learning.platform.repository;

import com.learning.platform.entity.SubmissionAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 提交附件数据访问接口
 */
@Repository
public interface SubmissionAttachmentRepository extends JpaRepository<SubmissionAttachment, String> {

    /**
     * 根据提交ID查找所有附件
     */
    List<SubmissionAttachment> findBySubmissionId(String submissionId);

    /**
     * 根据存储文件名查找附件
     */
    SubmissionAttachment findByStoredName(String storedName);

    /**
     * 删除提交的所有附件
     */
    void deleteBySubmissionId(String submissionId);
}
