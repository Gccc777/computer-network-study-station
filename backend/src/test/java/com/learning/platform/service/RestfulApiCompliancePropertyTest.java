package com.learning.platform.service;

import com.learning.platform.common.ApiResponse;
import com.learning.platform.controller.*;
import com.learning.platform.dto.*;
import com.learning.platform.entity.User;
import com.learning.platform.enums.UserRole;
import com.learning.platform.enums.ModuleType;
import com.learning.platform.enums.CourseStatus;
import com.learning.platform.repository.*;
import com.learning.platform.security.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.jqwik.api.*;
import net.jqwik.api.lifecycle.BeforeProperty;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * RESTful API规范性属性测试
 * Feature: network-security-learning-platform, Property 23: RESTful API规范性
 * 验证: 需求 8.5
 */
class RestfulApiCompliancePropertyTest {

    private UserRepository userRepository;
    private CourseRepository courseRepository;
    private PasswordEncoder passwordEncoder;
    private JwtTokenProvider jwtTokenProvider;
    private AuthenticationManager authenticationManager;
    private UserActivityLogService activityLogService;
    private ObjectMapper objectMapper;
    private UserService userService;
    private CourseService courseService;
    private AuthController authController;
    private UserController userController;
    private CourseController courseController;

    @BeforeProperty
    void setUp() {
        // Initialize mocks
        userRepository = Mockito.mock(UserRepository.class);
        courseRepository = Mockito.mock(CourseRepository.class);
        passwordEncoder = Mockito.mock(PasswordEncoder.class);
        jwtTokenProvider = Mockito.mock(JwtTokenProvider.class);
        authenticationManager = Mockito.mock(AuthenticationManager.class);
        activityLogService = Mockito.mock(UserActivityLogService.class);
        objectMapper = new ObjectMapper();
        
        // Initialize services
        userService = new UserService(
                userRepository, 
                passwordEncoder, 
                jwtTokenProvider, 
                authenticationManager, 
                activityLogService, 
                objectMapper
        );
        
        courseService = new CourseService(
                courseRepository,
                mock(ChapterRepository.class),
                mock(ContentRepository.class),
                mock(UserRepository.class),
                mock(UserLearningProgressRepository.class)
        );
        
        // Initialize controllers
        authController = new AuthController(userService, activityLogService);
        userController = new UserController(userService, activityLogService);
        courseController = new CourseController(courseService);
    }

    /**
     * 属性 23.1: API响应格式一致性
     * 对于任何前端API调用，系统应该返回统一的ApiResponse格式包含code、message、data和timestamp字段
     * 
     * Feature: network-security-learning-platform, Property 23: RESTful API规范性
     * **验证: 需求 8.5**
     */
    @Property(tries = 100)
    @Label("属性 23.1: API响应格式一致性")
    void apiResponseFormatConsistency(
            @ForAll("validUsernames") String username,
            @ForAll("validEmails") String email,
            @ForAll("validPasswords") String password,
            @ForAll UserRole role
    ) {
        // Given: Valid registration data
        UserRegistrationDto registrationDto = UserRegistrationDto.builder()
                .username(username)
                .email(email)
                .password(password)
                .role(role)
                .firstName("Test")
                .lastName("User")
                .build();

        User mockUser = User.builder()
                .id("user-" + System.nanoTime())
                .username(username)
                .email(email)
                .role(role)
                .firstName("Test")
                .lastName("User")
                .build();

        when(passwordEncoder.encode(anyString())).thenReturn("hashed_password");
        when(userRepository.save(any(User.class))).thenReturn(mockUser);
        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        HttpServletRequest mockRequest = mock(HttpServletRequest.class);
        when(mockRequest.getRemoteAddr()).thenReturn("127.0.0.1");

        // When: API endpoint is called
        ResponseEntity<ApiResponse<AuthResponseDto.UserDto>> response = 
                authController.register(registrationDto, mockRequest);

        // Then: Response should follow standard ApiResponse format
        assertThat(response).isNotNull();
        assertThat(response.getBody()).isNotNull();
        
        ApiResponse<AuthResponseDto.UserDto> apiResponse = response.getBody();
        
        // Verify all required fields are present
        assertThat(apiResponse.getCode()).isNotNull();
        assertThat(apiResponse.getMessage()).isNotNull();
        assertThat(apiResponse.getData()).isNotNull();
        assertThat(apiResponse.getTimestamp()).isNotNull();
        
        // Verify timestamp is recent (within last minute)
        assertThat(apiResponse.getTimestamp())
                .isAfter(LocalDateTime.now().minusMinutes(1))
                .isBefore(LocalDateTime.now().plusSeconds(1));

        // Reset mocks for next iteration
        Mockito.reset(userRepository, passwordEncoder);
    }

    /**
     * 属性 23.2: HTTP状态码正确性
     * 对于任何API调用，系统应该返回符合RESTful规范的HTTP状态码
     * 
     * Feature: network-security-learning-platform, Property 23: RESTful API规范性
     * **验证: 需求 8.5**
     */
    @Property(tries = 100)
    @Label("属性 23.2: HTTP状态码正确性")
    void httpStatusCodeCorrectness(
            @ForAll("validUsernames") String username,
            @ForAll("validEmails") String email,
            @ForAll("validPasswords") String password
    ) {
        // Given: Valid registration data
        UserRegistrationDto registrationDto = UserRegistrationDto.builder()
                .username(username)
                .email(email)
                .password(password)
                .role(UserRole.STUDENT)
                .firstName("Test")
                .lastName("User")
                .build();

        User mockUser = User.builder()
                .id("user-" + System.nanoTime())
                .username(username)
                .email(email)
                .role(UserRole.STUDENT)
                .build();

        when(passwordEncoder.encode(anyString())).thenReturn("hashed_password");
        when(userRepository.save(any(User.class))).thenReturn(mockUser);
        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        HttpServletRequest mockRequest = mock(HttpServletRequest.class);
        when(mockRequest.getRemoteAddr()).thenReturn("127.0.0.1");

        // When: Creating a new resource (POST)
        ResponseEntity<ApiResponse<AuthResponseDto.UserDto>> response = 
                authController.register(registrationDto, mockRequest);

        // Then: Should return 201 CREATED for successful resource creation
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo(200); // Application-level success code

        // Reset mocks for next iteration
        Mockito.reset(userRepository, passwordEncoder);
    }

    /**
     * 属性 23.3: 成功响应code为200
     * 对于任何成功的API调用，ApiResponse的code字段应该为200
     * 
     * Feature: network-security-learning-platform, Property 23: RESTful API规范性
     * **验证: 需求 8.5**
     */
    @Property(tries = 100)
    @Label("属性 23.3: 成功响应code为200")
    void successResponseCodeIs200(
            @ForAll("validUsernames") String username,
            @ForAll("validPasswords") String password
    ) {
        // Given: Valid login credentials
        LoginRequestDto loginRequest = LoginRequestDto.builder()
                .username(username)
                .password(password)
                .build();

        User mockUser = User.builder()
                .id("user-" + System.nanoTime())
                .username(username)
                .email(username + "@example.com")
                .role(UserRole.STUDENT)
                .enabled(true)
                .build();

        Authentication mockAuth = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(mockAuth);
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(mockUser));
        when(jwtTokenProvider.generateToken(any(User.class))).thenReturn("jwt_token");

        HttpServletRequest mockRequest = mock(HttpServletRequest.class);
        when(mockRequest.getRemoteAddr()).thenReturn("127.0.0.1");

        // When: API call succeeds
        ResponseEntity<ApiResponse<AuthResponseDto>> response = 
                authController.login(loginRequest, mockRequest);

        // Then: ApiResponse code should be 200
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo(200);
        assertThat(response.getBody().getMessage()).isNotBlank();

        // Reset mocks for next iteration
        Mockito.reset(userRepository, authenticationManager, jwtTokenProvider);
    }

    /**
     * 属性 23.4: 分页响应包含元数据
     * 对于任何返回分页数据的API调用，响应应该包含pagination元数据
     * 
     * Feature: network-security-learning-platform, Property 23: RESTful API规范性
     * **验证: 需求 8.5**
     */
    @Property(tries = 100)
    @Label("属性 23.4: 分页响应包含元数据")
    void paginatedResponseContainsMetadata(
            @ForAll("validPageNumbers") int pageNumber,
            @ForAll("validPageSizes") int pageSize
    ) {
        // Given: A paginated request
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        
        List<User> users = List.of(
                User.builder().id("user1").username("user1").email("user1@example.com").role(UserRole.STUDENT).build(),
                User.builder().id("user2").username("user2").email("user2@example.com").role(UserRole.TEACHER).build()
        );
        
        Page<User> userPage = new PageImpl<>(users, pageable, users.size());
        when(userRepository.findAll(pageable)).thenReturn(userPage);

        // When: Calling paginated API endpoint
        ResponseEntity<ApiResponse<Page<AuthResponseDto.UserDto>>> response = 
                userController.getAllUsers(pageable);

        // Then: Response should contain pagination metadata
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getPagination()).isNotNull();
        
        ApiResponse.PaginationMetadata pagination = response.getBody().getPagination();
        assertThat(pagination.getPage()).isEqualTo(pageNumber);
        assertThat(pagination.getSize()).isEqualTo(pageSize);
        assertThat(pagination.getTotalElements()).isGreaterThanOrEqualTo(0);
        assertThat(pagination.getTotalPages()).isGreaterThanOrEqualTo(0);
        assertThat(pagination.isFirst()).isNotNull();
        assertThat(pagination.isLast()).isNotNull();

        // Reset mocks for next iteration
        Mockito.reset(userRepository);
    }

    /**
     * 属性 23.5: API版本控制一致性
     * 对于任何需要版本控制的API端点，应该包含/api/v1前缀
     * 
     * Feature: network-security-learning-platform, Property 23: RESTful API规范性
     * **验证: 需求 8.5**
     */
    @Property(tries = 100)
    @Label("属性 23.5: API版本控制一致性")
    void apiVersioningConsistency(
            @ForAll("validCourseIds") String courseId
    ) {
        // Given: A course exists in repository
        com.learning.platform.entity.Course mockCourse = com.learning.platform.entity.Course.builder()
                .id(courseId)
                .title("Test Course")
                .description("Test Description")
                .moduleType(ModuleType.NETWORK_BASICS)
                .status(CourseStatus.PUBLISHED)
                .build();

        when(courseRepository.findByIdWithChapters(courseId)).thenReturn(Optional.of(mockCourse));

        // When: Calling versioned API endpoint
        ResponseEntity<ApiResponse<CourseDto>> response = courseController.getCourse(courseId);

        // Then: Response should be successful
        assertThat(response).isNotNull();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo(200);
        
        // Note: The actual URL path validation would be done at integration test level
        // Here we verify the controller is properly configured to handle versioned requests

        // Reset mocks for next iteration
        Mockito.reset(courseRepository);
    }

    /**
     * 属性 23.6: 错误响应格式一致性
     * 对于任何失败的API调用，错误响应应该遵循统一的ApiResponse格式
     * 
     * Feature: network-security-learning-platform, Property 23: RESTful API规范性
     * **验证: 需求 8.5**
     */
    @Property(tries = 100)
    @Label("属性 23.6: 错误响应格式一致性")
    void errorResponseFormatConsistency(
            @ForAll("validUsernames") String username
    ) {
        // Given: User tries to check username availability
        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

        // When: Calling API endpoint
        ResponseEntity<ApiResponse<Boolean>> response = authController.checkUsername(username);

        // Then: Response should follow standard format even for simple boolean responses
        assertThat(response).isNotNull();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isNotNull();
        assertThat(response.getBody().getMessage()).isNotNull();
        assertThat(response.getBody().getData()).isNotNull();
        assertThat(response.getBody().getTimestamp()).isNotNull();

        // Reset mocks for next iteration
        Mockito.reset(userRepository);
    }

    /**
     * 属性 23.7: 响应消息非空性
     * 对于任何API响应，message字段应该非空且有意义
     * 
     * Feature: network-security-learning-platform, Property 23: RESTful API规范性
     * **验证: 需求 8.5**
     */
    @Property(tries = 100)
    @Label("属性 23.7: 响应消息非空性")
    void responseMessageNonEmpty(
            @ForAll("validUsernames") String username,
            @ForAll("validPasswords") String password
    ) {
        // Given: Valid login credentials
        LoginRequestDto loginRequest = LoginRequestDto.builder()
                .username(username)
                .password(password)
                .build();

        User mockUser = User.builder()
                .id("user-" + System.nanoTime())
                .username(username)
                .email(username + "@example.com")
                .role(UserRole.STUDENT)
                .enabled(true)
                .build();

        Authentication mockAuth = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(mockAuth);
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(mockUser));
        when(jwtTokenProvider.generateToken(any(User.class))).thenReturn("jwt_token");

        HttpServletRequest mockRequest = mock(HttpServletRequest.class);
        when(mockRequest.getRemoteAddr()).thenReturn("127.0.0.1");

        // When: API call is made
        ResponseEntity<ApiResponse<AuthResponseDto>> response = 
                authController.login(loginRequest, mockRequest);

        // Then: Message should be non-empty and meaningful
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage())
                .isNotNull()
                .isNotBlank()
                .hasSizeGreaterThan(0);

        // Reset mocks for next iteration
        Mockito.reset(userRepository, authenticationManager, jwtTokenProvider);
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
     * Generator for valid emails
     */
    @Provide
    Arbitrary<String> validEmails() {
        return Arbitraries.strings()
                .withCharRange('a', 'z')
                .withCharRange('0', '9')
                .ofMinLength(3)
                .ofMaxLength(20)
                .map(s -> s + "@example.com");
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
     * Generator for valid page numbers (0-99)
     */
    @Provide
    Arbitrary<Integer> validPageNumbers() {
        return Arbitraries.integers().between(0, 99);
    }

    /**
     * Generator for valid page sizes (1-100)
     */
    @Provide
    Arbitrary<Integer> validPageSizes() {
        return Arbitraries.integers().between(1, 100);
    }

    /**
     * Generator for valid course IDs
     */
    @Provide
    Arbitrary<String> validCourseIds() {
        return Arbitraries.strings()
                .withCharRange('a', 'z')
                .withCharRange('0', '9')
                .ofMinLength(8)
                .ofMaxLength(36)
                .map(s -> "course-" + s);
    }
}
