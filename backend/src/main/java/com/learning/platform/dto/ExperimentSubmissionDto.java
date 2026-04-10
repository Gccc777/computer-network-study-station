package com.learning.platform.dto;

import com.learning.platform.enums.SubmissionStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 实验提交DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExperimentSubmissionDto {
    private String id;
    private String experimentId;
    private String experimentTitle;
    private String studentId;
    private String studentName;
    private String reportContent;
    private SubmissionStatus status;
    private Integer version;
    private Double aiScore;
    private String aiFeedback;
    private String aiSuggestions;
    private String aiRubricScores;
    private Double finalScore;
    private String teacherFeedback;
    private String reviewerId;
    private String reviewerName;
    private LocalDateTime reviewedAt;
    private LocalDateTime submittedAt;
    private List<SubmissionAttachmentDto> attachments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    /**
     * 是否需要触发AI评测(仅用于内部标记，不持久化)
     */
    @Builder.Default
    private Boolean shouldTriggerAIAssessment = false;
}
