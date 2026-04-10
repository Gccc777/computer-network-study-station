package com.learning.platform.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 实验报告版本历史实体类
 */
@Entity
@Table(name = "submission_versions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 所属提交ID
     */
    @Column(name = "submission_id", nullable = false)
    private String submissionId;

    /**
     * 版本号
     */
    @Column(nullable = false)
    private Integer version;

    /**
     * 报告内容快照
     */
    @Column(name = "report_content", columnDefinition = "LONGTEXT")
    private String reportContent;

    /**
     * 版本说明
     */
    @Column(name = "version_note")
    private String versionNote;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
