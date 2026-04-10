package com.learning.platform.controller;

import com.learning.platform.common.ApiResponse;
import com.learning.platform.dto.*;
import com.learning.platform.dto.ai.GradingRubric;
import com.learning.platform.entity.User;
import com.learning.platform.service.GradingRubricService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评分标准控制器
 */
@RestController
@RequestMapping("/grading-rubrics")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "评分标准管理", description = "评分标准模板的创建、管理和使用")
public class GradingRubricController {

    private final GradingRubricService gradingRubricService;

    /**
     * 创建评分标准模板
     */
    @PostMapping("/templates")
    @Operation(summary = "创建评分标准模板", description = "教师创建自定义评分标准模板")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<GradingRubricTemplateDto>> createTemplate(
            @Valid @RequestBody CreateGradingRubricTemplateRequest request,
            @AuthenticationPrincipal User user) {
        log.info("创建评分标准模板: {}, 教师: {}", request.getName(), user.getId());
        GradingRubricTemplateDto template = gradingRubricService.createTemplate(request, user.getId());
        return ResponseEntity.ok(ApiResponse.success(template, "模板创建成功"));
    }

    /**
     * 更新评分标准模板
     */
    @PutMapping("/templates/{templateId}")
    @Operation(summary = "更新评分标准模板", description = "更新自己创建的评分标准模板")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<GradingRubricTemplateDto>> updateTemplate(
            @PathVariable String templateId,
            @Valid @RequestBody UpdateGradingRubricTemplateRequest request,
            @AuthenticationPrincipal User user) {
        log.info("更新评分标准模板: {}, 教师: {}", templateId, user.getId());
        GradingRubricTemplateDto template = gradingRubricService.updateTemplate(templateId, request, user.getId());
        return ResponseEntity.ok(ApiResponse.success(template, "模板更新成功"));
    }

    /**
     * 删除评分标准模板
     */
    @DeleteMapping("/templates/{templateId}")
    @Operation(summary = "删除评分标准模板", description = "删除自己创建的评分标准模板")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteTemplate(
            @PathVariable String templateId,
            @AuthenticationPrincipal User user) {
        log.info("删除评分标准模板: {}, 教师: {}", templateId, user.getId());
        gradingRubricService.deleteTemplate(templateId, user.getId());
        return ResponseEntity.ok(ApiResponse.success(null, "模板删除成功"));
    }

    /**
     * 获取模板详情
     */
    @GetMapping("/templates/{templateId}")
    @Operation(summary = "获取模板详情", description = "获取评分标准模板的详细信息")
    public ResponseEntity<ApiResponse<GradingRubricTemplateDto>> getTemplate(
            @PathVariable String templateId) {
        GradingRubricTemplateDto template = gradingRubricService.getTemplate(templateId);
        return ResponseEntity.ok(ApiResponse.success(template));
    }

    /**
     * 获取我的模板列表
     */
    @GetMapping("/templates/my")
    @Operation(summary = "获取我的模板列表", description = "获取当前教师创建的所有模板")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<GradingRubricTemplateDto>>> getMyTemplates(
            @AuthenticationPrincipal User user) {
        List<GradingRubricTemplateDto> templates = gradingRubricService.getTeacherTemplates(user.getId());
        return ResponseEntity.ok(ApiResponse.success(templates));
    }

    /**
     * 获取可用的模板列表
     */
    @GetMapping("/templates/available")
    @Operation(summary = "获取可用的模板列表", description = "获取当前教师可用的所有模板(自己的+公开的+系统默认的)")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<GradingRubricTemplateDto>>> getAvailableTemplates(
            @AuthenticationPrincipal User user) {
        List<GradingRubricTemplateDto> templates = gradingRubricService.getAvailableTemplates(user.getId());
        return ResponseEntity.ok(ApiResponse.success(templates));
    }

    /**
     * 获取系统默认模板
     */
    @GetMapping("/templates/system-default")
    @Operation(summary = "获取系统默认模板", description = "获取系统预设的评分标准模板")
    public ResponseEntity<ApiResponse<List<GradingRubricTemplateDto>>> getSystemDefaultTemplates() {
        List<GradingRubricTemplateDto> templates = gradingRubricService.getSystemDefaultTemplates();
        return ResponseEntity.ok(ApiResponse.success(templates));
    }

    /**
     * 获取公开模板
     */
    @GetMapping("/templates/public")
    @Operation(summary = "获取公开模板", description = "获取其他教师公开分享的模板")
    public ResponseEntity<ApiResponse<Page<GradingRubricTemplateDto>>> getPublicTemplates(Pageable pageable) {
        Page<GradingRubricTemplateDto> templates = gradingRubricService.getPublicTemplates(pageable);
        return ResponseEntity.ok(ApiResponse.success(templates));
    }

    /**
     * 搜索模板
     */
    @GetMapping("/templates/search")
    @Operation(summary = "搜索模板", description = "根据关键词搜索评分标准模板")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<GradingRubricTemplateDto>>> searchTemplates(
            @RequestParam String keyword,
            @AuthenticationPrincipal User user,
            Pageable pageable) {
        Page<GradingRubricTemplateDto> templates = gradingRubricService.searchTemplates(keyword, user.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(templates));
    }

    /**
     * 使用模板
     */
    @PostMapping("/templates/{templateId}/use")
    @Operation(summary = "使用模板", description = "标记使用某个模板(增加使用次数)")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<GradingRubricTemplateDto>> useTemplate(
            @PathVariable String templateId) {
        GradingRubricTemplateDto template = gradingRubricService.useTemplate(templateId);
        return ResponseEntity.ok(ApiResponse.success(template));
    }

    /**
     * 复制模板
     */
    @PostMapping("/templates/{templateId}/copy")
    @Operation(summary = "复制模板", description = "复制一个模板到自己的模板列表")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<GradingRubricTemplateDto>> copyTemplate(
            @PathVariable String templateId,
            @AuthenticationPrincipal User user) {
        log.info("复制评分标准模板: {}, 教师: {}", templateId, user.getId());
        GradingRubricTemplateDto template = gradingRubricService.copyTemplate(templateId, user.getId());
        return ResponseEntity.ok(ApiResponse.success(template, "模板复制成功"));
    }

    /**
     * 获取默认评分标准
     */
    @GetMapping("/default")
    @Operation(summary = "获取默认评分标准", description = "获取系统默认的评分标准结构")
    public ResponseEntity<ApiResponse<GradingRubric>> getDefaultRubric() {
        GradingRubric rubric = gradingRubricService.getDefaultRubric();
        return ResponseEntity.ok(ApiResponse.success(rubric));
    }

    /**
     * 验证评分标准格式
     */
    @PostMapping("/validate")
    @Operation(summary = "验证评分标准格式", description = "验证评分标准JSON格式是否正确")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> validateRubric(@RequestBody String rubricContent) {
        try {
            gradingRubricService.validateRubricContent(rubricContent);
            return ResponseEntity.ok(ApiResponse.success("评分标准格式正确"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
