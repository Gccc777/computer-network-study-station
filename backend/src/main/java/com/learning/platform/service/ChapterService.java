package com.learning.platform.service;

import com.learning.platform.dto.*;
import com.learning.platform.entity.*;
import com.learning.platform.exception.BusinessException;
import com.learning.platform.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 章节服务类 (Chapter Service)
 * 
 * 该服务类提供章节管理的核心业务逻辑，包括章节的创建、更新、删除，
 * 以及章节内容管理和学习进度跟踪等功能。
 * 
 * This service class provides core business logic for chapter management,
 * including chapter creation, update, deletion, content management,
 * and learning progress tracking.
 * 
 * 主要功能 (Main Features):
 * - 章节CRUD操作 (Chapter CRUD operations)
 * - 章节内容管理 (Chapter content management)
 * - 章节导航（上一章/下一章）(Chapter navigation - previous/next)
 * - 学习进度记录与查询 (Learning progress recording and querying)
 * 
 * 验证: 需求 2.1 - 章节内容展示
 * Validation: Requirement 2.1 - Chapter Content Display
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ChapterService {

    // ==================== 依赖注入 (Dependency Injection) ====================
    
    /** 章节数据仓库 (Chapter repository) */
    private final ChapterRepository chapterRepository;
    
    /** 课程数据仓库 (Course repository) */
    private final CourseRepository courseRepository;
    
    /** 内容数据仓库 (Content repository) */
    private final ContentRepository contentRepository;
    
    /** 用户学习进度数据仓库 (User learning progress repository) */
    private final UserLearningProgressRepository progressRepository;

    // ==================== 章节管理 (Chapter Management) ====================

    /**
     * 创建章节 (Create Chapter)
     * 
     * 在指定课程下创建新的章节。自动计算排序索引。
     * Creates a new chapter under specified course. Auto-calculates order index.
     * 
     * 默认设置 (Default Settings):
     * - 需要完成前置章节: 是 (Requires previous: yes)
     * 
     * @param courseId 课程ID (Course ID)
     * @param request 创建章节请求 (Create chapter request)
     * @return 创建的章节DTO (Created chapter DTO)
     * @throws BusinessException 当课程不存在时 (When course not found)
     */
    @Transactional
    public ChapterDto createChapter(String courseId, CreateChapterRequest request) {
        // 验证课程存在 (Validate course exists)
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new BusinessException("课程不存在: " + courseId));

        // 计算排序索引 (Calculate order index)
        Integer maxOrderIndex = chapterRepository.findMaxOrderIndexByCourseId(courseId);
        int orderIndex = request.getOrderIndex() != null ? request.getOrderIndex() : 
                (maxOrderIndex != null ? maxOrderIndex + 1 : 0);

        // 构建章节实体 (Build chapter entity)
        Chapter chapter = Chapter.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .course(course)
                .knowledgeNodeId(request.getKnowledgeNodeId())
                .orderIndex(orderIndex)
                .estimatedMinutes(request.getEstimatedMinutes())
                .requiresPrevious(request.getRequiresPrevious() != null ? request.getRequiresPrevious() : true)
                .build();

        Chapter savedChapter = chapterRepository.save(chapter);
        log.info("Created chapter: {} for course: {}", savedChapter.getId(), courseId);
        return convertToChapterDto(savedChapter);
    }

    /**
     * 获取章节详情(包含内容) (Get Chapter with Contents)
     * 
     * 获取章节的完整信息，包括所有学习内容。
     * Gets complete chapter information including all learning contents.
     * 
     * @param chapterId 章节ID (Chapter ID)
     * @return 章节DTO (Chapter DTO)
     * @throws BusinessException 当章节不存在时 (When chapter not found)
     */
    @Transactional(readOnly = true)
    public ChapterDto getChapterWithContents(String chapterId) {
        Chapter chapter = chapterRepository.findByIdWithContents(chapterId)
                .orElseThrow(() -> new BusinessException("章节不存在: " + chapterId));
        return convertToChapterDtoWithContents(chapter);
    }

    /**
     * 获取课程的所有章节 (Get Chapters by Course)
     * 
     * 获取指定课程下的所有章节，按排序索引升序排列。
     * Gets all chapters under specified course, ordered by order index ascending.
     * 
     * @param courseId 课程ID (Course ID)
     * @return 章节列表 (List of chapters)
     */
    @Transactional(readOnly = true)
    public List<ChapterDto> getChaptersByCourse(String courseId) {
        List<Chapter> chapters = chapterRepository.findByCourseIdOrderByOrderIndexAsc(courseId);
        return chapters.stream().map(this::convertToChapterDto).collect(Collectors.toList());
    }

    /**
     * 获取课程的所有章节(包含内容) (Get Chapters by Course with Contents)
     * 
     * 获取指定课程下的所有章节，包括每个章节的学习内容。
     * Gets all chapters under specified course, including learning contents for each chapter.
     * 
     * @param courseId 课程ID (Course ID)
     * @return 章节列表 (List of chapters)
     */
    @Transactional(readOnly = true)
    public List<ChapterDto> getChaptersByCourseWithContents(String courseId) {
        List<Chapter> chapters = chapterRepository.findByCourseIdWithContents(courseId);
        return chapters.stream().map(this::convertToChapterDtoWithContents).collect(Collectors.toList());
    }

    /**
     * 更新章节 (Update Chapter)
     * 
     * 更新章节的信息，只更新非空字段。
     * Updates chapter information, only updates non-null fields.
     * 
     * @param chapterId 章节ID (Chapter ID)
     * @param request 更新请求 (Update request)
     * @return 更新后的章节DTO (Updated chapter DTO)
     * @throws BusinessException 当章节不存在时 (When chapter not found)
     */
    @Transactional
    public ChapterDto updateChapter(String chapterId, CreateChapterRequest request) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new BusinessException("章节不存在: " + chapterId));

        // 更新非空字段 (Update non-null fields)
        if (request.getTitle() != null) chapter.setTitle(request.getTitle());
        if (request.getDescription() != null) chapter.setDescription(request.getDescription());
        if (request.getKnowledgeNodeId() != null) chapter.setKnowledgeNodeId(request.getKnowledgeNodeId());
        if (request.getOrderIndex() != null) chapter.setOrderIndex(request.getOrderIndex());
        if (request.getEstimatedMinutes() != null) chapter.setEstimatedMinutes(request.getEstimatedMinutes());
        if (request.getRequiresPrevious() != null) chapter.setRequiresPrevious(request.getRequiresPrevious());

        Chapter savedChapter = chapterRepository.save(chapter);
        log.info("Updated chapter: {}", chapterId);
        return convertToChapterDto(savedChapter);
    }

    /**
     * 删除章节 (Delete Chapter)
     * 
     * 删除指定的章节及其所有内容。
     * Deletes specified chapter and all its contents.
     * 
     * @param chapterId 章节ID (Chapter ID)
     * @throws BusinessException 当章节不存在时 (When chapter not found)
     */
    @Transactional
    public void deleteChapter(String chapterId) {
        if (!chapterRepository.existsById(chapterId)) {
            throw new BusinessException("章节不存在: " + chapterId);
        }
        chapterRepository.deleteById(chapterId);
        log.info("Deleted chapter: {}", chapterId);
    }

    // ==================== 章节导航 (Chapter Navigation) ====================

    /**
     * 获取下一章节 (Get Next Chapter)
     * 
     * 获取当前章节的下一个章节，用于章节导航。
     * Gets the next chapter after current chapter for navigation.
     * 
     * @param chapterId 当前章节ID (Current chapter ID)
     * @return 下一章节DTO，如果没有则返回null (Next chapter DTO, null if none)
     * @throws BusinessException 当章节不存在时 (When chapter not found)
     */
    @Transactional(readOnly = true)
    public ChapterDto getNextChapter(String chapterId) {
        Chapter currentChapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new BusinessException("章节不存在: " + chapterId));
        
        return chapterRepository.findNextChapter(
                currentChapter.getCourse().getId(), 
                currentChapter.getOrderIndex()
        ).map(this::convertToChapterDto).orElse(null);
    }

    /**
     * 获取上一章节 (Get Previous Chapter)
     * 
     * 获取当前章节的上一个章节，用于章节导航。
     * Gets the previous chapter before current chapter for navigation.
     * 
     * @param chapterId 当前章节ID (Current chapter ID)
     * @return 上一章节DTO，如果没有则返回null (Previous chapter DTO, null if none)
     * @throws BusinessException 当章节不存在时 (When chapter not found)
     */
    @Transactional(readOnly = true)
    public ChapterDto getPreviousChapter(String chapterId) {
        Chapter currentChapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new BusinessException("章节不存在: " + chapterId));
        
        return chapterRepository.findPreviousChapter(
                currentChapter.getCourse().getId(), 
                currentChapter.getOrderIndex()
        ).map(this::convertToChapterDto).orElse(null);
    }

    // ==================== 学习进度管理 (Learning Progress Management) ====================

    /**
     * 记录章节学习进度 (Record Chapter Progress)
     * 
     * 记录用户在某章节的学习进度，包括完成百分比和学习时长。
     * Records user's learning progress on a chapter, including completion percentage and time spent.
     * 
     * 业务规则 (Business Rules):
     * - 进度最大值为100% (Max progress is 100%)
     * - 学习时长累加 (Time spent is accumulated)
     * - 进度达到100%时标记为已完成 (Marked as completed when progress reaches 100%)
     * 
     * @param userId 用户ID (User ID)
     * @param chapterId 章节ID (Chapter ID)
     * @param progress 学习进度百分比 (Learning progress percentage)
     * @param timeSpent 本次学习时长(秒) (Time spent this session in seconds)
     * @throws BusinessException 当章节不存在时 (When chapter not found)
     */
    @Transactional
    public void recordChapterProgress(String userId, String chapterId, Integer progress, Integer timeSpent) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new BusinessException("章节不存在: " + chapterId));

        // 确定节点ID (Determine node ID)
        String nodeId = chapter.getKnowledgeNodeId();
        if (nodeId == null) {
            nodeId = "chapter_" + chapterId;
        }

        // 获取或创建学习进度记录 (Get or create learning progress record)
        UserLearningProgress learningProgress = progressRepository
                .findByUserIdAndNodeId(userId, nodeId)
                .orElse(UserLearningProgress.builder()
                        .userId(userId)
                        .nodeId(nodeId)
                        .progress(0)
                        .timeSpent(0)
                        .completed(false)
                        .build());

        // 更新进度信息 (Update progress info)
        learningProgress.setProgress(Math.min(progress, 100));  // 进度不超过100% (Progress capped at 100%)
        learningProgress.setTimeSpent(learningProgress.getTimeSpent() + timeSpent);  // 累加学习时长 (Accumulate time spent)
        learningProgress.setLastAccessed(LocalDateTime.now());
        learningProgress.setCompleted(progress >= 100);  // 100%时标记完成 (Mark completed at 100%)

        progressRepository.save(learningProgress);
        log.info("Recorded progress for user: {} on chapter: {}, progress: {}%", userId, chapterId, progress);
    }

    /**
     * 获取用户章节学习进度 (Get User Chapter Progress)
     * 
     * 获取用户在指定章节的学习进度信息。
     * Gets user's learning progress information for specified chapter.
     * 
     * @param userId 用户ID (User ID)
     * @param chapterId 章节ID (Chapter ID)
     * @return 学习进度DTO (Learning progress DTO)
     * @throws BusinessException 当章节不存在时 (When chapter not found)
     */
    @Transactional(readOnly = true)
    public UserLearningProgressDto getChapterProgress(String userId, String chapterId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new BusinessException("章节不存在: " + chapterId));

        // 确定节点ID (Determine node ID)
        String nodeId = chapter.getKnowledgeNodeId();
        if (nodeId == null) {
            nodeId = "chapter_" + chapterId;
        }

        // 返回进度或默认值 (Return progress or default)
        return progressRepository.findByUserIdAndNodeId(userId, nodeId)
                .map(this::convertToProgressDto)
                .orElse(UserLearningProgressDto.builder()
                        .userId(userId)
                        .nodeId(nodeId)
                        .progress(0)
                        .timeSpent(0)
                        .completed(false)
                        .build());
    }

    // ==================== 转换方法 (Conversion Methods) ====================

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

    /**
     * 转换为ChapterDto(包含内容) (Convert to ChapterDto with Contents)
     * 
     * 将章节实体转换为DTO对象，包含所有学习内容。
     * Converts chapter entity to DTO object with all learning contents.
     * 
     * @param chapter 章节实体 (Chapter entity)
     * @return 章节DTO (Chapter DTO)
     */
    private ChapterDto convertToChapterDtoWithContents(Chapter chapter) {
        ChapterDto dto = convertToChapterDto(chapter);
        if (chapter.getContents() != null) {
            dto.setContents(chapter.getContents().stream()
                    .map(this::convertToContentDto)
                    .collect(Collectors.toList()));
        }
        return dto;
    }

    /**
     * 转换为ContentDto (Convert to ContentDto)
     * 
     * 将内容实体转换为DTO对象。
     * Converts content entity to DTO object.
     * 
     * @param content 内容实体 (Content entity)
     * @return 内容DTO (Content DTO)
     */
    private ContentDto convertToContentDto(Content content) {
        return ContentDto.builder()
                .id(content.getId())
                .title(content.getTitle())
                .contentType(content.getContentType())
                .chapterId(content.getChapter() != null ? content.getChapter().getId() : null)
                .textContent(content.getTextContent())
                .mediaUrl(content.getMediaUrl())
                .mediaOriginalName(content.getMediaOriginalName())
                .mediaSize(content.getMediaSize())
                .mediaMimeType(content.getMediaMimeType())
                .description(content.getDescription())
                .orderIndex(content.getOrderIndex())
                .durationMinutes(content.getDurationMinutes())
                .required(content.getRequired())
                .metadata(content.getMetadata())
                .createdAt(content.getCreatedAt())
                .updatedAt(content.getUpdatedAt())
                .build();
    }

    /**
     * 转换为UserLearningProgressDto (Convert to UserLearningProgressDto)
     * 
     * 将学习进度实体转换为DTO对象。
     * Converts learning progress entity to DTO object.
     * 
     * @param progress 学习进度实体 (Learning progress entity)
     * @return 学习进度DTO (Learning progress DTO)
     */
    private UserLearningProgressDto convertToProgressDto(UserLearningProgress progress) {
        return UserLearningProgressDto.builder()
                .id(progress.getId())
                .userId(progress.getUserId())
                .nodeId(progress.getNodeId())
                .progress(progress.getProgress())
                .timeSpent(progress.getTimeSpent())
                .completed(progress.getCompleted())
                .lastAccessed(progress.getLastAccessed())
                .build();
    }
}
