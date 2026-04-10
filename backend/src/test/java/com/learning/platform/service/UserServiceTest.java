package com.learning.platform.service;

import com.learning.platform.dto.LoginRequestDto;
import com.learning.platform.dto.UserRegistrationDto;
import com.learning.platform.entity.User;
import com.learning.platform.enums.UserRole;
import com.learning.platform.exception.BusinessException;
import com.learning.platform.repository.UserRepository;
import com.learning.platform.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserActivityLogService activityLogService;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private UserService userService;

    private UserRegistrationDto validRegistrationDto;

    @BeforeEach
    void setUp() {
        validRegistrationDto = UserRegistrationDto.builder()
                .username("testuser")
                .email("test@example.com")
                .password("password123")
                .role(UserRole.STUDENT)
                .firstName("Test")
                .lastName("User")
                .build();
    }

    @Test
    @DisplayName("应该成功注册新用户")
    void shouldRegisterUserSuccessfully() {
        // Given
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        
        User savedUser = User.builder()
                .id("user-123")
                .username(validRegistrationDto.getUsername())
                .email(validRegistrationDto.getEmail())
                .passwordHash("hashedPassword")
                .role(validRegistrationDto.getRole())
                .enabled(true)
                .build();
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // When
        User result = userService.registerUser(validRegistrationDto);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("user-123");
        assertThat(result.getUsername()).isEqualTo(validRegistrationDto.getUsername());
        assertThat(result.getEmail()).isEqualTo(validRegistrationDto.getEmail());
        assertThat(result.getRole()).isEqualTo(UserRole.STUDENT);
        
        verify(userRepository).existsByUsername(validRegistrationDto.getUsername());
        verify(userRepository).existsByEmail(validRegistrationDto.getEmail());
        verify(passwordEncoder).encode(validRegistrationDto.getPassword());
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("用户名已存在时应该抛出异常")
    void shouldThrowExceptionWhenUsernameExists() {
        // Given
        when(userRepository.existsByUsername(anyString())).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> userService.registerUser(validRegistrationDto))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户名已存在");

        verify(userRepository).existsByUsername(validRegistrationDto.getUsername());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("邮箱已存在时应该抛出异常")
    void shouldThrowExceptionWhenEmailExists() {
        // Given
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> userService.registerUser(validRegistrationDto))
                .isInstanceOf(BusinessException.class)
                .hasMessage("邮箱已被注册");

        verify(userRepository).existsByEmail(validRegistrationDto.getEmail());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("应该正确检查管理员权限")
    void shouldCheckAdminPermissionCorrectly() {
        // Given
        User adminUser = User.builder()
                .id("admin-123")
                .role(UserRole.ADMIN)
                .build();
        when(userRepository.findById("admin-123")).thenReturn(Optional.of(adminUser));

        // When
        boolean hasPermission = userService.hasPermission("admin-123", "any_resource", "any_action");

        // Then
        assertThat(hasPermission).isTrue();
    }

    @Test
    @DisplayName("应该正确检查学生权限")
    void shouldCheckStudentPermissionCorrectly() {
        // Given
        User studentUser = User.builder()
                .id("student-123")
                .role(UserRole.STUDENT)
                .build();
        when(userRepository.findById("student-123")).thenReturn(Optional.of(studentUser));

        // When & Then
        assertThat(userService.hasPermission("student-123", "course", "read")).isTrue();
        assertThat(userService.hasPermission("student-123", "experiment", "submit")).isTrue();
        assertThat(userService.hasPermission("student-123", "system", "admin")).isFalse();
    }

    @Test
    @DisplayName("应该正确检查教师权限")
    void shouldCheckTeacherPermissionCorrectly() {
        // Given
        User teacherUser = User.builder()
                .id("teacher-123")
                .role(UserRole.TEACHER)
                .build();
        when(userRepository.findById("teacher-123")).thenReturn(Optional.of(teacherUser));

        // When & Then
        assertThat(userService.hasPermission("teacher-123", "course", "create")).isTrue();
        assertThat(userService.hasPermission("teacher-123", "assessment", "grade")).isTrue();
        assertThat(userService.hasPermission("teacher-123", "system", "admin")).isFalse();
    }

    @Test
    @DisplayName("用户不存在时权限检查应返回false")
    void shouldReturnFalseWhenUserNotFound() {
        // Given
        when(userRepository.findById("nonexistent")).thenReturn(Optional.empty());

        // When
        boolean hasPermission = userService.hasPermission("nonexistent", "course", "read");

        // Then
        assertThat(hasPermission).isFalse();
    }
}
