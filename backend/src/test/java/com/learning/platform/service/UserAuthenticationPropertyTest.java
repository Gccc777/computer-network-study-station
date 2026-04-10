package com.learning.platform.service;

import com.learning.platform.dto.AuthResponseDto;
import com.learning.platform.dto.LoginRequestDto;
import com.learning.platform.entity.User;
import com.learning.platform.enums.UserRole;
import com.learning.platform.repository.UserRepository;
import com.learning.platform.security.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.jqwik.api.*;
import net.jqwik.api.lifecycle.BeforeProperty;
import org.mockito.Mockito;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 用户认证和权限分配属性测试
 * Feature: network-security-learning-platform, Property 2: 用户认证和权限分配
 * 验证: 需求 1.2, 1.4
 */
class UserAuthenticationPropertyTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private JwtTokenProvider jwtTokenProvider;
    private AuthenticationManager authenticationManager;
    private UserActivityLogService activityLogService;
    private ObjectMapper objectMapper;
    private UserService userService;

    @BeforeProperty
    void setUp() {
        userRepository = Mockito.mock(UserRepository.class);
        passwordEncoder = Mockito.mock(PasswordEncoder.class);
        jwtTokenProvider = Mockito.mock(JwtTokenProvider.class);
        authenticationManager = Mockito.mock(AuthenticationManager.class);
        activityLogService = Mockito.mock(UserActivityLogService.class);
        objectMapper = Mockito.mock(ObjectMapper.class);
        
        userService = new UserService(
                userRepository, 
                passwordEncoder, 
                jwtTokenProvider, 
                authenticationManager, 
                activityLogService, 
                objectMapper
        );
    }

    /**
     * 属性 2: 用户认证和权限分配
     * 对于任何有效的用户凭据，登录成功后系统应该根据用户角色分配相应的访问权限
     * 
     * Feature: network-security-learning-platform, Property 2: 用户认证和权限分配
     * **验证: 需求 1.2, 1.4**
     */
    @Property(tries = 100)
    @Label("属性 2: 用户认证和权限分配")
    void userAuthenticationAndPermissionAssignment(
            @ForAll("validUsernames") String username,
            @ForAll("validPasswords") String password,
            @ForAll UserRole role
    ) {
        // Given: A user with valid credentials exists in the system
        String userId = "user-" + System.nanoTime();
        User existingUser = User.builder()
                .id(userId)
                .username(username)
                .email(username + "@example.com")
                .passwordHash("hashed_" + password.hashCode())
                .role(role)
                .enabled(true)
                .build();

        LoginRequestDto loginRequest = LoginRequestDto.builder()
                .username(username)
                .password(password)
                .build();

        // Mock authentication manager to return successful authentication
        Authentication mockAuth = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(mockAuth);
        
        // Mock user repository to return the existing user
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(existingUser));
        
        // Mock JWT token generation
        String expectedToken = "jwt_token_" + System.nanoTime();
        when(jwtTokenProvider.generateToken(any(User.class))).thenReturn(expectedToken);

        // When: User authenticates with valid credentials
        AuthResponseDto authResponse = userService.authenticateUser(loginRequest);

        // Then: Authentication should succeed and return proper response
        assertThat(authResponse).isNotNull();
        assertThat(authResponse.getToken()).isEqualTo(expectedToken);
        assertThat(authResponse.getTokenType()).isEqualTo("Bearer");
        assertThat(authResponse.getUser()).isNotNull();
        assertThat(authResponse.getUser().getId()).isEqualTo(userId);
        assertThat(authResponse.getUser().getUsername()).isEqualTo(username);
        assertThat(authResponse.getUser().getRole()).isEqualTo(role);

        // Verify authentication was performed
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository).findByUsername(username);
        verify(jwtTokenProvider).generateToken(any(User.class));

        // Reset mocks for next iteration
        Mockito.reset(userRepository, authenticationManager, jwtTokenProvider);
    }

    /**
     * 属性 2.1: 管理员权限分配
     * 对于任何管理员用户，系统应该授予所有资源的所有操作权限
     * 
     * Feature: network-security-learning-platform, Property 2: 用户认证和权限分配
     * **验证: 需求 1.4**
     */
    @Property(tries = 100)
    @Label("属性 2.1: 管理员权限分配")
    void adminPermissionAssignment(
            @ForAll("validUserIds") String userId,
            @ForAll("validResources") String resource,
            @ForAll("validActions") String action
    ) {
        // Given: An admin user exists
        User adminUser = User.builder()
                .id(userId)
                .username("admin_" + userId)
                .role(UserRole.ADMIN)
                .enabled(true)
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(adminUser));

        // When: Checking permission for any resource and action
        boolean hasPermission = userService.hasPermission(userId, resource, action);

        // Then: Admin should have permission for all resources and actions
        assertThat(hasPermission).isTrue();

        // Reset mocks for next iteration
        Mockito.reset(userRepository);
    }

    /**
     * 属性 2.2: 教师权限分配
     * 对于任何教师用户，系统应该授予教学相关资源的管理权限
     * 
     * Feature: network-security-learning-platform, Property 2: 用户认证和权限分配
     * **验证: 需求 1.4**
     */
    @Property(tries = 100)
    @Label("属性 2.2: 教师权限分配")
    void teacherPermissionAssignment(
            @ForAll("validUserIds") String userId,
            @ForAll("teacherPermittedResources") String resource,
            @ForAll("validActions") String action
    ) {
        // Given: A teacher user exists
        User teacherUser = User.builder()
                .id(userId)
                .username("teacher_" + userId)
                .role(UserRole.TEACHER)
                .enabled(true)
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(teacherUser));

        // When: Checking permission for teacher-permitted resources
        boolean hasPermission = userService.hasPermission(userId, resource, action);

        // Then: Teacher should have permission for teaching-related resources
        assertThat(hasPermission).isTrue();

        // Reset mocks for next iteration
        Mockito.reset(userRepository);
    }

    /**
     * 属性 2.3: 学生权限分配
     * 对于任何学生用户，系统应该授予学习相关资源的访问权限
     * 
     * Feature: network-security-learning-platform, Property 2: 用户认证和权限分配
     * **验证: 需求 1.4**
     */
    @Property(tries = 100)
    @Label("属性 2.3: 学生权限分配")
    void studentPermissionAssignment(
            @ForAll("validUserIds") String userId,
            @ForAll("studentPermittedResourceActions") ResourceAction resourceAction
    ) {
        // Given: A student user exists
        User studentUser = User.builder()
                .id(userId)
                .username("student_" + userId)
                .role(UserRole.STUDENT)
                .enabled(true)
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(studentUser));

        // When: Checking permission for student-permitted resources
        boolean hasPermission = userService.hasPermission(userId, resourceAction.resource, resourceAction.action);

        // Then: Student should have permission for learning-related resources
        assertThat(hasPermission).isTrue();

        // Reset mocks for next iteration
        Mockito.reset(userRepository);
    }

    /**
     * 属性 2.4: 权限拒绝
     * 对于任何非管理员用户，系统应该拒绝系统管理权限
     * 
     * Feature: network-security-learning-platform, Property 2: 用户认证和权限分配
     * **验证: 需求 1.4**
     */
    @Property(tries = 100)
    @Label("属性 2.4: 权限拒绝")
    void permissionDenialForNonAdmin(
            @ForAll("validUserIds") String userId,
            @ForAll("nonAdminRoles") UserRole role
    ) {
        // Given: A non-admin user exists
        User user = User.builder()
                .id(userId)
                .username("user_" + userId)
                .role(role)
                .enabled(true)
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // When: Checking permission for system admin action
        boolean hasPermission = userService.hasPermission(userId, "system", "admin");

        // Then: Non-admin users should not have system admin permission
        assertThat(hasPermission).isFalse();

        // Reset mocks for next iteration
        Mockito.reset(userRepository);
    }

    /**
     * 属性 2.5: 不存在用户权限检查
     * 对于任何不存在的用户ID，权限检查应该返回false
     * 
     * Feature: network-security-learning-platform, Property 2: 用户认证和权限分配
     * **验证: 需求 1.4**
     */
    @Property(tries = 100)
    @Label("属性 2.5: 不存在用户权限检查")
    void permissionCheckForNonExistentUser(
            @ForAll("validUserIds") String userId,
            @ForAll("validResources") String resource,
            @ForAll("validActions") String action
    ) {
        // Given: User does not exist
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // When: Checking permission for non-existent user
        boolean hasPermission = userService.hasPermission(userId, resource, action);

        // Then: Permission should be denied
        assertThat(hasPermission).isFalse();

        // Reset mocks for next iteration
        Mockito.reset(userRepository);
    }

    // ==================== Generators ====================

    /**
     * Generator for valid usernames (3-50 characters, alphanumeric with underscores)
     */
    @Provide
    Arbitrary<String> validUsernames() {
        return Arbitraries.strings()
                .withCharRange('a', 'z')
                .withCharRange('A', 'Z')
                .withCharRange('0', '9')
                .withChars('_')
                .ofMinLength(3)
                .ofMaxLength(50)
                .filter(s -> s.length() >= 3 && Character.isLetter(s.charAt(0)));
    }

    /**
     * Generator for valid passwords (8-64 characters)
     */
    @Provide
    Arbitrary<String> validPasswords() {
        return Arbitraries.strings()
                .withCharRange('a', 'z')
                .withCharRange('A', 'Z')
                .withCharRange('0', '9')
                .withChars('!', '@', '#', '$', '%')
                .ofMinLength(8)
                .ofMaxLength(64);
    }

    /**
     * Generator for valid user IDs
     */
    @Provide
    Arbitrary<String> validUserIds() {
        return Arbitraries.strings()
                .withCharRange('a', 'z')
                .withCharRange('0', '9')
                .ofMinLength(8)
                .ofMaxLength(36)
                .map(s -> "user-" + s);
    }

    /**
     * Generator for valid resources
     */
    @Provide
    Arbitrary<String> validResources() {
        return Arbitraries.of(
                "course", "experiment", "assessment", "student_data",
                "user", "system", "knowledge_graph", "discussion", "own_data"
        );
    }

    /**
     * Generator for valid actions
     */
    @Provide
    Arbitrary<String> validActions() {
        return Arbitraries.of("read", "create", "update", "delete", "submit", "grade", "admin");
    }

    /**
     * Generator for teacher-permitted resources
     */
    @Provide
    Arbitrary<String> teacherPermittedResources() {
        return Arbitraries.of("course", "experiment", "assessment", "student_data");
    }

    /**
     * Generator for non-admin roles
     */
    @Provide
    Arbitrary<UserRole> nonAdminRoles() {
        return Arbitraries.of(UserRole.STUDENT, UserRole.TEACHER);
    }

    /**
     * Generator for student-permitted resource-action combinations
     */
    @Provide
    Arbitrary<ResourceAction> studentPermittedResourceActions() {
        return Arbitraries.of(
                new ResourceAction("course", "read"),
                new ResourceAction("knowledge_graph", "read"),
                new ResourceAction("experiment", "read"),
                new ResourceAction("experiment", "submit"),
                new ResourceAction("discussion", "read"),
                new ResourceAction("discussion", "create"),
                new ResourceAction("own_data", "read"),
                new ResourceAction("own_data", "update")
        );
    }

    /**
     * Helper record for resource-action combinations
     */
    record ResourceAction(String resource, String action) {}
}
