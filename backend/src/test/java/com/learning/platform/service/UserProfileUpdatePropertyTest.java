package com.learning.platform.service;

import com.learning.platform.dto.UserUpdateDto;
import com.learning.platform.entity.User;
import com.learning.platform.entity.UserActivityLog;
import com.learning.platform.enums.ActivityType;
import com.learning.platform.enums.UserRole;
import com.learning.platform.repository.UserActivityLogRepository;
import com.learning.platform.repository.UserRepository;
import com.learning.platform.security.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import net.jqwik.api.*;
import net.jqwik.api.lifecycle.BeforeProperty;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 用户信息更新和日志记录属性测试
 * Feature: network-security-learning-platform, Property 3: 用户信息更新和日志记录
 * 验证: 需求 1.3, 1.5
 */
class UserProfileUpdatePropertyTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private JwtTokenProvider jwtTokenProvider;
    private AuthenticationManager authenticationManager;
    private UserActivityLogService activityLogService;
    private UserActivityLogRepository activityLogRepository;
    private ObjectMapper objectMapper;
    private UserService userService;
    private HttpServletRequest mockRequest;

    @BeforeProperty
    void setUp() {
        userRepository = Mockito.mock(UserRepository.class);
        passwordEncoder = Mockito.mock(PasswordEncoder.class);
        jwtTokenProvider = Mockito.mock(JwtTokenProvider.class);
        authenticationManager = Mockito.mock(AuthenticationManager.class);
        activityLogRepository = Mockito.mock(UserActivityLogRepository.class);
        objectMapper = new ObjectMapper();
        mockRequest = Mockito.mock(HttpServletRequest.class);
        
        // Create real UserActivityLogService with mocked repository
        activityLogService = new UserActivityLogService(activityLogRepository);
        
        userService = new UserService(
                userRepository,
                passwordEncoder,
                jwtTokenProvider,
                authenticationManager,
                activityLogService,
                objectMapper
        );
        
        // Setup mock request
        when(mockRequest.getHeader("User-Agent")).thenReturn("Test-Agent");
        when(mockRequest.getRequestURI()).thenReturn("/api/users/profile");
        when(mockRequest.getMethod()).thenReturn("PUT");
        when(mockRequest.getRemoteAddr()).thenReturn("127.0.0.1");
    }

    /**
     * 属性 3: 用户信息更新和日志记录
     * 对于任何用户信息更新操作，系统应该成功更新用户资料并在日志中记录变更详情
     * 
     * Feature: network-security-learning-platform, Property 3: 用户信息更新和日志记录
     * **验证: 需求 1.3, 1.5**
     */
    @Property(tries = 100)
    @Label("属性 3: 用户信息更新和日志记录")
    void userProfileUpdateAndLogging(
            @ForAll("validUserIds") String userId,
            @ForAll("validUsernames") String username,
            @ForAll("validEmails") String originalEmail,
            @ForAll("validEmails") String newEmail,
            @ForAll("optionalNames") String originalFirstName,
            @ForAll("optionalNames") String newFirstName,
            @ForAll("optionalNames") String originalLastName,
            @ForAll("optionalNames") String newLastName,
            @ForAll UserRole role
    ) {
        // Given: An existing user with original profile data
        User existingUser = User.builder()
                .id(userId)
                .username(username)
                .email(originalEmail)
                .passwordHash("hashed_password")
                .role(role)
                .firstName(originalFirstName.isEmpty() ? null : originalFirstName)
                .lastName(originalLastName.isEmpty() ? null : originalLastName)
                .enabled(true)
                .build();

        // Create update DTO with new values
        UserUpdateDto updateDto = UserUpdateDto.builder()
                .email(newEmail)
                .firstName(newFirstName.isEmpty() ? null : newFirstName)
                .lastName(newLastName.isEmpty() ? null : newLastName)
                .build();

        // Mock repository behavior
        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        
        // Only check email existence if email is being changed
        if (!newEmail.equals(originalEmail)) {
            when(userRepository.existsByEmail(newEmail)).thenReturn(false);
        }
        
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(activityLogRepository.save(any(UserActivityLog.class))).thenAnswer(invocation -> {
            UserActivityLog log = invocation.getArgument(0);
            log.setId("log-" + System.nanoTime());
            return log;
        });

        // When: Update user profile
        User updatedUser = userService.updateUserProfile(userId, updateDto, mockRequest);

        // Then: Verify profile was updated correctly
        assertThat(updatedUser).isNotNull();
        assertThat(updatedUser.getId()).isEqualTo(userId);
        assertThat(updatedUser.getUsername()).isEqualTo(username); // Username should not change
        assertThat(updatedUser.getEmail()).isEqualTo(newEmail);
        
        if (newFirstName != null && !newFirstName.isEmpty()) {
            assertThat(updatedUser.getFirstName()).isEqualTo(newFirstName);
        }
        if (newLastName != null && !newLastName.isEmpty()) {
            assertThat(updatedUser.getLastName()).isEqualTo(newLastName);
        }

        // Verify user was saved
        verify(userRepository).save(any(User.class));

        // Reset mocks for next iteration
        Mockito.reset(userRepository, activityLogRepository);
    }

    /**
     * 属性 3.1: 部分更新保留未修改字段
     * 对于任何部分更新操作，未提供的字段应保持原值不变
     * 
     * Feature: network-security-learning-platform, Property 3: 用户信息更新和日志记录
     * **验证: 需求 1.3**
     */
    @Property(tries = 100)
    @Label("属性 3.1: 部分更新保留未修改字段")
    void partialUpdatePreservesUnmodifiedFields(
            @ForAll("validUserIds") String userId,
            @ForAll("validUsernames") String username,
            @ForAll("validEmails") String email,
            @ForAll("optionalNames") String firstName,
            @ForAll("optionalNames") String lastName,
            @ForAll("optionalStudentIds") String studentId,
            @ForAll("optionalMajors") String major,
            @ForAll("optionalGrades") Integer grade
    ) {
        // Given: An existing user with complete profile
        User existingUser = User.builder()
                .id(userId)
                .username(username)
                .email(email)
                .passwordHash("hashed_password")
                .role(UserRole.STUDENT)
                .firstName(firstName.isEmpty() ? null : firstName)
                .lastName(lastName.isEmpty() ? null : lastName)
                .studentId(studentId.isEmpty() ? null : studentId)
                .major(major.isEmpty() ? null : major)
                .grade(grade)
                .enabled(true)
                .build();

        // Create update DTO with only firstName changed
        String newFirstName = "UpdatedName";
        UserUpdateDto updateDto = UserUpdateDto.builder()
                .firstName(newFirstName)
                .build();

        // Mock repository behavior
        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(activityLogRepository.save(any(UserActivityLog.class))).thenAnswer(invocation -> {
            UserActivityLog log = invocation.getArgument(0);
            log.setId("log-" + System.nanoTime());
            return log;
        });

        // When: Update user profile with partial data
        User updatedUser = userService.updateUserProfile(userId, updateDto, mockRequest);

        // Then: Verify only firstName was updated, other fields preserved
        assertThat(updatedUser.getFirstName()).isEqualTo(newFirstName);
        assertThat(updatedUser.getEmail()).isEqualTo(email); // Preserved
        assertThat(updatedUser.getLastName()).isEqualTo(lastName.isEmpty() ? null : lastName); // Preserved
        assertThat(updatedUser.getStudentId()).isEqualTo(studentId.isEmpty() ? null : studentId); // Preserved
        assertThat(updatedUser.getMajor()).isEqualTo(major.isEmpty() ? null : major); // Preserved
        assertThat(updatedUser.getGrade()).isEqualTo(grade); // Preserved

        // Reset mocks for next iteration
        Mockito.reset(userRepository, activityLogRepository);
    }

    /**
     * 属性 3.2: 日志记录包含变更详情
     * 对于任何用户信息更新操作，日志应记录旧值和新值
     * 
     * Feature: network-security-learning-platform, Property 3: 用户信息更新和日志记录
     * **验证: 需求 1.5**
     */
    @Property(tries = 100)
    @Label("属性 3.2: 日志记录包含变更详情")
    void activityLogContainsChangeDetails(
            @ForAll("validUserIds") String userId,
            @ForAll("validUsernames") String username,
            @ForAll("optionalNames") String originalFirstName,
            @ForAll("optionalNames") String newFirstName
    ) {
        // Given: An existing user
        User existingUser = User.builder()
                .id(userId)
                .username(username)
                .email("test@example.com")
                .passwordHash("hashed_password")
                .role(UserRole.STUDENT)
                .firstName(originalFirstName.isEmpty() ? null : originalFirstName)
                .enabled(true)
                .build();

        UserUpdateDto updateDto = UserUpdateDto.builder()
                .firstName(newFirstName.isEmpty() ? null : newFirstName)
                .build();

        // Mock repository behavior
        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        ArgumentCaptor<UserActivityLog> logCaptor = ArgumentCaptor.forClass(UserActivityLog.class);
        when(activityLogRepository.save(logCaptor.capture())).thenAnswer(invocation -> {
            UserActivityLog log = invocation.getArgument(0);
            log.setId("log-" + System.nanoTime());
            return log;
        });

        // When: Update user profile
        userService.updateUserProfile(userId, updateDto, mockRequest);

        // Then: Verify activity log was created with correct details
        // Note: Due to @Async, we verify the save was called
        verify(activityLogRepository, timeout(1000)).save(any(UserActivityLog.class));
        
        UserActivityLog capturedLog = logCaptor.getValue();
        assertThat(capturedLog).isNotNull();
        assertThat(capturedLog.getUserId()).isEqualTo(userId);
        assertThat(capturedLog.getUsername()).isEqualTo(username);
        assertThat(capturedLog.getActivityType()).isEqualTo(ActivityType.PROFILE_UPDATE);
        assertThat(capturedLog.getResourceType()).isEqualTo("User");
        assertThat(capturedLog.getResourceId()).isEqualTo(userId);
        assertThat(capturedLog.getOldValue()).isNotNull();
        assertThat(capturedLog.getNewValue()).isNotNull();

        // Reset mocks for next iteration
        Mockito.reset(userRepository, activityLogRepository);
    }

    /**
     * 属性 3.3: 邮箱唯一性验证
     * 对于任何邮箱更新操作，如果新邮箱已被其他用户使用，应拒绝更新
     * 
     * Feature: network-security-learning-platform, Property 3: 用户信息更新和日志记录
     * **验证: 需求 1.3**
     */
    @Property(tries = 100)
    @Label("属性 3.3: 邮箱唯一性验证")
    void emailUniquenessValidation(
            @ForAll("validUserIds") String userId,
            @ForAll("validUsernames") String username,
            @ForAll("validEmails") String originalEmail,
            @ForAll("validEmails") String newEmail
    ) {
        // Skip if emails are the same (no change scenario)
        if (originalEmail.equals(newEmail)) {
            return;
        }

        // Given: An existing user and the new email is already taken
        User existingUser = User.builder()
                .id(userId)
                .username(username)
                .email(originalEmail)
                .passwordHash("hashed_password")
                .role(UserRole.STUDENT)
                .enabled(true)
                .build();

        UserUpdateDto updateDto = UserUpdateDto.builder()
                .email(newEmail)
                .build();

        // Mock repository behavior - new email already exists
        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsByEmail(newEmail)).thenReturn(true);

        // When & Then: Update should throw exception
        try {
            userService.updateUserProfile(userId, updateDto, mockRequest);
            // If no exception, the test should fail
            assertThat(false).as("Expected BusinessException for duplicate email").isTrue();
        } catch (Exception e) {
            assertThat(e.getMessage()).contains("邮箱已被其他用户使用");
        }

        // Reset mocks for next iteration
        Mockito.reset(userRepository, activityLogRepository);
    }

    // ==================== Generators ====================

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
     * Generator for valid email addresses
     */
    @Provide
    Arbitrary<String> validEmails() {
        Arbitrary<String> localPart = Arbitraries.strings()
                .withCharRange('a', 'z')
                .withCharRange('0', '9')
                .ofMinLength(1)
                .ofMaxLength(20);

        Arbitrary<String> domain = Arbitraries.of("example.com", "test.org", "university.edu", "mail.cn");

        return Combinators.combine(localPart, domain)
                .as((local, dom) -> local + "@" + dom);
    }

    /**
     * Generator for optional name fields (0-50 characters, alphabetic)
     */
    @Provide
    Arbitrary<String> optionalNames() {
        return Arbitraries.strings()
                .withCharRange('a', 'z')
                .withCharRange('A', 'Z')
                .ofMinLength(0)
                .ofMaxLength(50);
    }

    /**
     * Generator for optional student IDs
     */
    @Provide
    Arbitrary<String> optionalStudentIds() {
        return Arbitraries.strings()
                .withCharRange('0', '9')
                .ofMinLength(0)
                .ofMaxLength(20);
    }

    /**
     * Generator for optional majors
     */
    @Provide
    Arbitrary<String> optionalMajors() {
        return Arbitraries.of("", "Computer Science", "Information Security", "Software Engineering", "Network Engineering");
    }

    /**
     * Generator for optional grades
     */
    @Provide
    Arbitrary<Integer> optionalGrades() {
        return Arbitraries.integers().between(1, 4);
    }
}
