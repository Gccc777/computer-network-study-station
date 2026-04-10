package com.learning.platform.service;

import com.learning.platform.dto.*;
import com.learning.platform.entity.*;
import com.learning.platform.enums.ContentType;
import com.learning.platform.exception.BusinessException;
import com.learning.platform.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 内容服务类 - 支持富媒体内容管理
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ContentService {

    private final ContentRepository contentRepository;
    private final ChapterRepository chapterRepository;

    /**
     * 创建内容
     */
    @Transactional
    public ContentDto createContent(String chapterId, CreateContentRequest request) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new BusinessException("章节不存在: " + chapterId));

        validateContentRequest(request);

        Integer maxOrderIndex = contentRepository.findMaxOrderIndexByChapterId(chapterId);
        int orderIndex = request.getOrderIndex() != null ? request.getOrderIndex() : 
                (maxOrderIndex != null ? maxOrderIndex + 1 : 0);

        Content content = Content.builder()
                .title(request.getTitle())
                .contentType(request.getContentType())
                .chapter(chapter)
                .textContent(request.getTextContent())
                .mediaUrl(request.getMediaUrl())
                .mediaOriginalName(request.getMediaOriginalName())
                .mediaSize(request.getMediaSize())
                .mediaMimeType(request.getMediaMimeType())
                .description(request.getDescription())
                .orderIndex(orderIndex)
                .durationMinutes(request.getDurationMinutes())
                .required(request.getRequired() != null ? request.getRequired() : true)
                .metadata(request.getMetadata())
                .build();

        Content savedContent = contentRepository.save(content);
        log.info("Created content: {} for chapter: {}", savedContent.getId(), chapterId);
        return convertToContentDto(savedContent);
    }

    /**
     * 获取内容详情
     */
    @Transactional(readOnly = true)
    public ContentDto getContent(String contentId) {
        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new BusinessException("内容不存在: " + contentId));
        return convertToContentDto(content);
    }

    /**
     * 获取章节的所有内容
     */
    @Transactional(readOnly = true)
    public List<ContentDto> getContentsByChapter(String chapterId) {
        List<Content> contents = contentRepository.findByChapterIdOrderByOrderIndexAsc(chapterId);
        return contents.stream().map(this::convertToContentDto).collect(Collectors.toList());
    }

    /**
     * 获取章节的特定类型内容
     */
    @Transactional(readOnly = true)
    public List<ContentDto> getContentsByChapterAndType(String chapterId, ContentType contentType) {
        List<Content> contents = contentRepository.findByChapterIdAndContentType(chapterId, contentType);
        return contents.stream().map(this::convertToContentDto).collect(Collectors.toList());
    }

    /**
     * 获取章节的必修内容
     */
    @Transactional(readOnly = true)
    public List<ContentDto> getRequiredContents(String chapterId) {
        List<Content> contents = contentRepository.findByChapterIdAndRequiredTrueOrderByOrderIndexAsc(chapterId);
        return contents.stream().map(this::convertToContentDto).collect(Collectors.toList());
    }

    /**
     * 更新内容
     */
    @Transactional
    public ContentDto updateContent(String contentId, CreateContentRequest request) {
        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new BusinessException("内容不存在: " + contentId));

        if (request.getTitle() != null) content.setTitle(request.getTitle());
        if (request.getContentType() != null) content.setContentType(request.getContentType());
        if (request.getTextContent() != null) content.setTextContent(request.getTextContent());
        if (request.getMediaUrl() != null) content.setMediaUrl(request.getMediaUrl());
        if (request.getMediaOriginalName() != null) content.setMediaOriginalName(request.getMediaOriginalName());
        if (request.getMediaSize() != null) content.setMediaSize(request.getMediaSize());
        if (request.getMediaMimeType() != null) content.setMediaMimeType(request.getMediaMimeType());
        if (request.getDescription() != null) content.setDescription(request.getDescription());
        if (request.getOrderIndex() != null) content.setOrderIndex(request.getOrderIndex());
        if (request.getDurationMinutes() != null) content.setDurationMinutes(request.getDurationMinutes());
        if (request.getRequired() != null) content.setRequired(request.getRequired());
        if (request.getMetadata() != null) content.setMetadata(request.getMetadata());

        Content savedContent = contentRepository.save(content);
        log.info("Updated content: {}", contentId);
        return convertToContentDto(savedContent);
    }

    /**
     * 删除内容
     */
    @Transactional
    public void deleteContent(String contentId) {
        if (!contentRepository.existsById(contentId)) {
            throw new BusinessException("内容不存在: " + contentId);
        }
        contentRepository.deleteById(contentId);
        log.info("Deleted content: {}", contentId);
    }

    /**
     * 获取章节总学习时长
     */
    @Transactional(readOnly = true)
    public Integer getChapterTotalDuration(String chapterId) {
        Integer totalDuration = contentRepository.sumDurationByChapterId(chapterId);
        return totalDuration != null ? totalDuration : 0;
    }

    /**
     * 验证内容请求
     */
    private void validateContentRequest(CreateContentRequest request) {
        ContentType type = request.getContentType();
        
        // 文本类型内容需要textContent
        if (type == ContentType.TEXT || type == ContentType.CODE || type == ContentType.FORMULA) {
            if (request.getTextContent() == null || request.getTextContent().isBlank()) {
                throw new BusinessException("文本类型内容需要提供textContent");
            }
        }
        
        // 媒体类型内容需要mediaUrl
        if (type == ContentType.PPT || type == ContentType.IMAGE || type == ContentType.VIDEO || 
            type == ContentType.AUDIO || type == ContentType.PDF) {
            if (request.getMediaUrl() == null || request.getMediaUrl().isBlank()) {
                throw new BusinessException("媒体类型内容需要提供mediaUrl");
            }
        }
    }

    /**
     * 转换为ContentDto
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
}
