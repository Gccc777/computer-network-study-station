package com.learning.platform.repository;

import com.learning.platform.entity.Chapter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 章节数据访问接口
 */
@Repository
public interface ChapterRepository extends JpaRepository<Chapter, String> {

    /**
     * 根据课程ID查找章节(按顺序排列)
     */
    List<Chapter> findByCourseIdOrderByOrderIndexAsc(String courseId);

    /**
     * 根据课程ID统计章节数量
     */
    long countByCourseId(String courseId);

    /**
     * 根据知识节点ID查找章节
     */
    Optional<Chapter> findByKnowledgeNodeId(String knowledgeNodeId);

    /**
     * 查找章节及其内容
     */
    @Query("SELECT DISTINCT ch FROM Chapter ch LEFT JOIN FETCH ch.contents WHERE ch.id = :chapterId")
    Optional<Chapter> findByIdWithContents(@Param("chapterId") String chapterId);

    /**
     * 查找课程的所有章节及其内容
     */
    @Query("SELECT DISTINCT ch FROM Chapter ch LEFT JOIN FETCH ch.contents WHERE ch.course.id = :courseId ORDER BY ch.orderIndex ASC")
    List<Chapter> findByCourseIdWithContents(@Param("courseId") String courseId);

    /**
     * 查找指定章节的下一章节
     */
    @Query("SELECT ch FROM Chapter ch WHERE ch.course.id = :courseId AND ch.orderIndex > :currentIndex ORDER BY ch.orderIndex ASC LIMIT 1")
    Optional<Chapter> findNextChapter(@Param("courseId") String courseId, @Param("currentIndex") Integer currentIndex);

    /**
     * 查找指定章节的上一章节
     */
    @Query("SELECT ch FROM Chapter ch WHERE ch.course.id = :courseId AND ch.orderIndex < :currentIndex ORDER BY ch.orderIndex DESC LIMIT 1")
    Optional<Chapter> findPreviousChapter(@Param("courseId") String courseId, @Param("currentIndex") Integer currentIndex);

    /**
     * 获取课程中最大的排序索引
     */
    @Query("SELECT MAX(ch.orderIndex) FROM Chapter ch WHERE ch.course.id = :courseId")
    Integer findMaxOrderIndexByCourseId(@Param("courseId") String courseId);
}
