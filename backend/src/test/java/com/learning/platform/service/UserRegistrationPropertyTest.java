package com.learning.platform.service;

import com.learning.platform.dto.UserRegistrationDto;
import com.learning.platform.entity.User;
import com.learning.platform.enums.UserRole;
import com.learning.platform.repository.UserRepository;
import com.learning.platform.security.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.jqwik.api.*;
import net.jqwik.api.lifecycle.BeforeProperty;
import org.mockito.Mockito;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 用户注册完整性属性测试
 * Feature: network-security-learning-platform, Property 1: 用户注册完整性
 * 验证: 需求 1.1
 */
class UserRegistrationPropertyTest {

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
     * 属性 1: 用户注册完整性
     * 对于任何有效的用户注册数据，提交注册后系统应该创建用户账户并验证所有必需信息的完整性
     * 
     * Feature: network-security-learning-platform, Property 1: 用户注册完整性
     * **验证: 需求 1.1**
     */
    @Property(tries = 100)
    void userRegistrationIntegrity(
            @ForAll("validUsernames") String username,
            @ForAll("validEmails") String email,
            @ForAll("validPasswords") String password,
            @ForAll UserRole role,
            @ForAll("optionalNames") String firstName,
            @ForAll("optionalNames") String lastName
    ) {
        // Given: Valid registration data
        UserRegistrationDto registrationDto = UserRegistrationDto.builder()
                .username(username)
                .email(email)
                .password(password)
                .role(role)
                .firstName(firstName.isEmpty() ? null : firstName)
                .lastName(lastName.isEmpty() ? null : lastName)
                .build();

        // Mock repository to indicate username and email don't exist
        when(userRepository.existsByUsername(username)).thenReturn(false);
        when(userRepository.existsByEmail(email)).thenReturn(false);
        
        String hashedPassword = "hashed_" + password.hashCode();
        when(passwordEncoder.encode(password)).thenReturn(hashedPassword);
        
        // Mock save to return a user with generated ID
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId("generated-id-" + System.nanoTime());
            return user;
        });

        // When: Register user
        User result = userService.registerUser(registrationDto);

        // Then: Verify registration integrity
        // 1. User should be created with non-null ID
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull().isNotEmpty();
        
        // 2. Username should match input exactly
        assertThat(result.getUsername()).isEqualTo(username);
        
        // 3. Email should match input exactly
        assertThat(result.getEmail()).isEqualTo(email);
        
        // 4. Password should be hashed (not stored as plain text)
        assertThat(result.getPasswordHash()).isNotNull();
        assertThat(result.getPasswordHash()).isNotEqualTo(password);
        assertThat(result.getPasswordHash()).isEqualTo(hashedPassword);
        
        // 5. Role should match input exactly
        assertThat(result.getRole()).isEqualTo(role);
        
        // 6. User should be enabled by default
        assertThat(result.getEnabled()).isTrue();
        
        // 7. Optional fields should be preserved if provided
        if (firstName != null && !firstName.isEmpty()) {
            assertThat(result.getFirstName()).isEqualTo(firstName);
        }
        if (lastName != null && !lastName.isEmpty()) {
            assertThat(result.getLastName()).isEqualTo(lastName);
        }
        
        // 8. Verify repository interactions occurred
        verify(userRepository).existsByUsername(username);
        verify(userRepository).existsByEmail(email);
        verify(passwordEncoder).encode(password);
        verify(userRepository).save(any(User.class));
        
        // Reset mocks for next iteration
        Mockito.reset(userRepository, passwordEncoder);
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
     * Generator for valid passwords (8-128 characters)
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
}
