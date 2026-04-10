package com.learning.platform.controller;

import com.learning.platform.common.ApiResponse;
import com.learning.platform.dto.AuthResponseDto;
import com.learning.platform.dto.LoginRequestDto;
import com.learning.platform.dto.UserRegistrationDto;
import com.learning.platform.entity.User;
import com.learning.platform.enums.ActivityType;
import com.learning.platform.service.UserActivityLogService;
import com.learning.platform.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 * 处理用户注册、登录等认证相关请求
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "认证管理", description = "用户注册、登录等认证相关接口")
public class AuthController {

    private final UserService userService;
    private final UserActivityLogService activityLogService;

    /**
     * 用户注册
     * 验证: 需求 1.1
     */
    @PostMapping("/register")
    @Operation(
        summary = "用户注册", 
        description = "创建新用户账户，支持学生、教师、管理员三种角色",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "用户注册信息",
            required = true,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = UserRegistrationDto.class),
                examples = @ExampleObject(
                    name = "学生注册示例",
                    value = """
                        {
                          "username": "student001",
                          "email": "student001@example.com",
                          "password": "SecurePass123!",
                          "role": "STUDENT",
                          "firstName": "张",
                          "lastName": "三",
                          "studentId": "2024001",
                          "major": "计算机科学与技术",
                          "grade": 2024
                        }
                        """
                )
            )
        )
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "注册成功",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class),
                examples = @ExampleObject(
                    value = """
                        {
                          "code": 200,
                          "message": "注册成功",
                          "data": {
                            "id": "uuid-123",
                            "username": "student001",
                            "email": "student001@example.com",
                            "role": "STUDENT",
                            "firstName": "张",
                            "lastName": "三"
                          },
                          "timestamp": "2024-01-01T12:00:00"
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "请求参数错误（用户名已存在、邮箱格式错误等）"
        )
    })
    public ResponseEntity<ApiResponse<AuthResponseDto.UserDto>> register(
            @Valid @RequestBody UserRegistrationDto registrationDto,
            HttpServletRequest request) {
        log.info("Registration request for user: {}", registrationDto.getUsername());
        
        User user = userService.registerUser(registrationDto);
        
        // 记录注册活动
        activityLogService.logActivity(
                user.getId(),
                user.getUsername(),
                ActivityType.REGISTER,
                "用户注册成功",
                request
        );
        
        AuthResponseDto.UserDto userDto = AuthResponseDto.UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .avatar(user.getAvatar())
                .enabled(user.getEnabled())
                .build();
        
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(userDto, "注册成功"));
    }

    /**
     * 用户登录
     * 验证: 需求 1.2
     */
    @PostMapping("/login")
    @Operation(
        summary = "用户登录", 
        description = "用户身份认证并获取JWT令牌，令牌有效期为24小时",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "登录凭据",
            required = true,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = LoginRequestDto.class),
                examples = @ExampleObject(
                    name = "登录示例",
                    value = """
                        {
                          "username": "student001",
                          "password": "SecurePass123!"
                        }
                        """
                )
            )
        )
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "登录成功",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "code": 200,
                          "message": "登录成功",
                          "data": {
                            "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
                            "tokenType": "Bearer",
                            "expiresIn": 86400,
                            "user": {
                              "id": "uuid-123",
                              "username": "student001",
                              "email": "student001@example.com",
                              "role": "STUDENT"
                            }
                          },
                          "timestamp": "2024-01-01T12:00:00"
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "认证失败（用户名或密码错误）"
        )
    })
    public ResponseEntity<ApiResponse<AuthResponseDto>> login(
            @Valid @RequestBody LoginRequestDto loginRequest,
            HttpServletRequest request) {
        log.info("Login request for user: {}", loginRequest.getUsername());
        
        AuthResponseDto authResponse = userService.authenticateUser(loginRequest);
        
        // 记录登录活动
        activityLogService.logActivity(
                authResponse.getUser().getId(),
                authResponse.getUser().getUsername(),
                ActivityType.LOGIN,
                "用户登录成功",
                request
        );
        
        return ResponseEntity.ok(ApiResponse.success(authResponse, "登录成功"));
    }

    /**
     * 检查用户名是否可用
     */
    @GetMapping("/check-username")
    @Operation(
        summary = "检查用户名", 
        description = "检查用户名是否已被使用，用于注册时的实时验证"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "查询成功",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "code": 200,
                          "message": "success",
                          "data": true,
                          "timestamp": "2024-01-01T12:00:00"
                        }
                        """
                )
            )
        )
    })
    public ResponseEntity<ApiResponse<Boolean>> checkUsername(
            @Parameter(description = "要检查的用户名", required = true, example = "student001")
            @RequestParam String username) {
        boolean available = userService.getUserByUsername(username).isEmpty();
        return ResponseEntity.ok(ApiResponse.success(available));
    }
}
