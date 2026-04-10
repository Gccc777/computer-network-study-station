package com.learning.platform.controller;

import com.learning.platform.common.ApiResponse;
import com.learning.platform.dto.*;
import com.learning.platform.enums.ModuleType;
import com.learning.platform.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课程管理控制器
 */
@RestController
@RequestMapping("/api/v1/courses")
@RequiredArgsConstructor
@Tag(name = "课程管理", description = "课程CRUD操作")
public class CourseController {

    private final CourseService courseService;

    @PostMapping
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @Operation(summary = "创建课程", description = "教师或管理员创建新课程")
    public ResponseEntity<ApiResponse<CourseDto>> createCourse(
            @Valid @RequestBody CreateCourseRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        CourseDto course = courseService.createCourse(request, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(course, "课程创建成功"));
    }

    @GetMapping("/{courseId}")
    @Operation(summary = "获取课程详情", description = "获取课程详细信息包括章节列表")
    public ResponseEntity<ApiResponse<CourseDto>> getCourse(@PathVariable String courseId) {
        CourseDto course = courseService.getCourse(courseId);
        return ResponseEntity.ok(ApiResponse.success(course));
    }

    @GetMapping
    @Operation(summary = "获取已发布课程列表", description = "获取所有已发布的课程")
    public ResponseEntity<ApiResponse<List<CourseDto>>> getPublishedCourses() {
        List<CourseDto> courses = courseService.getPublishedCourses();
        return ResponseEntity.ok(ApiResponse.success(courses));
    }

    @GetMapping("/module/{moduleType}")
    @Operation(summary = "按模块类型获取课程", description = "获取指定模块类型的课程列表")
    public ResponseEntity<ApiResponse<List<CourseDto>>> getCoursesByModuleType(
            @PathVariable ModuleType moduleType) {
        List<CourseDto> courses = courseService.getCoursesByModuleType(moduleType);
        return ResponseEntity.ok(ApiResponse.success(courses));
    }

    @GetMapping("/search")
    @Operation(summary = "搜索课程", description = "根据关键词搜索课程")
    public ResponseEntity<ApiResponse<Page<CourseDto>>> searchCourses(
            @RequestParam String keyword,
            Pageable pageable) {
        Page<CourseDto> courses = courseService.searchCourses(keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success(courses));
    }

    @PutMapping("/{courseId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @Operation(summary = "更新课程", description = "更新课程信息")
    public ResponseEntity<ApiResponse<CourseDto>> updateCourse(
            @PathVariable String courseId,
            @Valid @RequestBody CreateCourseRequest request) {
        CourseDto course = courseService.updateCourse(courseId, request);
        return ResponseEntity.ok(ApiResponse.success(course, "课程更新成功"));
    }

    @PostMapping("/{courseId}/publish")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @Operation(summary = "发布课程", description = "将课程状态设置为已发布")
    public ResponseEntity<ApiResponse<CourseDto>> publishCourse(@PathVariable String courseId) {
        CourseDto course = courseService.publishCourse(courseId);
        return ResponseEntity.ok(ApiResponse.success(course, "课程发布成功"));
    }

    @DeleteMapping("/{courseId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "删除课程", description = "删除课程及其所有章节和内容")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable String courseId) {
        courseService.deleteCourse(courseId);
        return ResponseEntity.ok(ApiResponse.success(null, "课程删除成功"));
    }
}
