package com.learning.platform.enums;

/**
 * 用户角色枚举 (User Role Enumeration)
 * 
 * 定义系统中的用户角色类型，用于权限控制和功能访问。
 * 不同角色拥有不同的系统权限和功能访问范围。
 * 
 * Defines user role types in the system for permission control and feature access.
 * Different roles have different system permissions and feature access scopes.
 * 
 * 权限层级 (Permission Hierarchy):
 * ADMIN > TEACHER > STUDENT
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
public enum UserRole {
    
    /**
     * 学生角色 (Student Role)
     * 
     * 权限范围 (Permission Scope):
     * - 查看课程内容和知识图谱
     * - 提交实验报告
     * - 参与讨论区
     * - 查看个人学习数据
     * 
     * Can view courses, submit experiments, participate in discussions,
     * and view personal learning data.
     */
    STUDENT,
    
    /**
     * 教师角色 (Teacher Role)
     * 
     * 权限范围 (Permission Scope):
     * - 创建和管理课程内容
     * - 创建实验任务
     * - 复查和调整AI评分
     * - 查看学生学习数据
     * - 管理讨论区
     * 
     * Can create/manage courses, create experiments, review AI scores,
     * view student data, and manage discussions.
     */
    TEACHER,
    
    /**
     * 管理员角色 (Administrator Role)
     * 
     * 权限范围 (Permission Scope):
     * - 拥有所有权限
     * - 用户管理（创建、禁用、角色分配）
     * - 系统配置
     * - 数据备份和恢复
     * 
     * Has all permissions including user management, system configuration,
     * and data backup/recovery.
     */
    ADMIN
}
