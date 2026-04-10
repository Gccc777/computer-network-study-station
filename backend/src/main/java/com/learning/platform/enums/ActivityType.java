package com.learning.platform.enums;

/**
 * 用户活动类型枚举
 */
public enum ActivityType {
    // 认证相关
    LOGIN,              // 登录
    LOGOUT,             // 登出
    REGISTER,           // 注册
    PASSWORD_CHANGE,    // 密码修改
    
    // 用户信息相关
    PROFILE_UPDATE,     // 资料更新
    ROLE_CHANGE,        // 角色变更
    ACCOUNT_ENABLE,     // 账户启用
    ACCOUNT_DISABLE,    // 账户禁用
    
    // 学习相关
    VIEW_CONTENT,       // 查看内容
    COMPLETE_CHAPTER,   // 完成章节
    SUBMIT_QUIZ,        // 提交测验
    SUBMIT_EXPERIMENT,  // 提交实验
    
    // 讨论相关
    CREATE_DISCUSSION,  // 创建讨论
    REPLY_DISCUSSION,   // 回复讨论
    
    // 系统相关
    SYSTEM_ACCESS,      // 系统访问
    API_CALL,           // API调用
    ERROR               // 错误
}
