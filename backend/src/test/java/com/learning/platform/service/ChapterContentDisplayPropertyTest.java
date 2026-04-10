package com.learning.platform.service;

import com.learning.platform.dto.ChapterDto;
import com.learning.platform.dto.ContentDto;
import com.learning.platform.entity.Chapter;
import com.learning.platform.entity.Content;
import com.learning.platform.entity.Course;
import com.learning.platform.enums.ContentType;
import com.learning.platform.repository.ChapterRepository;
import com.learning.platform.repository.ContentRepository;
import com.learning.platform.repository.CourseRepository;
import com.learning.platform.repository.UserLearningProgressRepository;
import net.jqwik.api.*;
import net.jqwik.api.lifecycle.BeforeProperty;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 章节内容展示完整性属性测试
 * Feature: network-security-learning-platform, Property 7: 章节内容展示完整性
 * 验证: 需求 3.1
 * 
 * 需求 3.1: WHEN 学生选择章节 THEN THE Platform SHALL 展示富媒体内容包括PPT、图片和公式
 */
class ChapterContentDisplayPropertyTest {

    private ChapterRepository chapterRepository;
    private CourseRepository courseRepository;
    private ContentRepository contentRepository;
    private UserLearningProgressRepository progressRepository;
    private ChapterService chapterService;

    @BeforeProperty
    void setUp() {
        chapterRepository = Mockito.mock(ChapterRepository.class);
        courseRepository = Mockito.mock(CourseRepository.class);
        contentRepository = Mockito.mock(ContentRepository.class);
        progressRepository = Mockito.mock(UserLearningProgressRepository.class);

        chapterService = new ChapterService(
                chapterRepository,
                courseRepository,
                contentRepository,
                progressRepository
        );
    }

    /**
     * 属性 7: 章节内容展示完整性
     * 对于任何章节选择操作，系统应该展示包含PPT、图片和公式在内的完整富媒体内容
     * 
     * Feature: network-security-learning-platform, Property 7: 章节内容展示完整性
     * **验证: 需求 3.1**
     * 
     * 测试策略:
     * 1. 生成包含各种富媒体内容类型的章节
     * 2. 验证获取章节时返回所有内容
     * 3. 验证每种内容类型都能正确展示其特定属性
     */
    @Property(tries = 100)
    void chapterContentDisplayCompleteness(
            @ForAll("validChapterIds") String chapterId,
            @ForAll("richMediaContentSets") List<Content> contents
    ) {
        // Skip empty content sets
        if (contents.isEmpty()) {
            return;
        }

        // Create a mock course
        Course course = Course.builder()
                .id("course-001")
                .title("计算机网络与信息安全")
                .build();

        // Create a chapter with the generated contents
        Chapter chapter = Chapter.builder()
                .id(chapterId)
                .title("测试章节")
                .description("测试章节描述")
                .course(course)
                .orderIndex(1)
                .estimatedMinutes(60)
                .requiresPrevious(false)
                .contents(new ArrayList<>(contents))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Set chapter reference for all contents
        contents.forEach(content -> content.setChapter(chapter));

        // Mock repository to return the chapter with contents
        when(chapterRepository.findByIdWithContents(chapterId)).thenReturn(Optional.of(chapter));

        // ===== 验证需求 3.1: 选择章节展示富媒体内容 =====
        ChapterDto chapterDto = chapterService.getChapterWithContents(chapterId);

        // 1. 章节DTO应该包含基本信息
        assertThat(chapterDto).isNotNull();
        assertThat(chapterDto.getId()).isEqualTo(chapterId);
        assertThat(chapterDto.getTitle()).isNotNull().isNotEmpty();

        // 2. 章节应该包含所有内容
        assertThat(chapterDto.getContents()).isNotNull();
        assertThat(chapterDto.getContents()).hasSameSizeAs(contents);

        // 3. 验证每个内容项都正确展示
        for (int i = 0; i < contents.size(); i++) {
            Content originalContent = contents.get(i);
            ContentDto contentDto = chapterDto.getContents().get(i);

            // 基本属性验证
            assertThat(contentDto.getId()).isEqualTo(originalContent.getId());
            assertThat(contentDto.getTitle()).isEqualTo(originalContent.getTitle());
            assertThat(contentDto.getContentType()).isEqualTo(originalContent.getContentType());
            assertThat(contentDto.getOrderIndex()).isEqualTo(originalContent.getOrderIndex());

            // 根据内容类型验证特定属性
            verifyContentTypeSpecificProperties(originalContent, contentDto);
        }

        // 4. 验证富媒体内容类型的支持
        verifyRichMediaContentSupport(contents, chapterDto.getContents());

        // Reset mocks for next iteration
        Mockito.reset(chapterRepository);
    }

    /**
     * 验证内容类型特定属性
     */
    private void verifyContentTypeSpecificProperties(Content original, ContentDto dto) {
        ContentType type = original.getContentType();

        switch (type) {
            case TEXT:
            case CODE:
            case FORMULA:
                // 文本类型内容应该有textContent
                assertThat(dto.getTextContent())
                        .as("文本类型内容(%s)应该包含textContent", type)
                        .isEqualTo(original.getTextContent());
                break;

            case PPT:
            case IMAGE:
            case VIDEO:
            case AUDIO:
            case PDF:
                // 媒体类型内容应该有mediaUrl
                assertThat(dto.getMediaUrl())
                        .as("媒体类型内容(%s)应该包含mediaUrl", type)
                        .isEqualTo(original.getMediaUrl());
                // 媒体类型内容应该有媒体元信息
                if (original.getMediaOriginalName() != null) {
                    assertThat(dto.getMediaOriginalName())
                            .isEqualTo(original.getMediaOriginalName());
                }
                if (original.getMediaSize() != null) {
                    assertThat(dto.getMediaSize())
                            .isEqualTo(original.getMediaSize());
                }
                if (original.getMediaMimeType() != null) {
                    assertThat(dto.getMediaMimeType())
                            .isEqualTo(original.getMediaMimeType());
                }
                break;

            case INTERACTIVE:
                // 交互式内容可能同时有textContent和mediaUrl
                // 验证至少有一个内容源
                assertThat(dto.getTextContent() != null || dto.getMediaUrl() != null)
                        .as("交互式内容应该至少有textContent或mediaUrl")
                        .isTrue();
                break;
        }

        // 通用属性验证
        if (original.getDescription() != null) {
            assertThat(dto.getDescription()).isEqualTo(original.getDescription());
        }
        if (original.getDurationMinutes() != null) {
            assertThat(dto.getDurationMinutes()).isEqualTo(original.getDurationMinutes());
        }
        assertThat(dto.getRequired()).isEqualTo(original.getRequired());
    }

    /**
     * 验证富媒体内容类型支持
     * 确保系统能够正确处理PPT、图片和公式等富媒体内容
     */
    private void verifyRichMediaContentSupport(List<Content> originalContents, List<ContentDto> dtoContents) {
        // 统计原始内容中的富媒体类型
        Set<ContentType> originalRichMediaTypes = originalContents.stream()
                .map(Content::getContentType)
                .filter(this::isRichMediaType)
                .collect(Collectors.toSet());

        // 统计DTO中的富媒体类型
        Set<ContentType> dtoRichMediaTypes = dtoContents.stream()
                .map(ContentDto::getContentType)
                .filter(this::isRichMediaType)
                .collect(Collectors.toSet());

        // 验证所有富媒体类型都被正确展示
        assertThat(dtoRichMediaTypes)
                .as("所有富媒体内容类型都应该被正确展示")
                .containsExactlyInAnyOrderElementsOf(originalRichMediaTypes);
    }

    /**
     * 判断是否为富媒体类型(PPT、图片、公式等)
     */
    private boolean isRichMediaType(ContentType type) {
        return type == ContentType.PPT ||
               type == ContentType.IMAGE ||
               type == ContentType.FORMULA ||
               type == ContentType.VIDEO ||
               type == ContentType.PDF;
    }

    /**
     * Generator for valid chapter IDs
     */
    @Provide
    Arbitrary<String> validChapterIds() {
        return Arbitraries.strings()
                .withCharRange('a', 'z')
                .ofMinLength(5)
                .ofMaxLength(10)
                .map(s -> "chapter-" + s);
    }

    /**
     * Generator for rich media content sets
     * 生成包含各种富媒体内容类型的内容集合
     */
    @Provide
    Arbitrary<List<Content>> richMediaContentSets() {
        return Arbitraries.integers().between(1, 8).flatMap(contentCount -> {
            List<Arbitrary<Content>> contentArbitraries = new ArrayList<>();

            for (int i = 0; i < contentCount; i++) {
                final int index = i;
                contentArbitraries.add(generateContent(index));
            }

            return Combinators.combine(contentArbitraries).as(ArrayList::new);
        });
    }

    /**
     * Generate a single content item
     */
    private Arbitrary<Content> generateContent(int index) {
        return Arbitraries.of(ContentType.values()).flatMap(contentType -> {
            return Combinators.combine(
                    validContentTitles(),
                    validDescriptions(),
                    Arbitraries.integers().between(5, 30),
                    Arbitraries.of(true, false)
            ).as((title, description, duration, required) -> {
                Content.ContentBuilder builder = Content.builder()
                        .id("content-" + index + "-" + UUID.randomUUID().toString().substring(0, 8))
                        .title(title)
                        .contentType(contentType)
                        .description(description)
                        .orderIndex(index)
                        .durationMinutes(duration)
                        .required(required);

                // Set content based on type
                populateContentByType(builder, contentType, index);

                return builder.build();
            });
        });
    }

    /**
     * Populate content fields based on content type
     */
    private void populateContentByType(Content.ContentBuilder builder, ContentType type, int index) {
        switch (type) {
            case TEXT:
                builder.textContent("这是第" + index + "个文本内容，介绍网络安全的基本概念。");
                break;
            case CODE:
                builder.textContent("public class NetworkSecurity {\n    // 示例代码\n}");
                break;
            case FORMULA:
                builder.textContent("E = mc^2 或 \\sum_{i=1}^{n} x_i");
                break;
            case PPT:
                builder.mediaUrl("https://storage.example.com/ppt/lecture-" + index + ".pptx")
                       .mediaOriginalName("lecture-" + index + ".pptx")
                       .mediaSize(1024L * 1024 * (index + 1))
                       .mediaMimeType("application/vnd.openxmlformats-officedocument.presentationml.presentation");
                break;
            case IMAGE:
                builder.mediaUrl("https://storage.example.com/images/diagram-" + index + ".png")
                       .mediaOriginalName("diagram-" + index + ".png")
                       .mediaSize(512L * 1024 * (index + 1))
                       .mediaMimeType("image/png");
                break;
            case VIDEO:
                builder.mediaUrl("https://storage.example.com/videos/tutorial-" + index + ".mp4")
                       .mediaOriginalName("tutorial-" + index + ".mp4")
                       .mediaSize(50L * 1024 * 1024 * (index + 1))
                       .mediaMimeType("video/mp4");
                break;
            case AUDIO:
                builder.mediaUrl("https://storage.example.com/audio/lecture-" + index + ".mp3")
                       .mediaOriginalName("lecture-" + index + ".mp3")
                       .mediaSize(10L * 1024 * 1024 * (index + 1))
                       .mediaMimeType("audio/mpeg");
                break;
            case PDF:
                builder.mediaUrl("https://storage.example.com/pdf/document-" + index + ".pdf")
                       .mediaOriginalName("document-" + index + ".pdf")
                       .mediaSize(2L * 1024 * 1024 * (index + 1))
                       .mediaMimeType("application/pdf");
                break;
            case INTERACTIVE:
                builder.textContent("{\"type\": \"quiz\", \"questions\": []}")
                       .mediaUrl("https://interactive.example.com/module-" + index);
                break;
        }
    }

    /**
     * Generator for valid content titles
     */
    @Provide
    Arbitrary<String> validContentTitles() {
        return Arbitraries.of(
                "TCP/IP协议概述",
                "网络安全基础知识",
                "加密算法原理",
                "防火墙配置示例",
                "入侵检测系统介绍",
                "网络层协议详解",
                "传输层协议分析",
                "应用层协议实践",
                "对称加密算法",
                "非对称加密算法",
                "数字签名技术",
                "SSL/TLS协议",
                "VPN技术原理",
                "网络攻击类型",
                "安全防护措施"
        );
    }

    /**
     * Generator for valid descriptions
     */
    @Provide
    Arbitrary<String> validDescriptions() {
        return Arbitraries.of(
                "本节介绍网络协议的基本概念和工作原理",
                "学习网络安全的核心原理和防护策略",
                "掌握常用加密算法的实现和应用场景",
                "了解防火墙的工作原理和配置方法",
                "学习入侵检测系统的部署和管理",
                "深入理解网络层协议的设计思想",
                "掌握传输层协议的特点和应用",
                "了解应用层协议的实际应用场景",
                null // 允许空描述
        );
    }
}
