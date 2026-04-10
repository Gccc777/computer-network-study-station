package com.learning.platform.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 评分标准DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GradingRubric {

    /**
     * 评分项列表
     */
    private List<RubricItem> items;

    /**
     * 总分
     */
    private Integer totalScore;

    /**
     * 评分标准描述
     */
    private String description;

    /**
     * 评分项
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RubricItem {
        /**
         * 评分项名称
         */
        private String name;

        /**
         * 评分项键(用于JSON映射)
         */
        private String key;

        /**
         * 该项最高分
         */
        private Integer maxScore;

        /**
         * 权重(百分比)
         */
        private Integer weight;

        /**
         * 评分标准描述
         */
        private String criteria;
    }

    /**
     * 创建默认评分标准
     */
    public static GradingRubric createDefault() {
        return GradingRubric.builder()
                .totalScore(100)
                .description("实验报告评分标准")
                .items(List.of(
                        RubricItem.builder()
                                .name("实验目的理解")
                                .key("purpose")
                                .maxScore(20)
                                .weight(20)
                                .criteria("清晰阐述实验目的，理解实验的意义和目标")
                                .build(),
                        RubricItem.builder()
                                .name("实验步骤完整性")
                                .key("procedure")
                                .maxScore(30)
                                .weight(30)
                                .criteria("实验步骤描述完整、清晰，操作过程记录详细")
                                .build(),
                        RubricItem.builder()
                                .name("结果分析准确性")
                                .key("analysis")
                                .maxScore(30)
                                .weight(30)
                                .criteria("实验结果分析准确，数据处理正确，图表清晰")
                                .build(),
                        RubricItem.builder()
                                .name("总结与思考")
                                .key("conclusion")
                                .maxScore(20)
                                .weight(20)
                                .criteria("总结全面，有独立思考和改进建议")
                                .build()
                ))
                .build();
    }
}
