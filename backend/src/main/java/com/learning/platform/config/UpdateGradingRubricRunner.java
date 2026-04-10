package com.learning.platform.config;

import com.learning.platform.entity.Experiment;
import com.learning.platform.repository.ExperimentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 临时更新评分标准的Runner
 */
@Component
@Order(10)
@RequiredArgsConstructor
@Slf4j
public class UpdateGradingRubricRunner implements CommandLineRunner {

    private final ExperimentRepository experimentRepository;

    @Override
    public void run(String... args) {
        log.info("=== 开始更新评分标准 ===");
        
        Experiment experiment = experimentRepository.findById("8308a04b-a73f-46bd-860d-6dad138e4838")
                .orElse(null);
        
        if (experiment == null) {
            log.warn("未找到实验");
            return;
        }
        
        String gradingRubric = """
                {
                  "purpose": {
                    "weight": 15,
                    "description": "实验目的理解",
                    "criteria": "清楚阐述实验目的，理解各协议的学习意义"
                  },
                  "procedure": {
                    "weight": 25,
                    "description": "实验步骤完整性",
                    "criteria": "完成所有实验任务，步骤描述清晰完整"
                  },
                  "analysis": {
                    "weight": 35,
                    "description": "报文分析准确性",
                    "criteria": "准确分析各协议报文格式，正确解释字段含义"
                  },
                  "conclusion": {
                    "weight": 20,
                    "description": "总结与思考",
                    "criteria": "总结全面，有深入思考和个人见解"
                  },
                  "format": {
                    "weight": 5,
                    "description": "报告格式规范",
                    "criteria": "格式规范，结构清晰，语言流畅"
                  }
                }
                """;
        
        experiment.setGradingRubric(gradingRubric);
        experimentRepository.save(experiment);
        
        log.info("=== 评分标准更新完成 ===");
        log.info("新的评分标准: {}", gradingRubric);
    }
}
