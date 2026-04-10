package com.learning.platform.service;

import com.learning.platform.dto.*;
import com.learning.platform.entity.*;
import com.learning.platform.enums.NotificationType;
import com.learning.platform.enums.UserRole;
import com.learning.platform.exception.BusinessException;
import com.learning.platform.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 讨论区服务单元测试
 * 测试讨论区创建和互动功能
 * 需求: 3.5 - WHEN 学生在章节内提问 THEN THE Platform SHALL 创建讨论区供师生互动
 */
@ExtendWith(MockitoExtension.class)
class DiscussionServiceTest {

    @Mock
    private DiscussionRepository discussionRepository;

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ChapterRepository chapterRepository;

    @InjectMocks
    private DiscussionService discussionService;

    private CreateDiscussionRequest validDiscussionRequest;
    private CreateCommentRequest validCommentRequest;
    private User testStudent;
    private User testTeacher;
    private Discussion testDiscussion;
    private Comment testComment;

    @BeforeEach
    void setUp() {
        validDiscussionRequest = CreateDiscussionRequest.builder()
                .title("关于TCP三次握手的问题")
                .content("请问TCP三次握手的具体过程是什么？")
                .knowledgeNodeId("node-tcp-001")
                .tags("[\"TCP\", \"网络协议\"]")
                .build();

        validCommentRequest = CreateCommentRequest.builder()
                .content("TCP三次握手是建立可靠连接的过程...")
                .parentId(null)
                .build();

        testStudent = User.builder()
                .id("student-001")
                .username("student001")
                .firstName("张")
                .lastName("三")
                .role(UserRole.STUDENT)
                .build();

        testTeacher = User.builder()
                .id("teacher-001")
                .username("teacher001")
                .firstName("李")
                .lastName("老师")
                .role(UserRole.TEACHER)
                .build();

        testDiscussion = Discussion.builder()
                .id("discussion-001")
                .title("关于TCP三次握手的问题")
                .content("请问TCP三次握手的具体过程是什么？")
                .chapterId("chapter-001")
                .authorId("student001")
                .viewCount(0)
                .pinned(false)
                .resolved(false)
                .closed(false)
                .comments(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        testComment = Comment.builder()
                .id("comment-001")
                .content("TCP三次握手是建立可靠连接的过程...")
                .discussion(testDiscussion)
                .authorId("teacher001")
                .likeCount(0)
                .isBestAnswer(false)
                .teacherApproved(false)
                .createdAt(LocalDateTime.now())
                .build();
    }

    // ===== 讨论帖创建测试 =====

    @Test
    @DisplayName("应该成功创建讨论帖")
    void shouldCreateDiscussionSuccessfully() {
        // Given
        String chapterId = "chapter-001";
        String authorId = "student001";
        
        when(chapterRepository.existsById(chapterId)).thenReturn(true);
        when(discussionRepository.save(any(Discussion.class))).thenReturn(testDiscussion);
        when(userRepository.findByUsername(authorId)).thenReturn(Optional.of(testStudent));
        when(commentRepository.countByDiscussionId(anyString())).thenReturn(0L);

        // When
        DiscussionDto result = discussionService.createDiscussion(chapterId, authorId, validDiscussionRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo(validDiscussionRequest.getTitle());
        assertThat(result.getContent()).isEqualTo(validDiscussionRequest.getContent());
        assertThat(result.getChapterId()).isEqualTo(chapterId);
        assertThat(result.getPinned()).isFalse();
        assertThat(result.getResolved()).isFalse();
        assertThat(result.getClosed()).isFalse();

        verify(chapterRepository).existsById(chapterId);
        verify(discussionRepository).save(any(Discussion.class));
    }

    @Test
    @DisplayName("章节不存在时应该抛出异常")
    void shouldThrowExceptionWhenChapterNotExists() {
        // Given
        String chapterId = "nonexistent-chapter";
        String authorId = "student001";
        
        when(chapterRepository.existsById(chapterId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> discussionService.createDiscussion(chapterId, authorId, validDiscussionRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("章节不存在");

        verify(discussionRepository, never()).save(any(Discussion.class));
    }

    // ===== 评论添加测试 =====

    @Test
    @DisplayName("应该成功添加评论")
    void shouldAddCommentSuccessfully() {
        // Given
        String discussionId = "discussion-001";
        String authorId = "teacher001";
        
        when(discussionRepository.findById(discussionId)).thenReturn(Optional.of(testDiscussion));
        when(commentRepository.save(any(Comment.class))).thenReturn(testComment);
        when(userRepository.findByUsername(authorId)).thenReturn(Optional.of(testTeacher));

        // When
        CommentDto result = discussionService.addComment(discussionId, authorId, validCommentRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).isEqualTo(validCommentRequest.getContent());
        assertThat(result.getAuthorId()).isEqualTo(authorId);

        verify(discussionRepository).findById(discussionId);
        verify(commentRepository).save(any(Comment.class));
        // 验证发送了通知给帖子作者
        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    @DisplayName("讨论帖已关闭时不能添加评论")
    void shouldNotAddCommentWhenDiscussionClosed() {
        // Given
        String discussionId = "discussion-001";
        String authorId = "teacher001";
        testDiscussion.setClosed(true);
        
        when(discussionRepository.findById(discussionId)).thenReturn(Optional.of(testDiscussion));

        // When & Then
        assertThatThrownBy(() -> discussionService.addComment(discussionId, authorId, validCommentRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已关闭");

        verify(commentRepository, never()).save(any(Comment.class));
    }

    @Test
    @DisplayName("讨论帖不存在时添加评论应该抛出异常")
    void shouldThrowExceptionWhenDiscussionNotExistsForComment() {
        // Given
        String discussionId = "nonexistent-discussion";
        String authorId = "teacher001";
        
        when(discussionRepository.findById(discussionId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> discussionService.addComment(discussionId, authorId, validCommentRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("讨论帖不存在");
    }

    // ===== 最佳答案设置测试 =====

    @Test
    @DisplayName("帖子作者应该能设置最佳答案")
    void shouldSetBestAnswerByAuthor() {
        // Given
        String discussionId = "discussion-001";
        String commentId = "comment-001";
        String userId = "student001"; // 帖子作者
        
        when(discussionRepository.findById(discussionId)).thenReturn(Optional.of(testDiscussion));
        when(commentRepository.findByDiscussionIdAndIsBestAnswerTrue(discussionId)).thenReturn(Optional.empty());
        when(commentRepository.findById(commentId)).thenReturn(Optional.of(testComment));
        when(commentRepository.save(any(Comment.class))).thenReturn(testComment);
        when(discussionRepository.save(any(Discussion.class))).thenReturn(testDiscussion);
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(testTeacher));

        // When
        CommentDto result = discussionService.setBestAnswer(discussionId, commentId, userId);

        // Then
        assertThat(result).isNotNull();
        verify(commentRepository).save(any(Comment.class));
        verify(discussionRepository).save(any(Discussion.class));
    }

    @Test
    @DisplayName("非帖子作者不能设置最佳答案")
    void shouldNotSetBestAnswerByNonAuthor() {
        // Given
        String discussionId = "discussion-001";
        String commentId = "comment-001";
        String userId = "other-user"; // 非帖子作者
        
        when(discussionRepository.findById(discussionId)).thenReturn(Optional.of(testDiscussion));

        // When & Then
        assertThatThrownBy(() -> discussionService.setBestAnswer(discussionId, commentId, userId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("只有帖子作者可以设置最佳答案");
    }

    // ===== 教师认可评论测试 =====

    @Test
    @DisplayName("教师应该能认可评论")
    void shouldApproveCommentByTeacher() {
        // Given
        String commentId = "comment-001";
        String teacherId = "teacher001";
        
        when(userRepository.findByUsername(teacherId)).thenReturn(Optional.of(testTeacher));
        when(commentRepository.findById(commentId)).thenReturn(Optional.of(testComment));
        when(commentRepository.save(any(Comment.class))).thenReturn(testComment);

        // When
        CommentDto result = discussionService.approveComment(commentId, teacherId);

        // Then
        assertThat(result).isNotNull();
        verify(commentRepository).save(any(Comment.class));
        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    @DisplayName("学生不能认可评论")
    void shouldNotApproveCommentByStudent() {
        // Given
        String commentId = "comment-001";
        String studentId = "student001";
        
        when(userRepository.findByUsername(studentId)).thenReturn(Optional.of(testStudent));

        // When & Then
        assertThatThrownBy(() -> discussionService.approveComment(commentId, studentId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("只有教师可以认可评论");
    }

    // ===== 讨论帖管理测试 =====

    @Test
    @DisplayName("应该能置顶讨论帖")
    void shouldTogglePinDiscussion() {
        // Given
        String discussionId = "discussion-001";
        testDiscussion.setPinned(false);
        testDiscussion.setAuthorId("student001");
        
        Discussion pinnedDiscussion = Discussion.builder()
                .id(discussionId)
                .title(testDiscussion.getTitle())
                .authorId("student001")
                .pinned(true)
                .build();
        
        when(discussionRepository.findById(discussionId)).thenReturn(Optional.of(testDiscussion));
        when(discussionRepository.save(any(Discussion.class))).thenReturn(pinnedDiscussion);
        when(userRepository.findByUsername("student001")).thenReturn(Optional.of(testStudent));
        when(commentRepository.countByDiscussionId(anyString())).thenReturn(0L);

        // When
        DiscussionDto result = discussionService.togglePinDiscussion(discussionId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getPinned()).isTrue();
        verify(discussionRepository).save(any(Discussion.class));
    }

    @Test
    @DisplayName("应该能关闭讨论帖")
    void shouldToggleCloseDiscussion() {
        // Given
        String discussionId = "discussion-001";
        testDiscussion.setClosed(false);
        testDiscussion.setAuthorId("student001");
        
        Discussion closedDiscussion = Discussion.builder()
                .id(discussionId)
                .title(testDiscussion.getTitle())
                .authorId("student001")
                .closed(true)
                .build();
        
        when(discussionRepository.findById(discussionId)).thenReturn(Optional.of(testDiscussion));
        when(discussionRepository.save(any(Discussion.class))).thenReturn(closedDiscussion);
        when(userRepository.findByUsername("student001")).thenReturn(Optional.of(testStudent));
        when(commentRepository.countByDiscussionId(anyString())).thenReturn(0L);

        // When
        DiscussionDto result = discussionService.toggleCloseDiscussion(discussionId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getClosed()).isTrue();
        verify(discussionRepository).save(any(Discussion.class));
    }

    @Test
    @DisplayName("应该能删除讨论帖")
    void shouldDeleteDiscussion() {
        // Given
        String discussionId = "discussion-001";
        
        when(discussionRepository.existsById(discussionId)).thenReturn(true);
        doNothing().when(discussionRepository).deleteById(discussionId);

        // When
        discussionService.deleteDiscussion(discussionId);

        // Then
        verify(discussionRepository).existsById(discussionId);
        verify(discussionRepository).deleteById(discussionId);
    }

    @Test
    @DisplayName("删除不存在的讨论帖应该抛出异常")
    void shouldThrowExceptionWhenDeletingNonExistentDiscussion() {
        // Given
        String discussionId = "nonexistent-discussion";
        
        when(discussionRepository.existsById(discussionId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> discussionService.deleteDiscussion(discussionId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("讨论帖不存在");

        verify(discussionRepository, never()).deleteById(anyString());
    }

    // ===== 通知功能测试 =====

    @Test
    @DisplayName("添加评论时应该通知帖子作者")
    void shouldNotifyDiscussionAuthorWhenCommentAdded() {
        // Given
        String discussionId = "discussion-001";
        String commentAuthorId = "teacher001"; // 不同于帖子作者
        
        when(discussionRepository.findById(discussionId)).thenReturn(Optional.of(testDiscussion));
        when(commentRepository.save(any(Comment.class))).thenReturn(testComment);
        when(userRepository.findByUsername(commentAuthorId)).thenReturn(Optional.of(testTeacher));

        // When
        discussionService.addComment(discussionId, commentAuthorId, validCommentRequest);

        // Then
        ArgumentCaptor<Notification> notificationCaptor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(notificationCaptor.capture());
        
        Notification savedNotification = notificationCaptor.getValue();
        assertThat(savedNotification.getUserId()).isEqualTo(testDiscussion.getAuthorId());
        assertThat(savedNotification.getNotificationType()).isEqualTo(NotificationType.DISCUSSION_REPLY);
    }

    @Test
    @DisplayName("帖子作者自己评论时不应该发送通知")
    void shouldNotNotifyWhenAuthorCommentsOnOwnDiscussion() {
        // Given
        String discussionId = "discussion-001";
        String authorId = "student001"; // 帖子作者自己评论
        
        // 设置testComment的authorId为student001
        Comment selfComment = Comment.builder()
                .id("comment-002")
                .content("我自己补充一下...")
                .discussion(testDiscussion)
                .authorId("student001")
                .likeCount(0)
                .isBestAnswer(false)
                .teacherApproved(false)
                .createdAt(LocalDateTime.now())
                .build();
        
        when(discussionRepository.findById(discussionId)).thenReturn(Optional.of(testDiscussion));
        when(commentRepository.save(any(Comment.class))).thenReturn(selfComment);
        when(userRepository.findByUsername("student001")).thenReturn(Optional.of(testStudent));

        // When
        discussionService.addComment(discussionId, authorId, validCommentRequest);

        // Then - 不应该发送通知
        verify(notificationRepository, never()).save(any(Notification.class));
    }
}
