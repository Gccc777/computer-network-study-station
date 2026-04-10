package com.learning.platform.controller;

import com.learning.platform.common.ApiResponse;
import com.learning.platform.dto.ai.AIAssessmentResult;
import com.learning.platform.service.ai.AIAssessmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * AI评测控制器
 */
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "AI评测", description = "AI智能评测相关接口")
public class AIAssessmentController {

    private final AIAssessmentService aiAssessmentService;

    /**
     * 评测实验报告
     */
    @PostMapping("/assess/{submissionId}")
    @Operation(summary = "评测实验报告", description = "对指定的实验报告进行AI评测")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<AIAssessmentResult>> assessSubmission(
            @PathVariable String submissionId) {
        log.info("请求AI评测: submissionId={}", submissionId);
        AIAssessmentResult result = aiAssessmentService.assessSubmission(submissionId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * 重新评测实验报告
     */
    @PostMapping("/reassess/{submissionId}")
    @Operation(summary = "重新评测实验报告", description = "对指定的实验报告重新进行AI评测")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<AIAssessmentResult>> reassessSubmission(
            @PathVariable String submissionId) {
        log.info("请求重新AI评测: submissionId={}", submissionId);
        AIAssessmentResult result = aiAssessmentService.reassessSubmission(submissionId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * 检查AI服务状态
     */
    @GetMapping("/status")
    @Operation(summary = "检查AI服务状态", description = "检查AI评测服务是否可用")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkStatus() {
        boolean available = aiAssessmentService.isAIServiceAvailable();
        String serviceName = aiAssessmentService.getAIServiceName();

        Map<String, Object> status = Map.of(
                "available", available,
                "serviceName", serviceName,
                "message", available ? "AI服务正常运行" : "AI服务未配置或不可用"
        );

        return ResponseEntity.ok(ApiResponse.success(status));
    }

    /**
     * 触发自动评测(内部使用)
     */
    @PostMapping("/trigger/{submissionId}")
    @Operation(summary = "触发自动评测", description = "触发指定提交的自动AI评测(异步)")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<ApiResponse<String>> triggerAutoAssessment(
            @PathVariable String submissionId) {
        log.info("触发自动评测: submissionId={}", submissionId);
        aiAssessmentService.triggerAutoAssessment(submissionId);
        return ResponseEntity.ok(ApiResponse.success("评测任务已提交"));
    }
}
