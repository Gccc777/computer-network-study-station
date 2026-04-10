package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChapterMasteryCheckinOptionDto {
    private String courseId;
    private String chapterId;
    private String chapterTitle;
    private List<String> knowledgePoints;
}
