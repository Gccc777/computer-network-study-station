package com.learning.platform.service.ai;

import com.learning.platform.dto.ai.AIAssessmentRequest;
import com.learning.platform.dto.ai.GradingRubric;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 提示词模板服务
 * 负责构建各种AI评测场景的提示词
 */
@Service
@Slf4j
public class PromptTemplateService {

    /**
     * 构建实验报告评测提示词
     */
    public String buildExperimentReportPrompt(AIAssessmentRequest request, GradingRubric rubric) {
        StringBuilder rubricText = buildRubricText(rubric);
        int maxScore = request.getMaxScore() != null ? request.getMaxScore() : 100;

        return String.format("""
                # 角色设定
                你是一位计算机网络与信息安全课程的资深教师，拥有丰富的实验报告评阅经验。
                请以专业、客观、建设性的态度评估学生的实验报告。
                
                # 实验信息
                ## 实验标题
                %s
                
                ## 实验描述与要求
                %s
                
                ## 实验指导书
                %s
                
                # 评分标准 (总分%d分)
                %s
                
                # 学生提交的实验报告
                学生提交的报告包含以下内容（可能包括文字报告和PDF附件内容）：
                ```
                %s
                ```
                
                # 评估要求
                请根据以上评分标准，对学生的实验报告进行全面、客观的评估。
                
                评估时请注意：
                1. 仔细阅读学生的报告内容，理解其表达的含义
                2. 根据每个评分项的标准给出合理的分数
                3. 提供具体、有建设性的改进建议
                4. 指出报告的优点和不足之处
                5. 评分要公正客观，既不过于严苛也不过于宽松
                
                # 输出格式
                请严格按照以下JSON格式返回评估结果（不要包含任何其他文字或解释）:
                ```json
                {
                    "score": 总分(0-%d的整数),
                    "feedback": "整体评价(150-300字，包含对报告整体质量的评价)",
                    "suggestions": [
                        "具体的改进建议1",
                        "具体的改进建议2",
                        "具体的改进建议3"
                    ],
                    "rubricScores": {
                        "purpose": 实验目的理解得分(0-15分之间的数字),
                        "procedure": 实验步骤完整性得分(0-25分之间的数字),
                        "analysis": 报文分析准确性得分(0-35分之间的数字),
                        "conclusion": 总结与思考得分(0-20分之间的数字),
                        "format": 报告格式规范得分(0-5分之间的数字)
                    },
                    "weakPoints": [
                        "薄弱点1：具体描述",
                        "薄弱点2：具体描述"
                    ],
                    "strengths": [
                        "优点1：具体描述",
                        "优点2：具体描述"
                    ]
                }
                ```
                
                **重要提示**：
                - rubricScores中每项的得分不能超过其对应的满分值
                - purpose最高15分，procedure最高25分，analysis最高35分，conclusion最高20分，format最高5分
                - 所有rubricScores的总和应该等于score字段的值
                - 请确保评分公正合理，既不过于严苛也不过于宽松
                """,
                nullSafe(request.getExperimentTitle(), "未指定"),
                nullSafe(request.getExperimentDescription(), "未指定"),
                nullSafe(request.getInstructionContent(), "无"),
                maxScore,
                rubricText.toString(),
                nullSafe(request.getReportContent(), "（空报告）"),
                maxScore
        );
    }

    /**
     * 构建简化版评测提示词（用于快速评测）
     */
    public String buildQuickAssessmentPrompt(AIAssessmentRequest request) {
        return String.format("""
                请作为计算机网络与信息安全课程教师，快速评估以下实验报告。
                
                实验标题: %s
                
                报告内容:
                %s
                
                请给出0-100分的评分和简短评语。
                
                返回JSON格式:
                ```json
                {
                    "score": 分数,
                    "feedback": "简短评语(50字以内)"
                }
                ```
                """,
                nullSafe(request.getExperimentTitle(), "未指定"),
                nullSafe(request.getReportContent(), "（空报告）")
        );
    }

    /**
     * 构建代码评测提示词
     */
    public String buildCodeAssessmentPrompt(String code, String language, String requirements) {
        return String.format("""
                # 角色设定
                你是一位编程课程的教师，请评估学生提交的代码。
                
                # 编程语言
                %s
                
                # 作业要求
                %s
                
                # 学生代码
                ```%s
                %s
                ```
                
                # 评估维度
                1. 代码正确性 (40分): 代码是否能正确实现要求的功能
                2. 代码规范性 (20分): 命名规范、代码格式、注释
                3. 代码效率 (20分): 算法效率、资源使用
                4. 代码可读性 (20分): 结构清晰、逻辑明确
                
                请返回JSON格式的评估结果:
                ```json
                {
                    "score": 总分(0-100),
                    "feedback": "整体评价",
                    "suggestions": ["改进建议1", "改进建议2"],
                    "rubricScores": {
                        "correctness": 正确性得分,
                        "style": 规范性得分,
                        "efficiency": 效率得分,
                        "readability": 可读性得分
                    }
                }
                ```
                """,
                language,
                requirements,
                language.toLowerCase(),
                code
        );
    }

    /**
     * 构建问答题评测提示词
     */
    public String buildQuestionAnswerPrompt(String question, String answer, String referenceAnswer, int maxScore) {
        return String.format("""
                # 角色设定
                你是一位计算机网络与信息安全课程的教师，请评估学生的问答题答案。
                
                # 题目
                %s
                
                # 参考答案
                %s
                
                # 学生答案
                %s
                
                # 评分标准 (满分%d分)
                - 答案正确性和完整性
                - 专业术语使用准确性
                - 逻辑表达清晰度
                
                请返回JSON格式:
                ```json
                {
                    "score": 得分(0-%d),
                    "feedback": "评语",
                    "keyPointsCovered": ["覆盖的要点1", "覆盖的要点2"],
                    "missingPoints": ["遗漏的要点1", "遗漏的要点2"]
                }
                ```
                """,
                question,
                nullSafe(referenceAnswer, "无参考答案"),
                answer,
                maxScore,
                maxScore
        );
    }

    /**
     * 构建评分标准文本
     */
    private StringBuilder buildRubricText(GradingRubric rubric) {
        StringBuilder rubricText = new StringBuilder();
        
        if (rubric != null && rubric.getItems() != null && !rubric.getItems().isEmpty()) {
            for (GradingRubric.RubricItem item : rubric.getItems()) {
                rubricText.append(String.format("- **%s** (%d分): %s\n",
                        item.getName(),
                        item.getMaxScore(),
                        nullSafe(item.getCriteria(), "按标准评分")));
            }
        } else {
            // 使用默认评分标准
            rubricText.append("- **实验目的理解** (20分): 清晰阐述实验目的，理解实验的意义和目标\n");
            rubricText.append("- **实验步骤完整性** (30分): 实验步骤描述完整、清晰，操作过程记录详细\n");
            rubricText.append("- **结果分析准确性** (30分): 实验结果分析准确，数据处理正确，图表清晰\n");
            rubricText.append("- **总结与思考** (20分): 总结全面，有独立思考和改进建议\n");
        }
        
        return rubricText;
    }

    /**
     * 空值安全处理
     */
    private String nullSafe(String value, String defaultValue) {
        return (value != null && !value.trim().isEmpty()) ? value : defaultValue;
    }
}
