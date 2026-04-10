package com.learning.platform.controller;

import com.learning.platform.common.ApiResponse;
import com.learning.platform.dto.*;
import com.learning.platform.service.ChapterService;
import com.learning.platform.service.ContentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 章节管理控制器
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "章节管理", description = "章节CRUD操作和学习进度跟踪")
public class ChapterController {

    private final ChapterService chapterService;
    private final ContentService contentService;

    @PostMapping("/courses/{courseId}/chapters")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @Operation(summary = "创建章节", description = "为课程创建新章节")
    public ResponseEntity<ApiResponse<ChapterDto>> createChapter(
            @PathVariable String courseId,
            @Valid @RequestBody CreateChapterRequest request) {
        ChapterDto chapter = chapterService.createChapter(courseId, request);
        return ResponseEntity.ok(ApiResponse.success(chapter, "章节创建成功"));
    }

    @GetMapping("/courses/{courseId}/chapters")
    @Operation(summary = "获取课程章节列表", description = "获取课程的所有章节")
    public ResponseEntity<ApiResponse<List<ChapterDto>>> getChaptersByCourse(
            @PathVariable String courseId) {
        List<ChapterDto> chapters = chapterService.getChaptersByCourse(courseId);
        return ResponseEntity.ok(ApiResponse.success(chapters));
    }

    @GetMapping("/chapters/{chapterId}")
    @Operation(summary = "获取章节详情", description = "获取章节详细信息包括富媒体内容")
    public ResponseEntity<ApiResponse<ChapterDto>> getChapter(@PathVariable String chapterId) {
        ChapterDto chapter = chapterService.getChapterWithContents(chapterId);
        return ResponseEntity.ok(ApiResponse.success(chapter));
    }

    @GetMapping("/chapters/{chapterId}/contents")
    @Operation(summary = "获取章节内容列表", description = "获取章节的所有富媒体内容")
    public ResponseEntity<ApiResponse<List<ContentDto>>> getChapterContents(
            @PathVariable String chapterId) {
        List<ContentDto> contents = contentService.getContentsByChapter(chapterId);
        return ResponseEntity.ok(ApiResponse.success(contents));
    }

    @PutMapping("/chapters/{chapterId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @Operation(summary = "更新章节", description = "更新章节信息")
    public ResponseEntity<ApiResponse<ChapterDto>> updateChapter(
            @PathVariable String chapterId,
            @Valid @RequestBody CreateChapterRequest request) {
        ChapterDto chapter = chapterService.updateChapter(chapterId, request);
        return ResponseEntity.ok(ApiResponse.success(chapter, "章节更新成功"));
    }

    @DeleteMapping("/chapters/{chapterId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @Operation(summary = "删除章节", description = "删除章节及其所有内容")
    public ResponseEntity<ApiResponse<Void>> deleteChapter(@PathVariable String chapterId) {
        chapterService.deleteChapter(chapterId);
        return ResponseEntity.ok(ApiResponse.success(null, "章节删除成功"));
    }

    @GetMapping("/chapters/{chapterId}/next")
    @Operation(summary = "获取下一章节", description = "获取当前章节的下一章节")
    public ResponseEntity<ApiResponse<ChapterDto>> getNextChapter(@PathVariable String chapterId) {
        ChapterDto chapter = chapterService.getNextChapter(chapterId);
        return ResponseEntity.ok(ApiResponse.success(chapter));
    }

    @GetMapping("/chapters/{chapterId}/previous")
    @Operation(summary = "获取上一章节", description = "获取当前章节的上一章节")
    public ResponseEntity<ApiResponse<ChapterDto>> getPreviousChapter(@PathVariable String chapterId) {
        ChapterDto chapter = chapterService.getPreviousChapter(chapterId);
        return ResponseEntity.ok(ApiResponse.success(chapter));
    }

    @PostMapping("/chapters/{chapterId}/progress")
    @Operation(summary = "记录学习进度", description = "记录用户在章节的学习进度")
    public ResponseEntity<ApiResponse<Void>> recordProgress(
            @PathVariable String chapterId,
            @RequestParam Integer progress,
            @RequestParam(defaultValue = "0") Integer timeSpent,
            @AuthenticationPrincipal UserDetails userDetails) {
        chapterService.recordChapterProgress(userDetails.getUsername(), chapterId, progress, timeSpent);
        return ResponseEntity.ok(ApiResponse.success(null, "进度记录成功"));
    }

    @GetMapping("/chapters/{chapterId}/progress")
    @Operation(summary = "获取学习进度", description = "获取用户在章节的学习进度")
    public ResponseEntity<ApiResponse<UserLearningProgressDto>> getProgress(
            @PathVariable String chapterId,
            @AuthenticationPrincipal UserDetails userDetails) {
        UserLearningProgressDto progress = chapterService.getChapterProgress(userDetails.getUsername(), chapterId);
        return ResponseEntity.ok(ApiResponse.success(progress));
    }

    @PostMapping("/chapters/{chapterId}/contents")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @Operation(summary = "添加章节内容", description = "为章节添加富媒体内容")
    public ResponseEntity<ApiResponse<ContentDto>> createContent(
            @PathVariable String chapterId,
            @Valid @RequestBody CreateContentRequest request) {
        ContentDto content = contentService.createContent(chapterId, request);
        return ResponseEntity.ok(ApiResponse.success(content, "内容创建成功"));
    }

    @PutMapping("/contents/{contentId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @Operation(summary = "更新内容", description = "更新富媒体内容")
    public ResponseEntity<ApiResponse<ContentDto>> updateContent(
            @PathVariable String contentId,
            @Valid @RequestBody CreateContentRequest request) {
        ContentDto content = contentService.updateContent(contentId, request);
        return ResponseEntity.ok(ApiResponse.success(content, "内容更新成功"));
    }

    @DeleteMapping("/contents/{contentId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @Operation(summary = "删除内容", description = "删除富媒体内容")
    public ResponseEntity<ApiResponse<Void>> deleteContent(@PathVariable String contentId) {
        contentService.deleteContent(contentId);
        return ResponseEntity.ok(ApiResponse.success(null, "内容删除成功"));
    }
}
