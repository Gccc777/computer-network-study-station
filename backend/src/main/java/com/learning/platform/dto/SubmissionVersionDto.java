package com.learning.platform.dto;

import lombok.*;

import java.time.LocalDateTime;

/**
 * 提交版本DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionVersionDto {
    private String id;
    private String submissionId;
    private Integer version;
    private String reportContent;
    private String versionNote;
    private LocalDateTime createdAt;
}
