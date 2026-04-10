package com.learning.platform.service.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learning.platform.dto.ai.AIAssessmentRequest;
import com.learning.platform.dto.ai.AIAssessmentResult;
import com.learning.platform.dto.ai.GradingRubric;
import com.learning.platform.exception.AIServiceException;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * 千问(Qwen) AI服务实现
 * 使用阿里云百炼千问API进行实验报告评测
 * API兼容OpenAI格式
 */
@Service
@Primary
@Slf4j
public class QwenAIService implements AIService {

    private static final String SERVICE_NAME = "千问(Qwen)";
    private static final MediaType JSON_MEDIA_TYPE = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final PromptTemplateService promptTemplateService;

    @Value("${ai.qwen.api-key:}")
    private String apiKey;

    @Value("${ai.qwen.base-url:https://dashscope.aliyuncs.com/compatible-mode}")
    private String baseUrl;

    @Value("${ai.qwen.model:qwen-plus}")
    private String model;

    @Value("${ai.qwen.temperature:0.3}")
    private double temperature;

    @Value("${ai.qwen.max-tokens:2000}")
    private int maxTokens;

    public QwenAIService(OkHttpClient httpClient, ObjectMapper objectMapper, 
                         PromptTemplateService promptTemplateService) {
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
        this.promptTemplateService = promptTemplateService;
    }

    @Override
    @Async
    public CompletableFuture<AIAssessmentResult> assessExperimentReport(AIAssessmentRequest request) {
        return CompletableFuture.supplyAsync(() -> assessExperimentReportSync(request));
    }

    @Override
    public AIAssessmentResult assessExperimentReportSync(AIAssessmentRequest request) {
        log.info("开始AI评测实验报告: submissionId={}", request.getSubmissionId());

        if (!isServiceAvailable()) {
            log.warn("AI服务不可用，API Key未配置");
            return AIAssessmentResult.failure("AI服务未配置，请联系管理员");
        }

        try {
            // 构建评测提示词
            String prompt = buildAssessmentPrompt(request);

            // 调用千问API
            String response = callQwenAPI(prompt);

            // 解析响应
            AIAssessmentResult result = parseAssessmentResponse(response);
            result.setModelName(model);

            log.info("AI评测完成: submissionId={}, score={}", request.getSubmissionId(), result.getScore());
            return result;

        } catch (AIServiceException e) {
            log.error("AI评测失败: {}", e.getMessage(), e);
            return AIAssessmentResult.failure(e.getMessage());
        } catch (Exception e) {
            log.error("AI评测发生未知错误", e);
            return AIAssessmentResult.failure("AI评测服务暂时不可用，请稍后重试");
        }
    }

    @Override
    public boolean isServiceAvailable() {
        boolean available = apiKey != null && !apiKey.isEmpty() && !apiKey.equals("your-api-key");
        log.info("千问AI服务可用性检查: available={}, apiKey配置={}", 
                available, apiKey != null ? "已配置(长度:" + apiKey.length() + ")" : "未配置");
        return available;
    }

    @Override
    public String getServiceName() {
        return SERVICE_NAME;
    }

    /**
     * 构建评测提示词
     */
    private String buildAssessmentPrompt(AIAssessmentRequest request) {
        // 解析评分标准
        GradingRubric rubric = parseGradingRubric(request.getGradingRubric());
        
        // 使用提示词模板服务构建提示词
        return promptTemplateService.buildExperimentReportPrompt(request, rubric);
    }

    /**
     * 调用千问API
     */
    private String callQwenAPI(String prompt) {
        String url = baseUrl + "/v1/chat/completions";

        // 构建请求体
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", List.of(
                Map.of("role", "system", "content", "你是一位专业的计算机网络与信息安全课程教师，擅长评估学生的实验报告。请严格按照JSON格式返回评估结果。"),
                Map.of("role", "user", "content", prompt)
        ));
        requestBody.put("temperature", temperature);
        requestBody.put("max_tokens", maxTokens);
        requestBody.put("stream", false);

        String jsonBody;
        try {
            jsonBody = objectMapper.writeValueAsString(requestBody);
        } catch (JsonProcessingException e) {
            throw new AIServiceException("构建请求体失败", e);
        }

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(jsonBody, JSON_MEDIA_TYPE))
                .build();

        log.debug("调用千问API: url={}", url);

        try (Response response = httpClient.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";

            if (!response.isSuccessful()) {
                log.error("千问API调用失败: code={}, body={}", response.code(), responseBody);
                throw new AIServiceException("AI服务调用失败: " + response.code(), "API_ERROR");
            }

            // 解析响应获取内容
            JsonNode jsonNode = objectMapper.readTree(responseBody);
            JsonNode choices = jsonNode.get("choices");
            if (choices != null && choices.isArray() && choices.size() > 0) {
                JsonNode message = choices.get(0).get("message");
                if (message != null && message.has("content")) {
                    return message.get("content").asText();
                }
            }

            throw new AIServiceException("AI响应格式异常", "RESPONSE_FORMAT_ERROR");

        } catch (IOException e) {
            log.error("千问API调用IO异常", e);
            throw new AIServiceException("AI服务连接失败，请稍后重试", e);
        }
    }

    /**
     * 解析评测响应
     */
    private AIAssessmentResult parseAssessmentResponse(String response) {
        try {
            // 提取JSON部分
            String jsonContent = extractJsonFromResponse(response);

            JsonNode jsonNode = objectMapper.readTree(jsonContent);

            AIAssessmentResult result = AIAssessmentResult.builder()
                    .success(true)
                    .assessmentTime(LocalDateTime.now())
                    .rawResponse(response)
                    .build();

            // 解析分数
            if (jsonNode.has("score")) {
                result.setScore(jsonNode.get("score").asDouble());
            }

            // 解析反馈
            if (jsonNode.has("feedback")) {
                result.setFeedback(jsonNode.get("feedback").asText());
            }

            // 解析建议
            if (jsonNode.has("suggestions") && jsonNode.get("suggestions").isArray()) {
                List<String> suggestions = new ArrayList<>();
                jsonNode.get("suggestions").forEach(node -> suggestions.add(node.asText()));
                result.setSuggestions(suggestions);
            }

            // 解析各项得分
            if (jsonNode.has("rubricScores")) {
                Map<String, Double> rubricScores = objectMapper.convertValue(
                        jsonNode.get("rubricScores"),
                        new TypeReference<Map<String, Double>>() {}
                );
                result.setRubricScores(rubricScores);
            }

            // 解析薄弱点
            if (jsonNode.has("weakPoints") && jsonNode.get("weakPoints").isArray()) {
                List<String> weakPoints = new ArrayList<>();
                jsonNode.get("weakPoints").forEach(node -> weakPoints.add(node.asText()));
                result.setWeakPoints(weakPoints);
            }

            // 解析优点
            if (jsonNode.has("strengths") && jsonNode.get("strengths").isArray()) {
                List<String> strengths = new ArrayList<>();
                jsonNode.get("strengths").forEach(node -> strengths.add(node.asText()));
                result.setStrengths(strengths);
            }

            return result;

        } catch (Exception e) {
            log.error("解析AI响应失败: {}", response, e);
            // 返回部分结果
            return AIAssessmentResult.builder()
                    .success(false)
                    .errorMessage("AI响应解析失败: " + e.getMessage())
                    .rawResponse(response)
                    .assessmentTime(LocalDateTime.now())
                    .build();
        }
    }

    /**
     * 从响应中提取JSON内容
     */
    private String extractJsonFromResponse(String response) {
        // 尝试找到JSON代码块
        int jsonStart = response.indexOf("```json");
        int jsonEnd = response.lastIndexOf("```");

        if (jsonStart != -1 && jsonEnd > jsonStart) {
            return response.substring(jsonStart + 7, jsonEnd).trim();
        }

        // 尝试找到JSON对象
        int braceStart = response.indexOf("{");
        int braceEnd = response.lastIndexOf("}");

        if (braceStart != -1 && braceEnd > braceStart) {
            return response.substring(braceStart, braceEnd + 1);
        }

        // 返回原始响应
        return response;
    }

    /**
     * 解析评分标准
     */
    private GradingRubric parseGradingRubric(String gradingRubricJson) {
        if (gradingRubricJson == null || gradingRubricJson.isEmpty()) {
            return GradingRubric.createDefault();
        }

        try {
            return objectMapper.readValue(gradingRubricJson, GradingRubric.class);
        } catch (JsonProcessingException e) {
            log.warn("解析评分标准失败，使用默认标准: {}", e.getMessage());
            return GradingRubric.createDefault();
        }
    }
}
