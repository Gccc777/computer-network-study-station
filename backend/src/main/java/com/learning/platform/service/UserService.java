package com.learning.platform.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learning.platform.dto.*;
import com.learning.platform.entity.User;
import com.learning.platform.enums.ActivityType;
import com.learning.platform.enums.UserRole;
import com.learning.platform.exception.BusinessException;
import com.learning.platform.repository.UserRepository;
import com.learning.platform.security.JwtTokenProvider;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 用户服务类 (User Service)
 * 
 * 该服务类负责处理所有与用户相关的业务逻辑，包括用户注册、认证、
 * 授权、资料管理等核心功能。是用户管理模块的核心组件。
 * 
 * This service class handles all user-related business logic, including
 * user registration, authentication, authorization, and profile management.
 * It is the core component of the user management module.
 * 
 * 主要功能 (Main Features):
 * - 用户注册：验证并创建新用户账户
 * - 用户认证：验证用户凭据并生成JWT令牌
 * - 权限管理：检查和分配用户角色权限
 * - 资料管理：更新用户个人信息并记录变更日志
 * 
 * 验证需求 (Validates Requirements):
 * - 需求 1.1: 用户注册
 * - 需求 1.2: 用户认证
 * - 需求 1.3: 用户信息更新
 * - 需求 1.4: 权限管理
 * - 需求 1.5: 行为日志记录
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    /** 用户数据访问层 (User repository for database operations) */
    private final UserRepository userRepository;
    
    /** 密码编码器 (Password encoder for secure password hashing) */
    private final PasswordEncoder passwordEncoder;
    
    /** JWT令牌提供者 (JWT token provider for token generation) */
    private final JwtTokenProvider jwtTokenProvider;
    
    /** 认证管理器 (Authentication manager for user authentication) */
    private final AuthenticationManager authenticationManager;
    
    /** 用户活动日志服务 (User activity log service for audit logging) */
    private final UserActivityLogService activityLogService;
    
    /** JSON对象映射器 (JSON object mapper for serialization) */
    private final ObjectMapper objectMapper;

    /**
     * 用户注册 (User Registration)
     * 
     * 验证用户提交的注册信息，创建新的用户账户。
     * 包括用户名和邮箱的唯一性验证，密码加密存储。
     * 
     * Validates user registration data and creates a new user account.
     * Includes uniqueness validation for username and email, and secure password storage.
     * 
     * 验证: 需求 1.1 - WHEN 用户提交注册信息 THEN THE Platform SHALL 验证信息完整性并创建用户账户
     * Validates: Requirement 1.1 - User registration with data validation
     * 
     * @param registrationDto 用户注册数据传输对象 (User registration DTO)
     * @return 创建成功的用户实体 (Created user entity)
     * @throws BusinessException 当用户名或邮箱已存在时抛出 (Thrown when username or email exists)
     */
    @Transactional
    public User registerUser(UserRegistrationDto registrationDto) {
        log.info("Registering new user: {}", registrationDto.getUsername());
        
        // 验证用户名是否已存在 (Check if username already exists)
        if (userRepository.existsByUsername(registrationDto.getUsername())) {
            throw new BusinessException("用户名已存在");
        }
        
        // 验证邮箱是否已存在 (Check if email already exists)
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new BusinessException("邮箱已被注册");
        }
        
        // 创建用户实体 (Create user entity)
        // 密码使用BCrypt加密存储，确保安全性
        // Password is encrypted using BCrypt for security
        User user = User.builder()
                .username(registrationDto.getUsername())
                .email(registrationDto.getEmail())
                .passwordHash(passwordEncoder.encode(registrationDto.getPassword()))
                .role(registrationDto.getRole())
                .firstName(registrationDto.getFirstName())
                .lastName(registrationDto.getLastName())
                .studentId(registrationDto.getStudentId())
                .major(registrationDto.getMajor())
                .grade(registrationDto.getGrade())
                .enabled(true)
                .build();
        
        User savedUser = userRepository.save(user);
        log.info("User registered successfully: {}", savedUser.getId());
        
        return savedUser;
    }

    /**
     * 用户登录认证 (User Login Authentication)
     * 
     * 验证用户的登录凭据（用户名和密码），认证成功后生成JWT令牌。
     * 令牌用于后续API请求的身份验证。
     * 
     * Validates user login credentials (username and password), generates JWT token
     * upon successful authentication. Token is used for subsequent API request authentication.
     * 
     * 验证: 需求 1.2 - WHEN 用户尝试登录 THEN THE Platform SHALL 验证身份凭据并授予相应权限
     * Validates: Requirement 1.2 - User authentication with credential validation
     * 
     * @param loginRequest 登录请求数据 (Login request data)
     * @return 认证响应，包含JWT令牌和用户信息 (Auth response with JWT token and user info)
     * @throws BusinessException 当用户不存在或密码错误时抛出 (Thrown when user not found or wrong password)
     */
    public AuthResponseDto authenticateUser(LoginRequestDto loginRequest) {
        log.info("Authenticating user: {}", loginRequest.getUsername());
        
        // 执行Spring Security认证 (Perform Spring Security authentication)
        // 这会自动验证用户名和密码
        // This automatically validates username and password
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );
        
        // 将认证信息存入安全上下文 (Store authentication in security context)
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        // 获取用户信息 (Get user information)
        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 生成JWT令牌 (Generate JWT token)
        // 令牌有效期为24小时
        // Token validity is 24 hours
        String token = jwtTokenProvider.generateToken(user);
        
        log.info("User authenticated successfully: {}", user.getId());
        
        // 构建并返回认证响应 (Build and return authentication response)
        return AuthResponseDto.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(86400000L) // 24小时 = 86400000毫秒 (24 hours = 86400000 milliseconds)
                .user(AuthResponseDto.UserDto.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .role(user.getRole())
                        .firstName(user.getFirstName())
                        .lastName(user.getLastName())
                        .avatar(user.getAvatar())
                        .enabled(user.getEnabled())
                        .build())
                .build();
    }

    /**
     * 根据ID获取用户 (Get User by ID)
     * 
     * @param userId 用户ID (User ID)
     * @return 用户实体的Optional包装 (Optional wrapper of user entity)
     */
    public Optional<User> getUserById(String userId) {
        return userRepository.findById(userId);
    }

    /**
     * 根据用户名获取用户 (Get User by Username)
     * 
     * @param username 用户名 (Username)
     * @return 用户实体的Optional包装 (Optional wrapper of user entity)
     */
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * 检查用户是否有指定权限 (Check User Permission)
     * 
     * 根据用户角色检查是否有权访问指定资源执行指定操作。
     * 实现基于角色的访问控制(RBAC)。
     * 
     * Checks if user has permission to access specified resource and perform specified action.
     * Implements Role-Based Access Control (RBAC).
     * 
     * 验证: 需求 1.4 - WHEN 管理员分配用户角色 THEN THE Platform SHALL 应用相应的访问控制权限
     * Validates: Requirement 1.4 - Role-based access control
     * 
     * 权限规则 (Permission Rules):
     * - ADMIN: 拥有所有权限 (Has all permissions)
     * - TEACHER: 可管理课程、实验、评分 (Can manage courses, experiments, assessments)
     * - STUDENT: 可访问课程、提交实验 (Can access courses, submit experiments)
     * 
     * @param userId 用户ID (User ID)
     * @param resource 资源名称 (Resource name)
     * @param action 操作类型 (Action type)
     * @return true表示有权限，false表示无权限 (true if permitted, false otherwise)
     */
    public boolean hasPermission(String userId, String resource, String action) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return false;
        }
        
        User user = userOpt.get();
        UserRole role = user.getRole();
        
        // 管理员拥有所有权限 (Admin has all permissions)
        if (role == UserRole.ADMIN) {
            return true;
        }
        
        // 教师权限检查 (Teacher permission check)
        if (role == UserRole.TEACHER) {
            return isTeacherPermitted(resource, action);
        }
        
        // 学生权限检查 (Student permission check)
        if (role == UserRole.STUDENT) {
            return isStudentPermitted(resource, action);
        }
        
        return false;
    }

    /**
     * 分配用户角色 (Assign User Role)
     * 
     * 为指定用户分配新的角色，用于权限管理。
     * 只有管理员可以执行此操作。
     * 
     * Assigns a new role to specified user for permission management.
     * Only administrators can perform this operation.
     * 
     * 验证: 需求 1.4 - 角色分配和权限控制
     * Validates: Requirement 1.4 - Role assignment and access control
     * 
     * @param userId 用户ID (User ID)
     * @param newRole 新角色 (New role)
     * @return 更新后的用户实体 (Updated user entity)
     * @throws BusinessException 当用户不存在时抛出 (Thrown when user not found)
     */
    @Transactional
    public User assignRole(String userId, UserRole newRole) {
        log.info("Assigning role {} to user {}", newRole, userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        user.setRole(newRole);
        User updatedUser = userRepository.save(user);
        
        log.info("Role assigned successfully to user {}", userId);
        return updatedUser;
    }

    /**
     * 检查教师权限 (Check Teacher Permissions)
     * 
     * 定义教师角色可以访问的资源和操作。
     * Defines resources and actions accessible by teacher role.
     * 
     * @param resource 资源名称 (Resource name)
     * @param action 操作类型 (Action type)
     * @return true表示有权限 (true if permitted)
     */
    private boolean isTeacherPermitted(String resource, String action) {
        // 教师可以管理课程、实验、评分等
        // Teachers can manage courses, experiments, assessments, etc.
        return switch (resource) {
            case "course", "experiment", "assessment", "student_data" -> true;
            case "user" -> action.equals("read"); // 只能查看用户信息 (Can only read user info)
            case "system" -> false; // 不能访问系统设置 (Cannot access system settings)
            default -> false;
        };
    }

    /**
     * 检查学生权限 (Check Student Permissions)
     * 
     * 定义学生角色可以访问的资源和操作。
     * Defines resources and actions accessible by student role.
     * 
     * @param resource 资源名称 (Resource name)
     * @param action 操作类型 (Action type)
     * @return true表示有权限 (true if permitted)
     */
    private boolean isStudentPermitted(String resource, String action) {
        // 学生可以访问课程、提交实验、查看自己的数据
        // Students can access courses, submit experiments, view own data
        return switch (resource) {
            case "course", "knowledge_graph" -> action.equals("read"); // 只读访问 (Read-only access)
            case "experiment" -> action.equals("read") || action.equals("submit"); // 可读和提交 (Can read and submit)
            case "discussion" -> action.equals("read") || action.equals("create"); // 可读和创建 (Can read and create)
            case "own_data" -> true; // 可以访问自己的数据 (Can access own data)
            default -> false;
        };
    }


    /**
     * 更新用户信息 (Update User Profile)
     * 
     * 更新用户的个人资料信息，并记录变更日志用于审计。
     * 支持部分更新，只更新提供的字段。
     * 
     * Updates user profile information and logs changes for audit.
     * Supports partial updates, only updating provided fields.
     * 
     * 验证: 需求 1.3 - WHEN 用户修改个人信息 THEN THE Platform SHALL 更新用户资料并记录变更日志
     * Validates: Requirement 1.3 - Profile update with change logging
     * 
     * @param userId 用户ID (User ID)
     * @param updateDto 更新数据 (Update data)
     * @param request HTTP请求，用于记录IP等信息 (HTTP request for logging IP, etc.)
     * @return 更新后的用户实体 (Updated user entity)
     * @throws BusinessException 当用户不存在或邮箱冲突时抛出 (Thrown when user not found or email conflict)
     */
    @Transactional
    public User updateUserProfile(String userId, UserUpdateDto updateDto, HttpServletRequest request) {
        log.info("Updating user profile: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 记录旧值用于审计 (Record old value for audit)
        String oldValue = serializeUserProfile(user);
        
        // 更新邮箱（如果提供且不同）(Update email if provided and different)
        if (updateDto.getEmail() != null && !updateDto.getEmail().equals(user.getEmail())) {
            // 检查邮箱是否被其他用户使用 (Check if email is used by another user)
            if (userRepository.existsByEmail(updateDto.getEmail())) {
                throw new BusinessException("邮箱已被其他用户使用");
            }
            user.setEmail(updateDto.getEmail());
        }
        
        // 更新其他字段（仅当提供时）(Update other fields only when provided)
        if (updateDto.getFirstName() != null) {
            user.setFirstName(updateDto.getFirstName());
        }
        if (updateDto.getLastName() != null) {
            user.setLastName(updateDto.getLastName());
        }
        if (updateDto.getAvatar() != null) {
            user.setAvatar(updateDto.getAvatar());
        }
        if (updateDto.getStudentId() != null) {
            user.setStudentId(updateDto.getStudentId());
        }
        if (updateDto.getMajor() != null) {
            user.setMajor(updateDto.getMajor());
        }
        if (updateDto.getGrade() != null) {
            user.setGrade(updateDto.getGrade());
        }
        
        User updatedUser = userRepository.save(user);
        
        // 记录变更日志 (Log the change for audit)
        // 验证: 需求 1.5 - THE Platform SHALL 记录所有用户行为日志用于安全审计
        // Validates: Requirement 1.5 - Log all user activities for security audit
        String newValue = serializeUserProfile(updatedUser);
        activityLogService.logDataChange(
                userId, 
                user.getUsername(), 
                ActivityType.PROFILE_UPDATE,
                "User", 
                userId, 
                oldValue, 
                newValue, 
                request
        );
        
        log.info("User profile updated successfully: {}", userId);
        return updatedUser;
    }

    /**
     * 获取用户资料 (Get User Profile)
     * 
     * 获取指定用户的个人资料信息。
     * Gets profile information for specified user.
     * 
     * @param userId 用户ID (User ID)
     * @return 用户资料DTO (User profile DTO)
     * @throws BusinessException 当用户不存在时抛出 (Thrown when user not found)
     */
    public UserProfileDto getUserProfile(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        return UserProfileDto.builder()
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .avatar(user.getAvatar())
                .studentId(user.getStudentId())
                .major(user.getMajor())
                .grade(user.getGrade())
                .build();
    }

    /**
     * 启用/禁用用户账户 (Enable/Disable User Account)
     * 
     * 设置用户账户的启用状态，禁用的账户无法登录。
     * Sets the enabled status of user account, disabled accounts cannot login.
     * 
     * @param userId 用户ID (User ID)
     * @param enabled 是否启用 (Whether to enable)
     * @param request HTTP请求 (HTTP request)
     * @return 更新后的用户实体 (Updated user entity)
     */
    @Transactional
    public User setUserEnabled(String userId, boolean enabled, HttpServletRequest request) {
        log.info("Setting user {} enabled status to {}", userId, enabled);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        boolean oldEnabled = user.getEnabled();
        user.setEnabled(enabled);
        User updatedUser = userRepository.save(user);
        
        // 记录变更日志 (Log the change)
        activityLogService.logDataChange(
                userId,
                user.getUsername(),
                enabled ? ActivityType.ACCOUNT_ENABLE : ActivityType.ACCOUNT_DISABLE,
                "User",
                userId,
                String.valueOf(oldEnabled),
                String.valueOf(enabled),
                request
        );
        
        log.info("User {} enabled status set to {}", userId, enabled);
        return updatedUser;
    }

    /**
     * 分页获取所有用户 (Get All Users with Pagination)
     * 
     * @param pageable 分页参数 (Pagination parameters)
     * @return 用户分页结果 (Paginated user results)
     */
    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    /**
     * 根据角色分页获取用户 (Get Users by Role with Pagination)
     * 
     * @param role 用户角色 (User role)
     * @param pageable 分页参数 (Pagination parameters)
     * @return 用户分页结果 (Paginated user results)
     */
    public Page<User> getUsersByRole(UserRole role, Pageable pageable) {
        return userRepository.findByRole(role, pageable);
    }

    /**
     * 搜索用户 (Search Users)
     * 
     * 根据关键词搜索用户（用户名、邮箱、姓名等）。
     * Searches users by keyword (username, email, name, etc.).
     * 
     * @param keyword 搜索关键词 (Search keyword)
     * @param pageable 分页参数 (Pagination parameters)
     * @return 用户分页结果 (Paginated user results)
     */
    public Page<User> searchUsers(String keyword, Pageable pageable) {
        return userRepository.searchUsers(keyword, pageable);
    }

    /**
     * 序列化用户资料用于审计日志 (Serialize User Profile for Audit Log)
     * 
     * 将用户资料转换为JSON字符串，用于记录变更前后的值。
     * Converts user profile to JSON string for recording before/after values.
     * 
     * @param user 用户实体 (User entity)
     * @return JSON格式的用户资料 (User profile in JSON format)
     */
    private String serializeUserProfile(User user) {
        try {
            UserProfileDto profile = UserProfileDto.builder()
                    .firstName(user.getFirstName())
                    .lastName(user.getLastName())
                    .avatar(user.getAvatar())
                    .studentId(user.getStudentId())
                    .major(user.getMajor())
                    .grade(user.getGrade())
                    .build();
            return objectMapper.writeValueAsString(profile);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize user profile", e);
            return "{}";
        }
    }
}
