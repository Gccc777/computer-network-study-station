package com.learning.platform.repository;

import com.learning.platform.entity.Discussion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 讨论区数据访问接口
 */
@Repository
public interface DiscussionRepository extends JpaRepository<Discussion, String> {

    /**
     * 根据章节ID查找讨论帖(按置顶和创建时间排序)
     */
    @Query("SELECT d FROM Discussion d WHERE d.chapterId = :chapterId ORDER BY d.pinned DESC, d.createdAt DESC")
    Page<Discussion> findByChapterId(@Param("chapterId") String chapterId, Pageable pageable);

    /**
     * 根据章节ID查找讨论帖列表
     */
    List<Discussion> findByChapterIdOrderByPinnedDescCreatedAtDesc(String chapterId);

    /**
     * 根据作者ID查找讨论帖
     */
    Page<Discussion> findByAuthorId(String authorId, Pageable pageable);

    /**
     * 查找讨论帖及其评论
     */
    @Query("SELECT DISTINCT d FROM Discussion d LEFT JOIN FETCH d.comments WHERE d.id = :discussionId")
    Optional<Discussion> findByIdWithComments(@Param("discussionId") String discussionId);

    /**
     * 根据章节ID统计讨论帖数量
     */
    long countByChapterId(String chapterId);

    /**
     * 查找未解决的问题
     */
    Page<Discussion> findByChapterIdAndResolvedFalse(String chapterId, Pageable pageable);

    /**
     * 搜索讨论帖
     */
    @Query("SELECT d FROM Discussion d WHERE d.chapterId = :chapterId AND (d.title LIKE %:keyword% OR d.content LIKE %:keyword%)")
    Page<Discussion> searchInChapter(@Param("chapterId") String chapterId, @Param("keyword") String keyword, Pageable pageable);

    /**
     * 查找热门讨论(按浏览量排序)
     */
    @Query("SELECT d FROM Discussion d WHERE d.chapterId = :chapterId ORDER BY d.viewCount DESC")
    List<Discussion> findPopularDiscussions(@Param("chapterId") String chapterId, Pageable pageable);
}
