package com.learning.platform.entity;

import com.learning.platform.enums.CourseStatus;
import com.learning.platform.enums.ModuleType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 课程实体类 (Course Entity)
 * 
 * 该类表示系统中的课程信息，是学习平台的核心实体之一。
 * 每个课程包含多个章节，属于特定的模块类型（计算机网络或信息安全）。
 * 
 * This class represents course information in the system and is one of the
 * core entities of the learning platform. Each course contains multiple
 * chapters and belongs to a specific module type (Computer Networks or Information Security).
 * 
 * 功能说明 (Features):
 * - 存储课程基本信息（标题、描述、封面等）
 * - 管理课程与章节的一对多关系
 * - 支持课程状态管理（草稿、已发布、已归档）
 * - 记录授课教师和预计学习时长
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Entity
@Table(name = "courses")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Course {

    /**
     * 课程唯一标识符 (Course unique identifier)
     * 使用UUID自动生成，确保全局唯一性
     * Auto-generated UUID to ensure global uniqueness
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 课程标题 (Course title)
     * 课程的显示名称，不能为空，最大长度255字符
     * Display name of the course, cannot be null, max 255 characters
     */
    @Column(nullable = false, length = 255)
    private String title;

    /**
     * 课程描述 (Course description)
     * 课程的详细介绍，支持长文本
     * Detailed introduction of the course, supports long text
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * 课程封面图片URL (Course cover image URL)
     * 用于在课程列表中展示的封面图片路径
     * Cover image path for display in course list
     */
    @Column(name = "cover_image")
    private String coverImage;

    /**
     * 所属模块类型 (Module type)
     * 课程所属的学科模块：COMPUTER_NETWORK(计算机网络) 或 INFORMATION_SECURITY(信息安全)
     * Subject module the course belongs to: COMPUTER_NETWORK or INFORMATION_SECURITY
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "module_type", nullable = false)
    private ModuleType moduleType;

    /**
     * 课程状态 (Course status)
     * 课程的发布状态：DRAFT(草稿)、PUBLISHED(已发布)、ARCHIVED(已归档)
     * Publication status: DRAFT, PUBLISHED, ARCHIVED
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private CourseStatus status = CourseStatus.DRAFT;

    /**
     * 授课教师ID (Instructor ID)
     * 负责该课程的教师用户ID
     * ID of the teacher responsible for this course
     */
    @Column(name = "instructor_id", nullable = false)
    private String instructorId;

    /**
     * 预计学习时长 (Estimated learning hours)
     * 完成整个课程预计需要的小时数
     * Estimated hours needed to complete the entire course
     */
    @Column(name = "estimated_hours")
    private Integer estimatedHours;

    /**
     * 课程章节列表 (Course chapters list)
     * 课程包含的所有章节，按orderIndex排序
     * 使用级联操作，删除课程时自动删除所有章节
     * All chapters in the course, sorted by orderIndex
     * Uses cascade operations, deleting course will delete all chapters
     */
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderIndex ASC")
    @Builder.Default
    private List<Chapter> chapters = new ArrayList<>();

    /**
     * 排序顺序 (Sort order)
     * 用于在课程列表中的显示顺序，数值越小越靠前
     * Display order in course list, smaller values appear first
     */
    @Column(name = "order_index")
    @Builder.Default
    private Integer orderIndex = 0;

    /**
     * 创建时间 (Creation timestamp)
     * 记录课程创建的时间，自动生成且不可更新
     * Records when the course was created, auto-generated and immutable
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间 (Update timestamp)
     * 记录课程信息最后更新的时间，每次更新自动刷新
     * Records when course info was last updated, auto-refreshed on each update
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * 添加章节 (Add chapter)
     * 向课程中添加一个新章节，并建立双向关联
     * Adds a new chapter to the course and establishes bidirectional association
     * 
     * @param chapter 要添加的章节 (Chapter to add)
     */
    public void addChapter(Chapter chapter) {
        chapters.add(chapter);
        chapter.setCourse(this);
    }

    /**
     * 移除章节 (Remove chapter)
     * 从课程中移除一个章节，并解除双向关联
     * Removes a chapter from the course and breaks bidirectional association
     * 
     * @param chapter 要移除的章节 (Chapter to remove)
     */
    public void removeChapter(Chapter chapter) {
        chapters.remove(chapter);
        chapter.setCourse(null);
    }
}
