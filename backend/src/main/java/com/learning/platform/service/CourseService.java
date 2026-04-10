package com.learning.platform.service;

import com.learning.platform.dto.*;
import com.learning.platform.entity.*;
import com.learning.platform.enums.CourseStatus;
import com.learning.platform.enums.ModuleType;
import com.learning.platform.exception.BusinessException;
import com.learning.platform.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 课程服务类 (Course Service)
 * 
 * 该服务类提供课程管理的核心业务逻辑，包括课程的创建、更新、发布、删除，
 * 以及课程查询和搜索等功能。
 * 
 * This service class provides core business logic for course management,
 * including course creation, update, publishing, deletion, and course
 * querying and searching.
 * 
 * 主要功能 (Main Features):
 * - 课程CRUD操作 (Course CRUD operations)
 * - 课程发布管理 (Course publishing management)
 * - 按模块类型查询课程 (Query courses by module type)
 * - 课程搜索 (Course search)
 * 
 * 验证: 需求 2.0 - 课程管理
 * Validation: Requirement 2.0 - Course Management
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CourseService {

    // ==================== 依赖注入 (Dependency Injection) ====================
    
    /** 课程数据仓库 (Course repository) */
    private final CourseRepository courseRepository;
    
    /** 章节数据仓库 (Chapter repository) */
    private final ChapterRepository chapterRepository;
    
    /** 内容数据仓库 (Content repository) */
    private final ContentRepository contentRepository;
    
    /** 用户数据仓库 (User repository) */
    private final UserRepository userRepository;
    
    /** 用户学习进度数据仓库 (User learning progress repository) */
    private final UserLearningProgressRepository progressRepository;

    // ==================== 课程管理 (Course Management) ====================

    /**
     * 创建课程 (Create Course)
     * 
     * 创建新的课程，初始状态为草稿(DRAFT)。
     * Creates a new course with initial status as DRAFT.
     * 
     * @param request 创建课程请求 (Create course request)
     * @param instructorId 讲师ID (Instructor ID)
     * @return 创建的课程DTO (Created course DTO)
     */
    @Transactional
    @CacheEvict(value = "courses", allEntries = true)
    public CourseDto createCourse(CreateCourseRequest request, String instructorId) {
        // 构建课程实体 (Build course entity)
        Course course = Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .coverImage(request.getCoverImage())
                .moduleType(request.getModuleType())
                .instructorId(instructorId)
                .estimatedHours(request.getEstimatedHours())
                .orderIndex(request.getOrderIndex() != null ? request.getOrderIndex() : 0)
                .status(CourseStatus.DRAFT)
                .build();

        Course savedCourse = courseRepository.save(course);
        log.info("Created course: {} by instructor: {}", savedCourse.getId(), instructorId);
        return convertToCourseDto(savedCourse);
    }

    /**
     * 获取课程详情 (Get Course Details)
     * 
     * 获取课程的完整信息，包括所有章节。
     * Gets complete course information including all chapters.
     * 
     * @param courseId 课程ID (Course ID)
     * @return 课程DTO (Course DTO)
     * @throws BusinessException 当课程不存在时 (When course not found)
     */
    @Cacheable(value = "courses", key = "#courseId")
    @Transactional(readOnly = true)
    public CourseDto getCourse(String courseId) {
        Course course = courseRepository.findByIdWithChapters(courseId)
                .orElseThrow(() -> new BusinessException("课程不存在: " + courseId));
        return convertToCourseDto(course);
    }

    /**
     * 按模块类型获取课程列表 (Get Courses by Module Type)
     * 
     * 获取指定模块类型下所有已发布的课程。
     * Gets all published courses under specified module type.
     * 
     * @param moduleType 模块类型 (Module type)
     * @return 课程列表 (List of courses)
     */
    @Transactional(readOnly = true)
    public List<CourseDto> getCoursesByModuleType(ModuleType moduleType) {
        List<Course> courses = courseRepository.findByModuleTypeAndStatus(moduleType, CourseStatus.PUBLISHED);
        return courses.stream().map(this::convertToCourseDto).collect(Collectors.toList());
    }

    /**
     * 获取已发布的课程列表 (Get Published Courses)
     * 
     * 获取所有已发布的课程，按排序索引升序排列。
     * Gets all published courses, ordered by order index ascending.
     * 
     * @return 课程列表 (List of courses)
     */
    @Transactional(readOnly = true)
    public List<CourseDto> getPublishedCourses() {
        List<Course> courses = courseRepository.findByStatusOrderByOrderIndexAsc(CourseStatus.PUBLISHED);
        return courses.stream().map(this::convertToCourseDto).collect(Collectors.toList());
    }

    /**
     * 搜索课程 (Search Courses)
     * 
     * 根据关键词搜索课程，支持分页。
     * Searches courses by keyword with pagination support.
     * 
     * @param keyword 搜索关键词 (Search keyword)
     * @param pageable 分页参数 (Pagination parameters)
     * @return 分页课程列表 (Paginated course list)
     */
    @Transactional(readOnly = true)
    public Page<CourseDto> searchCourses(String keyword, Pageable pageable) {
        return courseRepository.searchCourses(keyword, pageable).map(this::convertToCourseDto);
    }

    /**
     * 更新课程 (Update Course)
     * 
     * 更新课程信息，只更新非空字段。
     * Updates course information, only updates non-null fields.
     * 
     * @param courseId 课程ID (Course ID)
     * @param request 更新请求 (Update request)
     * @return 更新后的课程DTO (Updated course DTO)
     * @throws BusinessException 当课程不存在时 (When course not found)
     */
    @Transactional
    public CourseDto updateCourse(String courseId, CreateCourseRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new BusinessException("课程不存在: " + courseId));

        // 更新非空字段 (Update non-null fields)
        if (request.getTitle() != null) course.setTitle(request.getTitle());
        if (request.getDescription() != null) course.setDescription(request.getDescription());
        if (request.getCoverImage() != null) course.setCoverImage(request.getCoverImage());
        if (request.getModuleType() != null) course.setModuleType(request.getModuleType());
        if (request.getEstimatedHours() != null) course.setEstimatedHours(request.getEstimatedHours());
        if (request.getOrderIndex() != null) course.setOrderIndex(request.getOrderIndex());

        Course savedCourse = courseRepository.save(course);
        log.info("Updated course: {}", courseId);
        return convertToCourseDto(savedCourse);
    }

    /**
     * 发布课程 (Publish Course)
     * 
     * 将课程状态从草稿改为已发布。
     * Changes course status from draft to published.
     * 
     * @param courseId 课程ID (Course ID)
     * @return 发布后的课程DTO (Published course DTO)
     * @throws BusinessException 当课程不存在时 (When course not found)
     */
    @Transactional
    public CourseDto publishCourse(String courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new BusinessException("课程不存在: " + courseId));
        course.setStatus(CourseStatus.PUBLISHED);
        Course savedCourse = courseRepository.save(course);
        log.info("Published course: {}", courseId);
        return convertToCourseDto(savedCourse);
    }

    /**
     * 删除课程 (Delete Course)
     * 
     * 删除指定的课程及其所有章节和内容。
     * Deletes specified course and all its chapters and contents.
     * 
     * @param courseId 课程ID (Course ID)
     * @throws BusinessException 当课程不存在时 (When course not found)
     */
    @Transactional
    public void deleteCourse(String courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new BusinessException("课程不存在: " + courseId);
        }
        courseRepository.deleteById(courseId);
        log.info("Deleted course: {}", courseId);
    }

    // ==================== 转换方法 (Conversion Methods) ====================

    /**
     * 转换为CourseDto (Convert to CourseDto)
     * 
     * 将课程实体转换为DTO对象，包含讲师信息和章节列表。
     * Converts course entity to DTO object with instructor info and chapter list.
     * 
     * @param course 课程实体 (Course entity)
     * @return 课程DTO (Course DTO)
     */
    private CourseDto convertToCourseDto(Course course) {
        // 获取讲师名称 (Get instructor name)
        String instructorName = userRepository.findById(course.getInstructorId())
                .map(user -> user.getFirstName() + " " + user.getLastName())
                .orElse("Unknown");

        return CourseDto.builder()
                .id(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .coverImage(course.getCoverImage())
                .moduleType(course.getModuleType())
                .status(course.getStatus())
                .instructorId(course.getInstructorId())
                .instructorName(instructorName)
                .estimatedHours(course.getEstimatedHours())
                .orderIndex(course.getOrderIndex())
                .chapterCount(course.getChapters() != null ? course.getChapters().size() : 0)
                .chapters(course.getChapters() != null ? 
                        course.getChapters().stream().map(this::convertToChapterDto).collect(Collectors.toList()) : null)
                .createdAt(course.getCreatedAt())
                .updatedAt(course.getUpdatedAt())
                .build();
    }

    /**
     * 转换为ChapterDto (Convert to ChapterDto)
     * 
     * 将章节实体转换为DTO对象。
     * Converts chapter entity to DTO object.
     * 
     * @param chapter 章节实体 (Chapter entity)
     * @return 章节DTO (Chapter DTO)
     */
    private ChapterDto convertToChapterDto(Chapter chapter) {
        return ChapterDto.builder()
                .id(chapter.getId())
                .title(chapter.getTitle())
                .description(chapter.getDescription())
                .courseId(chapter.getCourse() != null ? chapter.getCourse().getId() : null)
                .knowledgeNodeId(chapter.getKnowledgeNodeId())
                .orderIndex(chapter.getOrderIndex())
                .estimatedMinutes(chapter.getEstimatedMinutes())
                .requiresPrevious(chapter.getRequiresPrevious())
                .contentCount(chapter.getContents() != null ? chapter.getContents().size() : 0)
                .createdAt(chapter.getCreatedAt())
                .updatedAt(chapter.getUpdatedAt())
                .build();
    }
}
