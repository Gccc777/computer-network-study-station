package com.learning.platform.service.ai;

import com.learning.platform.dto.ai.AIAssessmentRequest;
import com.learning.platform.dto.ai.AIAssessmentResult;

import java.util.concurrent.CompletableFuture;

/**
 * AI服务接口
 * 定义AI评测相关的核心功能
 */
public interface AIService {

    /**
     * 评测实验报告
     * @param request 评测请求，包含报告内容和评分标准
     * @return 评测结果
     */
    CompletableFuture<AIAssessmentResult> assessExperimentReport(AIAssessmentRequest request);

    /**
     * 同步评测实验报告
     * @param request 评测请求
     * @return 评测结果
     */
    AIAssessmentResult assessExperimentReportSync(AIAssessmentRequest request);

    /**
     * 检查AI服务是否可用
     * @return 服务是否可用
     */
    boolean isServiceAvailable();

    /**
     * 获取服务名称
     * @return 服务名称
     */
    String getServiceName();
}
