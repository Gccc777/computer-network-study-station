package com.learning.platform.controller;

import com.learning.platform.common.ApiResponse;
import com.learning.platform.dto.*;
import com.learning.platform.service.DataAnalysisService;
import com.learning.platform.service.ReportExportService;
import com.learning.platform.service.StudentChapterMasteryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 数据分析控制器 (Data Analysis Controller)
 * 
 * 提供教师端数据分析相关的REST API接口
 * Provides REST API endpoints for teacher-side data analysis
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/api/data-analysis")
@RequiredArgsConstructor
@Slf4j
public class DataAnalysisController {

    private final DataAnalysisService dataAnalysisService;
    private final ReportExportService reportExportService;
    private final StudentChapterMasteryService studentChapterMasteryService;

    /**
     * 获取班级统计数据
     * Get class statistics
     * 
     * @param classId 班级ID（可选）
     * @param timeRange 时间范围（天数，可选）
     * @return 班级统计数据
     */
    @GetMapping("/class-statistics")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<ClassStatisticsDto>> getClassStatistics(
            @RequestParam(required = false) String classId,
            @RequestParam(required = false, defaultValue = "30") Integer timeRange) {
        
        log.info("GET /api/data-analysis/class-statistics - classId: {}, timeRange: {}",
                classId, timeRange);
        
        try {
            ClassStatisticsDto statistics = dataAnalysisService.getClassStatistics(classId, timeRange);
            return ResponseEntity.ok(ApiResponse.success(statistics));
        } catch (Exception e) {
            log.error("Error getting class statistics", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("获取班级统计数据失败: " + e.getMessage()));
        }
    }

    /**
     * 分析学习效果
     * Analyze learning effectiveness
     * 
     * @param classId 班级ID（可选）
     * @param knowledgePointId 知识点ID（可选）
     * @return 知识点掌握度列表
     */
    @GetMapping("/learning-effectiveness")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<KnowledgePointMasteryDto>>> analyzeLearningEffectiveness(
            @RequestParam(required = false) String classId,
            @RequestParam(required = false) String knowledgePointId) {
        
        log.info("GET /api/data-analysis/learning-effectiveness - classId: {}, knowledgePointId: {}",
                classId, knowledgePointId);
        
        try {
            List<KnowledgePointMasteryDto> effectiveness = dataAnalysisService
                    .analyzeLearningEffectiveness(classId, knowledgePointId);
            return ResponseEntity.ok(ApiResponse.success(effectiveness));
        } catch (Exception e) {
            log.error("Error analyzing learning effectiveness", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("分析学习效果失败: " + e.getMessage()));
        }
    }

    /**
     * 识别问题学生
     * Identify problematic students
     * 
     * @param classId 班级ID（可选）
     * @return 问题学生列表
     */
    @GetMapping("/problematic-students")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<StudentIssueDto>>> identifyProblematicStudents(
            @RequestParam(required = false) String classId) {
        
        log.info("GET /api/data-analysis/problematic-students - classId: {}", classId);
        
        try {
            List<StudentIssueDto> problematicStudents = dataAnalysisService
                    .identifyProblematicStudents(classId);
            return ResponseEntity.ok(ApiResponse.success(problematicStudents));
        } catch (Exception e) {
            log.error("Error identifying problematic students", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("识别问题学生失败: " + e.getMessage()));
        }
    }

    /**
     * 获取章节阶段测试看板数据
     */
    @GetMapping("/chapter-quiz-overview")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<ChapterQuizOverviewDto>>> getChapterQuizOverview(
            @RequestParam(required = false) String courseId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        log.info("GET /api/data-analysis/chapter-quiz-overview - courseId: {}, startDate: {}, endDate: {}",
                courseId, startDate, endDate);

        try {
            List<ChapterQuizOverviewDto> overview = dataAnalysisService
                    .getChapterQuizOverview(courseId, startDate, endDate);
            return ResponseEntity.ok(ApiResponse.success(overview));
        } catch (Exception e) {
            log.error("Error getting chapter quiz overview", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("获取章节阶段测试看板数据失败: " + e.getMessage()));
        }
    }

    @GetMapping("/chapter-quiz-weaknesses")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<StudentChapterMasteryDto>>> getChapterQuizWeaknesses(
            @RequestParam(required = false) String courseId,
            @RequestParam(defaultValue = "true") boolean onlyWeak) {
        List<StudentChapterMasteryDto> result = studentChapterMasteryService.getWeaknessesForTeacher(courseId, onlyWeak);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * 生成学生学习报告
     * Generate student learning report
     * 
     * @param studentId 学生ID
     * @param filterCriteria 筛选条件
     * @return 学习报告
     */
    @PostMapping("/reports/student/{studentId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<LearningReportDto>> generateStudentReport(
            @PathVariable String studentId,
            @RequestBody(required = false) DataFilterCriteria filterCriteria) {
        
        log.info("POST /api/data-analysis/reports/student/{} - filterCriteria: {}", 
                studentId, filterCriteria);
        
        try {
            LearningReportDto report = reportExportService.generateStudentReport(studentId, filterCriteria);
            return ResponseEntity.ok(ApiResponse.success(report));
        } catch (Exception e) {
            log.error("Error generating student report", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("生成学生报告失败: " + e.getMessage()));
        }
    }

    /**
     * 生成班级学习报告
     * Generate class learning report
     * 
     * @param classId 班级ID
     * @param filterCriteria 筛选条件
     * @return 学习报告
     */
    @PostMapping("/reports/class/{classId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<LearningReportDto>> generateClassReport(
            @PathVariable String classId,
            @RequestBody(required = false) DataFilterCriteria filterCriteria) {
        
        log.info("POST /api/data-analysis/reports/class/{} - filterCriteria: {}", 
                classId, filterCriteria);
        
        try {
            LearningReportDto report = reportExportService.generateClassReport(classId, filterCriteria);
            return ResponseEntity.ok(ApiResponse.success(report));
        } catch (Exception e) {
            log.error("Error generating class report", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("生成班级报告失败: " + e.getMessage()));
        }
    }

    /**
     * 根据筛选条件过滤学生数据
     * Filter student data based on criteria
     * 
     * @param filterCriteria 筛选条件
     * @return 筛选后的学生表现列表
     */
    @PostMapping("/filter-students")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<StudentPerformanceDto>>> filterStudentData(
            @RequestBody DataFilterCriteria filterCriteria) {
        
        log.info("POST /api/data-analysis/filter-students - filterCriteria: {}", filterCriteria);
        
        try {
            List<StudentPerformanceDto> students = reportExportService.filterStudentData(filterCriteria);
            return ResponseEntity.ok(ApiResponse.success(students));
        } catch (Exception e) {
            log.error("Error filtering student data", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("筛选学生数据失败: " + e.getMessage()));
        }
    }

    /**
     * 导出报告
     * Export report
     * 
     * @param reportId 报告ID（从生成报告接口获取）
     * @param format 导出格式（PDF, EXCEL, CSV, JSON）
     * @return 导出的文件
     */
    @GetMapping("/reports/{reportId}/export")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<byte[]> exportReport(
            @PathVariable String reportId,
            @RequestParam(defaultValue = "JSON") String format) {
        
        log.info("GET /api/data-analysis/reports/{}/export - format: {}", reportId, format);
        
        try {
            // 注意：这里简化实现，实际应该从缓存或数据库中获取报告
            // 这里假设前端会先调用生成报告接口，然后立即调用导出接口
            // 实际应该实现报告缓存机制
            
            // 临时实现：返回错误提示
            String message = "请先调用生成报告接口，然后使用返回的报告数据";
            return ResponseEntity.badRequest()
                    .body(message.getBytes());
            
        } catch (Exception e) {
            log.error("Error exporting report", e);
            return ResponseEntity.internalServerError()
                    .body(("导出报告失败: " + e.getMessage()).getBytes());
        }
    }

    /**
     * 创建报告模板
     * Create report template
     * 
     * @param template 报告模板
     * @return 创建的模板
     */
    @PostMapping("/report-templates")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<ReportTemplateDto>> createReportTemplate(
            @RequestBody ReportTemplateDto template) {
        
        log.info("POST /api/data-analysis/report-templates - template: {}", template.getTemplateName());
        
        try {
            ReportTemplateDto createdTemplate = reportExportService.createReportTemplate(template);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(createdTemplate));
        } catch (Exception e) {
            log.error("Error creating report template", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("创建报告模板失败: " + e.getMessage()));
        }
    }

    /**
     * 获取所有报告模板
     * Get all report templates
     * 
     * @return 报告模板列表
     */
    @GetMapping("/report-templates")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<ReportTemplateDto>>> getAllReportTemplates() {
        
        log.info("GET /api/data-analysis/report-templates");
        
        try {
            List<ReportTemplateDto> templates = reportExportService.getAllReportTemplates();
            return ResponseEntity.ok(ApiResponse.success(templates));
        } catch (Exception e) {
            log.error("Error getting report templates", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("获取报告模板失败: " + e.getMessage()));
        }
    }

    /**
     * 获取报告模板
     * Get report template
     * 
     * @param templateId 模板ID
     * @return 报告模板
     */
    @GetMapping("/report-templates/{templateId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<ReportTemplateDto>> getReportTemplate(
            @PathVariable String templateId) {
        
        log.info("GET /api/data-analysis/report-templates/{}", templateId);
        
        try {
            ReportTemplateDto template = reportExportService.getReportTemplate(templateId);
            return ResponseEntity.ok(ApiResponse.success(template));
        } catch (Exception e) {
            log.error("Error getting report template", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("获取报告模板失败: " + e.getMessage()));
        }
    }

    /**
     * 更新报告模板
     * Update report template
     * 
     * @param templateId 模板ID
     * @param template 更新的模板数据
     * @return 更新后的模板
     */
    @PutMapping("/report-templates/{templateId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<ReportTemplateDto>> updateReportTemplate(
            @PathVariable String templateId,
            @RequestBody ReportTemplateDto template) {
        
        log.info("PUT /api/data-analysis/report-templates/{}", templateId);
        
        try {
            ReportTemplateDto updatedTemplate = reportExportService.updateReportTemplate(templateId, template);
            return ResponseEntity.ok(ApiResponse.success(updatedTemplate));
        } catch (Exception e) {
            log.error("Error updating report template", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("更新报告模板失败: " + e.getMessage()));
        }
    }

    /**
     * 删除报告模板
     * Delete report template
     * 
     * @param templateId 模板ID
     * @return 删除结果
     */
    @DeleteMapping("/report-templates/{templateId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteReportTemplate(
            @PathVariable String templateId) {
        
        log.info("DELETE /api/data-analysis/report-templates/{}", templateId);
        
        try {
            reportExportService.deleteReportTemplate(templateId);
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (Exception e) {
            log.error("Error deleting report template", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("删除报告模板失败: " + e.getMessage()));
        }
    }

    /**
     * 使用模板生成报告
     * Generate report using template
     * 
     * @param templateId 模板ID
     * @param targetId 目标ID（学生ID或班级ID）
     * @return 学习报告
     */
    @PostMapping("/report-templates/{templateId}/generate")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<LearningReportDto>> generateReportFromTemplate(
            @PathVariable String templateId,
            @RequestParam String targetId) {
        
        log.info("POST /api/data-analysis/report-templates/{}/generate - targetId: {}", 
                templateId, targetId);
        
        try {
            LearningReportDto report = reportExportService.generateReportFromTemplate(templateId, targetId);
            return ResponseEntity.ok(ApiResponse.success(report));
        } catch (Exception e) {
            log.error("Error generating report from template", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("使用模板生成报告失败: " + e.getMessage()));
        }
    }
}
