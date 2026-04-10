package com.learning.platform.repository;

import com.learning.platform.entity.Experiment;
import com.learning.platform.enums.ExperimentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 实验数据访问接口
 */
@Repository
public interface ExperimentRepository extends JpaRepository<Experiment, String> {

    /**
     * 根据课程ID查找实验
     */
    List<Experiment> findByCourseIdOrderByOrderIndexAsc(String courseId);

    /**
     * 根据课程ID和状态查找实验
     */
    List<Experiment> findByCourseIdAndStatusOrderByOrderIndexAsc(String courseId, ExperimentStatus status);

    /**
     * 根据章节ID查找实验
     */
    List<Experiment> findByChapterIdOrderByOrderIndexAsc(String chapterId);

    /**
     * 根据教师ID查找实验
     */
    List<Experiment> findByTeacherIdOrderByCreatedAtDesc(String teacherId);

    /**
     * 根据教师ID分页查找实验
     */
    Page<Experiment> findByTeacherId(String teacherId, Pageable pageable);

    /**
     * 根据状态查找实验
     */
    List<Experiment> findByStatusOrderByCreatedAtDesc(ExperimentStatus status);

    /**
     * 根据标题模糊搜索实验
     */
    @Query("SELECT e FROM Experiment e WHERE e.title LIKE %:keyword% OR e.description LIKE %:keyword%")
    Page<Experiment> searchExperiments(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 查找实验及其提交
     */
    @Query("SELECT DISTINCT e FROM Experiment e LEFT JOIN FETCH e.submissions WHERE e.id = :experimentId")
    Optional<Experiment> findByIdWithSubmissions(@Param("experimentId") String experimentId);

    /**
     * 统计课程下的实验数量
     */
    long countByCourseId(String courseId);

    /**
     * 统计教师创建的实验数量
     */
    long countByTeacherId(String teacherId);
}
