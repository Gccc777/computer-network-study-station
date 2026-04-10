package com.learning.platform.repository;

import com.learning.platform.entity.Content;
import com.learning.platform.enums.ContentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 内容数据访问接口
 */
@Repository
public interface ContentRepository extends JpaRepository<Content, String> {

    /**
     * 根据章节ID查找内容(按顺序排列)
     */
    List<Content> findByChapterIdOrderByOrderIndexAsc(String chapterId);

    /**
     * 根据章节ID和内容类型查找内容
     */
    List<Content> findByChapterIdAndContentType(String chapterId, ContentType contentType);

    /**
     * 根据章节ID统计内容数量
     */
    long countByChapterId(String chapterId);

    /**
     * 查找章节中的必修内容
     */
    List<Content> findByChapterIdAndRequiredTrueOrderByOrderIndexAsc(String chapterId);

    /**
     * 获取章节中最大的排序索引
     */
    @Query("SELECT MAX(c.orderIndex) FROM Content c WHERE c.chapter.id = :chapterId")
    Integer findMaxOrderIndexByChapterId(@Param("chapterId") String chapterId);

    /**
     * 根据内容类型统计数量
     */
    @Query("SELECT c.contentType, COUNT(c) FROM Content c WHERE c.chapter.id = :chapterId GROUP BY c.contentType")
    List<Object[]> countContentsByType(@Param("chapterId") String chapterId);

    /**
     * 计算章节总学习时长
     */
    @Query("SELECT SUM(c.durationMinutes) FROM Content c WHERE c.chapter.id = :chapterId")
    Integer sumDurationByChapterId(@Param("chapterId") String chapterId);

    /**
     * 查找课程的所有内容
     */
    @Query("SELECT c FROM Content c WHERE c.chapter.course.id = :courseId ORDER BY c.chapter.orderIndex ASC, c.orderIndex ASC")
    List<Content> findByCourseId(@Param("courseId") String courseId);
}
