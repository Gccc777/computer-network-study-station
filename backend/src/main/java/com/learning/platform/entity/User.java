package com.learning.platform.entity;

import com.learning.platform.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * 用户实体类 (User Entity)
 * 
 * 该类表示系统中的用户信息，实现了Spring Security的UserDetails接口，
 * 用于支持用户认证和授权功能。
 * 
 * This class represents user information in the system and implements
 * Spring Security's UserDetails interface for authentication and authorization.
 * 
 * 功能说明 (Features):
 * - 存储用户基本信息（用户名、邮箱、密码等）
 * - 支持多种用户角色（学生、教师、管理员）
 * - 集成Spring Security进行身份验证
 * - 自动记录创建和更新时间
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Entity
@Table(name = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails {

    /**
     * 用户唯一标识符 (User unique identifier)
     * 使用UUID自动生成，确保全局唯一性
     * Auto-generated UUID to ensure global uniqueness
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 用户名 (Username)
     * 用于登录系统，必须唯一且不能为空，最大长度50字符
     * Used for system login, must be unique and not null, max 50 characters
     */
    @Column(unique = true, nullable = false, length = 50)
    private String username;

    /**
     * 电子邮箱 (Email address)
     * 用于接收通知和找回密码，必须唯一且不能为空
     * Used for notifications and password recovery, must be unique and not null
     */
    @Column(unique = true, nullable = false)
    private String email;

    /**
     * 密码哈希值 (Password hash)
     * 存储经过加密的密码，不存储明文密码以确保安全
     * Stores encrypted password, plain text is never stored for security
     */
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    /**
     * 用户角色 (User role)
     * 定义用户在系统中的权限级别：STUDENT(学生)、TEACHER(教师)、ADMIN(管理员)
     * Defines user permission level: STUDENT, TEACHER, ADMIN
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    /**
     * 名字 (First name)
     * 用户的名字，用于显示和个人资料
     * User's first name for display and profile
     */
    @Column(name = "first_name")
    private String firstName;

    /**
     * 姓氏 (Last name)
     * 用户的姓氏，用于显示和个人资料
     * User's last name for display and profile
     */
    @Column(name = "last_name")
    private String lastName;

    /**
     * 头像URL (Avatar URL)
     * 用户头像图片的存储路径或URL
     * Storage path or URL of user's avatar image
     */
    private String avatar;

    /**
     * 学号 (Student ID)
     * 学生用户的学号，用于学籍管理
     * Student's ID number for academic management
     */
    @Column(name = "student_id")
    private String studentId;

    /**
     * 专业 (Major)
     * 学生所学专业名称
     * Student's major/field of study
     */
    private String major;

    /**
     * 年级 (Grade)
     * 学生当前年级（如：1表示大一，2表示大二等）
     * Student's current grade level (e.g., 1 for freshman, 2 for sophomore)
     */
    private Integer grade;

    /**
     * 账户启用状态 (Account enabled status)
     * true表示账户正常可用，false表示账户被禁用
     * true means account is active, false means account is disabled
     */
    @Column(nullable = false)
    private Boolean enabled = true;

    /**
     * 创建时间 (Creation timestamp)
     * 记录用户账户创建的时间，自动生成且不可更新
     * Records when the user account was created, auto-generated and immutable
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间 (Update timestamp)
     * 记录用户信息最后更新的时间，每次更新自动刷新
     * Records when user info was last updated, auto-refreshed on each update
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ==================== UserDetails接口实现 (UserDetails Interface Implementation) ====================

    /**
     * 获取用户权限集合 (Get user authorities)
     * 返回用户的角色权限，格式为"ROLE_角色名"
     * Returns user's role authorities in format "ROLE_roleName"
     * 
     * @return 权限集合 (Collection of authorities)
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    /**
     * 获取密码 (Get password)
     * 返回用户的加密密码用于认证
     * Returns user's encrypted password for authentication
     * 
     * @return 加密后的密码 (Encrypted password)
     */
    @Override
    public String getPassword() {
        return passwordHash;
    }

    /**
     * 获取用户名 (Get username)
     * 返回用于登录的用户名
     * Returns username used for login
     * 
     * @return 用户名 (Username)
     */
    @Override
    public String getUsername() {
        return username;
    }

    /**
     * 检查账户是否未过期 (Check if account is not expired)
     * 当前实现始终返回true，表示账户永不过期
     * Current implementation always returns true, meaning account never expires
     * 
     * @return true表示账户未过期 (true if account is not expired)
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * 检查账户是否未锁定 (Check if account is not locked)
     * 当前实现始终返回true，表示账户未被锁定
     * Current implementation always returns true, meaning account is not locked
     * 
     * @return true表示账户未锁定 (true if account is not locked)
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     * 检查凭证是否未过期 (Check if credentials are not expired)
     * 当前实现始终返回true，表示密码永不过期
     * Current implementation always returns true, meaning password never expires
     * 
     * @return true表示凭证未过期 (true if credentials are not expired)
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * 检查账户是否启用 (Check if account is enabled)
     * 返回账户的启用状态
     * Returns the enabled status of the account
     * 
     * @return true表示账户已启用 (true if account is enabled)
     */
    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
