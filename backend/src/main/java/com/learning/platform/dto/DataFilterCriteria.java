package com.learning.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 数据筛选条件数据传输对象
 * Data Filter Criteria Data Transfer Object
 * 
 * 用于多维度数据筛选
 * Used for multi-dimensional data filtering
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataFilterCriteria {
    
    /**
     * 班级ID列表
     */
    private List<String> classIds;
    
    /**
     * 学生ID列表
     */
    private List<String> studentIds;
    
    /**
     * 知识点ID列表
     */
    private List<String> knowledgePointIds;
    
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 最小进度（0-100）
     */
    private Integer minProgress;
    
    /**
     * 最大进度（0-100）
     */
    private Integer maxProgress;
    
    /**
     * 最小得分
     */
    private Double minScore;
    
    /**
     * 最大得分
     */
    private Double maxScore;
    
    /**
     * 活跃度筛选
     * ACTIVE: 活跃
     * INACTIVE: 不活跃
     * ALL: 全部
     */
    private String activityFilter;
    
    /**
     * 完成状态筛选
     * COMPLETED: 已完成
     * IN_PROGRESS: 进行中
     * NOT_STARTED: 未开始
     * ALL: 全部
     */
    private String completionFilter;
    
    /**
     * 问题类型筛选（用于问题学生）
     */
    private List<String> issueTypes;
    
    /**
     * 严重程度筛选
     */
    private List<String> severityLevels;
    
    /**
     * 排序字段
     */
    private String sortBy;
    
    /**
     * 排序方向
     * ASC: 升序
     * DESC: 降序
     */
    private String sortDirection;
    
    /**
     * 页码（用于分页）
     */
    private Integer page;
    
    /**
     * 每页大小（用于分页）
     */
    private Integer pageSize;
}
