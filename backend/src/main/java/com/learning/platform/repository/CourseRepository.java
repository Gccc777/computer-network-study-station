package com.learning.platform.repository;

import com.learning.platform.entity.Course;
import com.learning.platform.enums.CourseStatus;
import com.learning.platform.enums.ModuleType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 课程数据访问接口
 */
@Repository
public interface CourseRepository extends JpaRepository<Course, String> {

    /**
     * 根据模块类型查找课程
     */
    List<Course> findByModuleType(ModuleType moduleType);

    /**
     * 根据状态查找课程
     */
    List<Course> findByStatus(CourseStatus status);

    /**
     * 根据模块类型和状态查找课程
     */
    List<Course> findByModuleTypeAndStatus(ModuleType moduleType, CourseStatus status);

    /**
     * 根据教师ID查找课程
     */
    List<Course> findByInstructorId(String instructorId);

    /**
     * 根据教师ID分页查找课程
     */
    Page<Course> findByInstructorId(String instructorId, Pageable pageable);

    /**
     * 查找已发布的课程
     */
    List<Course> findByStatusOrderByOrderIndexAsc(CourseStatus status);

    /**
     * 根据标题模糊搜索课程
     */
    @Query("SELECT c FROM Course c WHERE c.title LIKE %:keyword% OR c.description LIKE %:keyword%")
    Page<Course> searchCourses(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 查找课程及其章节
     */
    @Query("SELECT DISTINCT c FROM Course c LEFT JOIN FETCH c.chapters WHERE c.id = :courseId")
    Optional<Course> findByIdWithChapters(@Param("courseId") String courseId);

    /**
     * 统计各模块类型的课程数量
     */
    @Query("SELECT c.moduleType, COUNT(c) FROM Course c GROUP BY c.moduleType")
    List<Object[]> countCoursesByModuleType();

    /**
     * 统计各状态的课程数量
     */
    @Query("SELECT c.status, COUNT(c) FROM Course c GROUP BY c.status")
    List<Object[]> countCoursesByStatus();
}
