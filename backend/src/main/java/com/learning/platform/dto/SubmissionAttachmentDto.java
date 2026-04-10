package com.learning.platform.dto;

import lombok.*;

import java.time.LocalDateTime;

/**
 * 提交附件DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionAttachmentDto {
    private String id;
    private String submissionId;
    private String originalName;
    private String storedName;
    private String filePath;
    private String fileType;
    private Long fileSize;
    private String downloadUrl;
    private LocalDateTime createdAt;
}
