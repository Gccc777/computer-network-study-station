package com.learning.platform.controller;

import com.learning.platform.common.ApiResponse;
import com.learning.platform.dto.*;
import com.learning.platform.service.DiscussionService;
import com.learning.platform.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 讨论区控制器
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "讨论区管理", description = "讨论帖和评论管理、通知功能")
public class DiscussionController {

    private final DiscussionService discussionService;
    private final NotificationService notificationService;

    @PostMapping("/chapters/{chapterId}/discussions")
    @Operation(summary = "创建讨论帖", description = "在章节内创建新的讨论帖")
    public ResponseEntity<ApiResponse<DiscussionDto>> createDiscussion(
            @PathVariable String chapterId,
            @Valid @RequestBody CreateDiscussionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        DiscussionDto discussion = discussionService.createDiscussion(chapterId, userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success(discussion, "讨论帖创建成功"));
    }

    @GetMapping("/chapters/{chapterId}/discussions")
    @Operation(summary = "获取章节讨论列表", description = "获取章节的所有讨论帖")
    public ResponseEntity<ApiResponse<Page<DiscussionDto>>> getDiscussionsByChapter(
            @PathVariable String chapterId,
            Pageable pageable) {
        Page<DiscussionDto> discussions = discussionService.getDiscussionsByChapter(chapterId, pageable);
        return ResponseEntity.ok(ApiResponse.success(discussions));
    }

    @GetMapping("/chapters/{chapterId}/discussions/search")
    @Operation(summary = "搜索讨论帖", description = "在章节内搜索讨论帖")
    public ResponseEntity<ApiResponse<Page<DiscussionDto>>> searchDiscussions(
            @PathVariable String chapterId,
            @RequestParam String keyword,
            Pageable pageable) {
        Page<DiscussionDto> discussions = discussionService.searchDiscussions(chapterId, keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success(discussions));
    }

    @GetMapping("/discussions/{discussionId}")
    @Operation(summary = "获取讨论帖详情", description = "获取讨论帖详细信息包括评论")
    public ResponseEntity<ApiResponse<DiscussionDto>> getDiscussion(@PathVariable String discussionId) {
        DiscussionDto discussion = discussionService.getDiscussionWithComments(discussionId);
        return ResponseEntity.ok(ApiResponse.success(discussion));
    }

    @PostMapping("/discussions/{discussionId}/comments")
    @Operation(summary = "添加评论", description = "为讨论帖添加评论或回复")
    public ResponseEntity<ApiResponse<CommentDto>> addComment(
            @PathVariable String discussionId,
            @Valid @RequestBody CreateCommentRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        CommentDto comment = discussionService.addComment(discussionId, userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success(comment, "评论添加成功"));
    }

    @PostMapping("/discussions/{discussionId}/comments/{commentId}/best-answer")
    @Operation(summary = "设置最佳答案", description = "将评论设置为最佳答案")
    public ResponseEntity<ApiResponse<CommentDto>> setBestAnswer(
            @PathVariable String discussionId,
            @PathVariable String commentId,
            @AuthenticationPrincipal UserDetails userDetails) {
        CommentDto comment = discussionService.setBestAnswer(discussionId, commentId, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(comment, "已设置为最佳答案"));
    }

    @PostMapping("/comments/{commentId}/approve")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @Operation(summary = "教师认可评论", description = "教师认可学生的评论")
    public ResponseEntity<ApiResponse<CommentDto>> approveComment(
            @PathVariable String commentId,
            @AuthenticationPrincipal UserDetails userDetails) {
        CommentDto comment = discussionService.approveComment(commentId, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(comment, "评论已认可"));
    }

    @PostMapping("/discussions/{discussionId}/pin")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @Operation(summary = "置顶/取消置顶", description = "置顶或取消置顶讨论帖")
    public ResponseEntity<ApiResponse<DiscussionDto>> togglePinDiscussion(@PathVariable String discussionId) {
        DiscussionDto discussion = discussionService.togglePinDiscussion(discussionId);
        return ResponseEntity.ok(ApiResponse.success(discussion, discussion.getPinned() ? "已置顶" : "已取消置顶"));
    }

    @PostMapping("/discussions/{discussionId}/close")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @Operation(summary = "关闭/开启讨论", description = "关闭或开启讨论帖")
    public ResponseEntity<ApiResponse<DiscussionDto>> toggleCloseDiscussion(@PathVariable String discussionId) {
        DiscussionDto discussion = discussionService.toggleCloseDiscussion(discussionId);
        return ResponseEntity.ok(ApiResponse.success(discussion, discussion.getClosed() ? "已关闭" : "已开启"));
    }

    @DeleteMapping("/discussions/{discussionId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @Operation(summary = "删除讨论帖", description = "删除讨论帖及其所有评论")
    public ResponseEntity<ApiResponse<Void>> deleteDiscussion(@PathVariable String discussionId) {
        discussionService.deleteDiscussion(discussionId);
        return ResponseEntity.ok(ApiResponse.success(null, "讨论帖删除成功"));
    }

    // 通知相关接口
    @GetMapping("/notifications")
    @Operation(summary = "获取通知列表", description = "获取用户的通知列表")
    public ResponseEntity<ApiResponse<Page<NotificationDto>>> getNotifications(
            @AuthenticationPrincipal UserDetails userDetails,
            Pageable pageable) {
        Page<NotificationDto> notifications = notificationService.getUserNotifications(userDetails.getUsername(), pageable);
        return ResponseEntity.ok(ApiResponse.success(notifications));
    }

    @GetMapping("/notifications/unread")
    @Operation(summary = "获取未读通知", description = "获取用户的未读通知列表")
    public ResponseEntity<ApiResponse<List<NotificationDto>>> getUnreadNotifications(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<NotificationDto> notifications = notificationService.getUnreadNotifications(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(notifications));
    }

    @GetMapping("/notifications/unread/count")
    @Operation(summary = "获取未读通知数量", description = "获取用户的未读通知数量")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount(
            @AuthenticationPrincipal UserDetails userDetails) {
        long count = notificationService.getUnreadCount(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(count));
    }

    @PostMapping("/notifications/{notificationId}/read")
    @Operation(summary = "标记通知为已读", description = "将指定通知标记为已读")
    public ResponseEntity<ApiResponse<Void>> markAsRead(@PathVariable String notificationId) {
        notificationService.markAsRead(notificationId);
        return ResponseEntity.ok(ApiResponse.success(null, "已标记为已读"));
    }

    @PostMapping("/notifications/read-all")
    @Operation(summary = "标记所有通知为已读", description = "将用户的所有通知标记为已读")
    public ResponseEntity<ApiResponse<Integer>> markAllAsRead(
            @AuthenticationPrincipal UserDetails userDetails) {
        int count = notificationService.markAllAsRead(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(count, "已标记" + count + "条通知为已读"));
    }

    @DeleteMapping("/notifications/read")
    @Operation(summary = "删除已读通知", description = "删除用户的所有已读通知")
    public ResponseEntity<ApiResponse<Integer>> deleteReadNotifications(
            @AuthenticationPrincipal UserDetails userDetails) {
        int count = notificationService.deleteReadNotifications(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(count, "已删除" + count + "条已读通知"));
    }
}
