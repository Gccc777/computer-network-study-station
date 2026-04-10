package com.learning.platform.repository;

import com.learning.platform.entity.GradingRubricTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 评分标准模板仓库
 */
@Repository
public interface GradingRubricTemplateRepository extends JpaRepository<GradingRubricTemplate, String> {

    /**
     * 根据创建者ID查找模板
     */
    List<GradingRubricTemplate> findByCreatorIdOrderByCreatedAtDesc(String creatorId);

    /**
     * 查找系统默认模板
     */
    List<GradingRubricTemplate> findByIsSystemDefaultTrueOrderByNameAsc();

    /**
     * 查找公开模板
     */
    Page<GradingRubricTemplate> findByIsPublicTrueOrderByUsageCountDesc(Pageable pageable);

    /**
     * 查找教师可用的模板(自己的 + 公开的 + 系统默认的)
     */
    @Query("SELECT t FROM GradingRubricTemplate t WHERE t.creatorId = :teacherId OR t.isPublic = true OR t.isSystemDefault = true ORDER BY t.usageCount DESC")
    List<GradingRubricTemplate> findAvailableTemplates(String teacherId);

    /**
     * 根据课程类型查找模板
     */
    List<GradingRubricTemplate> findByCourseTypeAndIsPublicTrueOrderByUsageCountDesc(String courseType);

    /**
     * 搜索模板
     */
    @Query("SELECT t FROM GradingRubricTemplate t WHERE (t.name LIKE %:keyword% OR t.description LIKE %:keyword%) AND (t.creatorId = :teacherId OR t.isPublic = true OR t.isSystemDefault = true)")
    Page<GradingRubricTemplate> searchTemplates(String keyword, String teacherId, Pageable pageable);
}
