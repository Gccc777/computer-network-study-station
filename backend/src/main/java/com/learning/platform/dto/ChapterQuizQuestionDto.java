package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 章节阶段测试题目DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChapterQuizQuestionDto {
    private String id;
    private String type;
    private String year;
    private String question;
    private Map<String, String> options;
    private String answer;
    private String analysis;
}
