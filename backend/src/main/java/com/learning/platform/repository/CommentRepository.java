package com.learning.platform.repository;

import com.learning.platform.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 评论数据访问接口
 */
@Repository
public interface CommentRepository extends JpaRepository<Comment, String> {

    /**
     * 根据讨论帖ID查找评论(按创建时间排序)
     */
    List<Comment> findByDiscussionIdAndParentIdIsNullOrderByCreatedAtAsc(String discussionId);

    /**
     * 根据讨论帖ID分页查找评论
     */
    Page<Comment> findByDiscussionIdAndParentIdIsNull(String discussionId, Pageable pageable);

    /**
     * 根据父评论ID查找回复
     */
    List<Comment> findByParentIdOrderByCreatedAtAsc(String parentId);

    /**
     * 根据作者ID查找评论
     */
    Page<Comment> findByAuthorId(String authorId, Pageable pageable);

    /**
     * 根据讨论帖ID统计评论数量
     */
    long countByDiscussionId(String discussionId);

    /**
     * 查找最佳答案
     */
    Optional<Comment> findByDiscussionIdAndIsBestAnswerTrue(String discussionId);

    /**
     * 查找教师认可的评论
     */
    List<Comment> findByDiscussionIdAndTeacherApprovedTrue(String discussionId);

    /**
     * 查找用户在某讨论帖的评论
     */
    List<Comment> findByDiscussionIdAndAuthorId(String discussionId, String authorId);

    /**
     * 统计用户的评论数量
     */
    long countByAuthorId(String authorId);

    /**
     * 查找热门评论(按点赞数排序)
     */
    @Query("SELECT c FROM Comment c WHERE c.discussion.id = :discussionId ORDER BY c.likeCount DESC")
    List<Comment> findPopularComments(@Param("discussionId") String discussionId, Pageable pageable);
}
