package com.learning.platform.controller;

import com.learning.platform.common.ApiResponse;
import com.learning.platform.dto.AuthResponseDto;
import com.learning.platform.dto.UserProfileDto;
import com.learning.platform.dto.UserUpdateDto;
import com.learning.platform.entity.User;
import com.learning.platform.entity.UserActivityLog;
import com.learning.platform.enums.UserRole;
import com.learning.platform.service.UserActivityLogService;
import com.learning.platform.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理控制器
 * 处理用户信息管理相关请求
 */
@Slf4j
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户信息管理相关接口")
public class UserController {

    private final UserService userService;
    private final UserActivityLogService activityLogService;

    /**
     * 获取当前用户信息
     */
    @GetMapping("/me")
    @Operation(summary = "获取当前用户信息", description = "获取当前登录用户的详细信息")
    public ResponseEntity<ApiResponse<AuthResponseDto.UserDto>> getCurrentUser(
            @AuthenticationPrincipal User currentUser) {
        AuthResponseDto.UserDto userDto = AuthResponseDto.UserDto.builder()
                .id(currentUser.getId())
                .username(currentUser.getUsername())
                .email(currentUser.getEmail())
                .role(currentUser.getRole())
                .firstName(currentUser.getFirstName())
                .lastName(currentUser.getLastName())
                .avatar(currentUser.getAvatar())
                .enabled(currentUser.getEnabled())
                .build();
        
        return ResponseEntity.ok(ApiResponse.success(userDto));
    }

    /**
     * 获取用户资料
     * 验证: 需求 1.3
     */
    @GetMapping("/{userId}/profile")
    @Operation(summary = "获取用户资料", description = "获取指定用户的资料信息")
    public ResponseEntity<ApiResponse<UserProfileDto>> getUserProfile(@PathVariable String userId) {
        UserProfileDto profile = userService.getUserProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    /**
     * 更新用户资料
     * 验证: 需求 1.3
     */
    @PutMapping("/{userId}/profile")
    @Operation(summary = "更新用户资料", description = "更新指定用户的资料信息")
    public ResponseEntity<ApiResponse<AuthResponseDto.UserDto>> updateUserProfile(
            @PathVariable String userId,
            @Valid @RequestBody UserUpdateDto updateDto,
            @AuthenticationPrincipal User currentUser,
            HttpServletRequest request) {
        
        // 检查权限：只能更新自己的资料，或者管理员可以更新任何人
        if (!currentUser.getId().equals(userId) && currentUser.getRole() != UserRole.ADMIN) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.error(403, "无权限修改其他用户资料"));
        }
        
        User updatedUser = userService.updateUserProfile(userId, updateDto, request);
        
        AuthResponseDto.UserDto userDto = AuthResponseDto.UserDto.builder()
                .id(updatedUser.getId())
                .username(updatedUser.getUsername())
                .email(updatedUser.getEmail())
                .role(updatedUser.getRole())
                .firstName(updatedUser.getFirstName())
                .lastName(updatedUser.getLastName())
                .avatar(updatedUser.getAvatar())
                .enabled(updatedUser.getEnabled())
                .build();
        
        return ResponseEntity.ok(ApiResponse.success(userDto, "资料更新成功"));
    }

    /**
     * 获取所有用户（管理员）
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "获取所有用户", description = "管理员获取所有用户列表")
    public ResponseEntity<ApiResponse<Page<AuthResponseDto.UserDto>>> getAllUsers(Pageable pageable) {
        Page<User> users = userService.getAllUsers(pageable);
        Page<AuthResponseDto.UserDto> userDtos = users.map(this::convertToUserDto);
        return ResponseEntity.ok(ApiResponse.success(userDtos, users));
    }

    /**
     * 根据角色获取用户
     */
    @GetMapping("/role/{role}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @Operation(summary = "根据角色获取用户", description = "根据角色获取用户列表")
    public ResponseEntity<ApiResponse<Page<AuthResponseDto.UserDto>>> getUsersByRole(
            @PathVariable UserRole role, Pageable pageable) {
        Page<User> users = userService.getUsersByRole(role, pageable);
        Page<AuthResponseDto.UserDto> userDtos = users.map(this::convertToUserDto);
        return ResponseEntity.ok(ApiResponse.success(userDtos, users));
    }

    /**
     * 搜索用户
     */
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @Operation(summary = "搜索用户", description = "根据关键词搜索用户")
    public ResponseEntity<ApiResponse<Page<AuthResponseDto.UserDto>>> searchUsers(
            @RequestParam String keyword, Pageable pageable) {
        Page<User> users = userService.searchUsers(keyword, pageable);
        Page<AuthResponseDto.UserDto> userDtos = users.map(this::convertToUserDto);
        return ResponseEntity.ok(ApiResponse.success(userDtos, users));
    }

    /**
     * 分配用户角色（管理员）
     * 验证: 需求 1.4
     */
    @PutMapping("/{userId}/role")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "分配用户角色", description = "管理员分配用户角色")
    public ResponseEntity<ApiResponse<AuthResponseDto.UserDto>> assignRole(
            @PathVariable String userId,
            @RequestParam UserRole role) {
        User updatedUser = userService.assignRole(userId, role);
        return ResponseEntity.ok(ApiResponse.success(convertToUserDto(updatedUser), "角色分配成功"));
    }

    /**
     * 启用/禁用用户账户（管理员）
     */
    @PutMapping("/{userId}/enabled")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "启用/禁用用户", description = "管理员启用或禁用用户账户")
    public ResponseEntity<ApiResponse<AuthResponseDto.UserDto>> setUserEnabled(
            @PathVariable String userId,
            @RequestParam boolean enabled,
            HttpServletRequest request) {
        User updatedUser = userService.setUserEnabled(userId, enabled, request);
        String message = enabled ? "用户已启用" : "用户已禁用";
        return ResponseEntity.ok(ApiResponse.success(convertToUserDto(updatedUser), message));
    }

    /**
     * 获取用户活动日志
     * 验证: 需求 1.5
     */
    @GetMapping("/{userId}/activity-logs")
    @Operation(summary = "获取用户活动日志", description = "获取指定用户的活动日志")
    public ResponseEntity<ApiResponse<Page<UserActivityLog>>> getUserActivityLogs(
            @PathVariable String userId,
            @AuthenticationPrincipal User currentUser,
            Pageable pageable) {
        
        // 检查权限：只能查看自己的日志，或者管理员可以查看任何人
        if (!currentUser.getId().equals(userId) && currentUser.getRole() != UserRole.ADMIN) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.error(403, "无权限查看其他用户日志"));
        }
        
        Page<UserActivityLog> logs = activityLogService.getUserActivityLogs(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success(logs));
    }

    /**
     * 转换User实体为UserDto
     */
    private AuthResponseDto.UserDto convertToUserDto(User user) {
        return AuthResponseDto.UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .avatar(user.getAvatar())
                .enabled(user.getEnabled())
                .build();
    }
}
