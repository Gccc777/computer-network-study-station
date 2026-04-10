package com.learning.platform.service;

import com.learning.platform.dto.*;
import com.learning.platform.entity.*;
import com.learning.platform.enums.NotificationType;
import com.learning.platform.enums.UserRole;
import com.learning.platform.exception.BusinessException;
import com.learning.platform.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 讨论区服务类 (Discussion Service)
 * 
 * 该服务类提供讨论区的核心业务逻辑，包括讨论帖的创建、评论管理、
 * 最佳答案设置、教师认可、通知发送等功能。
 * 
 * This service class provides core business logic for discussion forum,
 * including discussion creation, comment management, best answer setting,
 * teacher approval, and notification sending.
 * 
 * 主要功能 (Main Features):
 * - 讨论帖CRUD操作 (Discussion CRUD operations)
 * - 评论与回复管理 (Comment and reply management)
 * - 最佳答案机制 (Best answer mechanism)
 * - 教师认可功能 (Teacher approval feature)
 * - 置顶与关闭功能 (Pin and close features)
 * - 通知系统集成 (Notification system integration)
 * 
 * 验证: 需求 6.1 - 讨论区功能
 * Validation: Requirement 6.1 - Discussion Forum Feature
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DiscussionService {

    // ==================== 依赖注入 (Dependency Injection) ====================
    
    /** 讨论帖数据仓库 (Discussion repository) */
    private final DiscussionRepository discussionRepository;
    
    /** 评论数据仓库 (Comment repository) */
    private final CommentRepository commentRepository;
    
    /** 通知数据仓库 (Notification repository) */
    private final NotificationRepository notificationRepository;
    
    /** 用户数据仓库 (User repository) */
    private final UserRepository userRepository;
    
    /** 章节数据仓库 (Chapter repository) */
    private final ChapterRepository chapterRepository;

    // ==================== 讨论帖管理 (Discussion Management) ====================

    /**
     * 创建讨论帖 (Create Discussion)
     * 
     * 在指定章节下创建新的讨论帖。
     * Creates a new discussion post under specified chapter.
     * 
     * 初始状态 (Initial Status):
     * - 浏览次数: 0 (View count: 0)
     * - 置顶: 否 (Pinned: no)
     * - 已解决: 否 (Resolved: no)
     * - 已关闭: 否 (Closed: no)
     * 
     * @param chapterId 章节ID (Chapter ID)
     * @param authorId 作者ID (Author ID)
     * @param request 创建讨论请求 (Create discussion request)
     * @return 创建的讨论DTO (Created discussion DTO)
     * @throws BusinessException 当章节不存在时 (When chapter not found)
     */
    @Transactional
    public DiscussionDto createDiscussion(String chapterId, String authorId, CreateDiscussionRequest request) {
        // 验证章节存在 (Validate chapter exists)
        if (!chapterRepository.existsById(chapterId)) {
            throw new BusinessException("章节不存在: " + chapterId);
        }

        // 构建讨论帖实体 (Build discussion entity)
        Discussion discussion = Discussion.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .chapterId(chapterId)
                .authorId(authorId)
                .knowledgeNodeId(request.getKnowledgeNodeId())
                .tags(request.getTags())
                .viewCount(0)
                .pinned(false)
                .resolved(false)
                .closed(false)
                .build();

        Discussion savedDiscussion = discussionRepository.save(discussion);
        log.info("Created discussion: {} by user: {}", savedDiscussion.getId(), authorId);
        return convertToDiscussionDto(savedDiscussion);
    }

    /**
     * 获取讨论帖详情(包含评论) (Get Discussion with Comments)
     * 
     * 获取讨论帖的完整信息，包括所有评论。同时增加浏览次数。
     * Gets complete discussion information including all comments. Also increments view count.
     * 
     * @param discussionId 讨论帖ID (Discussion ID)
     * @return 讨论DTO (Discussion DTO)
     * @throws BusinessException 当讨论帖不存在时 (When discussion not found)
     */
    @Transactional
    public DiscussionDto getDiscussionWithComments(String discussionId) {
        Discussion discussion = discussionRepository.findByIdWithComments(discussionId)
                .orElseThrow(() -> new BusinessException("讨论帖不存在: " + discussionId));
        
        // 增加浏览次数 (Increment view count)
        discussion.incrementViewCount();
        discussionRepository.save(discussion);
        
        return convertToDiscussionDtoWithComments(discussion);
    }

    /**
     * 获取章节的讨论帖列表 (Get Discussions by Chapter)
     * 
     * 分页获取指定章节下的所有讨论帖。
     * Gets paginated discussions under specified chapter.
     * 
     * @param chapterId 章节ID (Chapter ID)
     * @param pageable 分页参数 (Pagination parameters)
     * @return 分页讨论列表 (Paginated discussion list)
     */
    @Transactional(readOnly = true)
    public Page<DiscussionDto> getDiscussionsByChapter(String chapterId, Pageable pageable) {
        return discussionRepository.findByChapterId(chapterId, pageable)
                .map(this::convertToDiscussionDto);
    }

    /**
     * 搜索讨论帖 (Search Discussions)
     * 
     * 在指定章节内根据关键词搜索讨论帖。
     * Searches discussions by keyword within specified chapter.
     * 
     * @param chapterId 章节ID (Chapter ID)
     * @param keyword 搜索关键词 (Search keyword)
     * @param pageable 分页参数 (Pagination parameters)
     * @return 分页搜索结果 (Paginated search results)
     */
    @Transactional(readOnly = true)
    public Page<DiscussionDto> searchDiscussions(String chapterId, String keyword, Pageable pageable) {
        return discussionRepository.searchInChapter(chapterId, keyword, pageable)
                .map(this::convertToDiscussionDto);
    }

    // ==================== 评论管理 (Comment Management) ====================

    /**
     * 添加评论 (Add Comment)
     * 
     * 向讨论帖添加评论或回复。支持嵌套回复。
     * 添加评论后会自动发送通知给相关用户。
     * 
     * Adds comment or reply to discussion. Supports nested replies.
     * Automatically sends notifications to related users after adding comment.
     * 
     * 通知规则 (Notification Rules):
     * - 回复帖子：通知帖子作者 (Reply to post: notify post author)
     * - 回复评论：通知被回复的评论作者 (Reply to comment: notify comment author)
     * 
     * @param discussionId 讨论帖ID (Discussion ID)
     * @param authorId 评论作者ID (Comment author ID)
     * @param request 创建评论请求 (Create comment request)
     * @return 创建的评论DTO (Created comment DTO)
     * @throws BusinessException 当讨论帖不存在或已关闭时 (When discussion not found or closed)
     */
    @Transactional
    public CommentDto addComment(String discussionId, String authorId, CreateCommentRequest request) {
        Discussion discussion = discussionRepository.findById(discussionId)
                .orElseThrow(() -> new BusinessException("讨论帖不存在: " + discussionId));

        // 检查讨论帖是否已关闭 (Check if discussion is closed)
        if (discussion.getClosed()) {
            throw new BusinessException("该讨论帖已关闭，无法添加评论");
        }

        // 构建评论实体 (Build comment entity)
        Comment comment = Comment.builder()
                .content(request.getContent())
                .discussion(discussion)
                .authorId(authorId)
                .parentId(request.getParentId())
                .likeCount(0)
                .isBestAnswer(false)
                .teacherApproved(false)
                .build();

        Comment savedComment = commentRepository.save(comment);
        log.info("Added comment: {} to discussion: {} by user: {}", savedComment.getId(), discussionId, authorId);

        // 发送通知给帖子作者 (Send notification to post author)
        if (!authorId.equals(discussion.getAuthorId())) {
            sendNotification(discussion.getAuthorId(), authorId, NotificationType.DISCUSSION_REPLY,
                    "您的帖子收到了新回复", "有人回复了您的帖子: " + discussion.getTitle(),
                    discussionId, "discussion");
        }

        // 如果是回复评论，通知被回复的用户 (If replying to comment, notify the replied user)
        if (request.getParentId() != null) {
            commentRepository.findById(request.getParentId()).ifPresent(parentComment -> {
                if (!authorId.equals(parentComment.getAuthorId())) {
                    sendNotification(parentComment.getAuthorId(), authorId, NotificationType.COMMENT_REPLY,
                            "您的评论收到了新回复", "有人回复了您的评论",
                            savedComment.getId(), "comment");
                }
            });
        }

        return convertToCommentDto(savedComment);
    }

    /**
     * 设置最佳答案 (Set Best Answer)
     * 
     * 帖子作者可以将某个评论设置为最佳答案。
     * 设置后讨论帖会被标记为已解决。
     * 
     * Post author can set a comment as best answer.
     * Discussion will be marked as resolved after setting.
     * 
     * @param discussionId 讨论帖ID (Discussion ID)
     * @param commentId 评论ID (Comment ID)
     * @param userId 操作用户ID (Operating user ID)
     * @return 更新后的评论DTO (Updated comment DTO)
     * @throws BusinessException 当讨论帖不存在、评论不存在或无权限时 (When discussion/comment not found or no permission)
     */
    @Transactional
    public CommentDto setBestAnswer(String discussionId, String commentId, String userId) {
        Discussion discussion = discussionRepository.findById(discussionId)
                .orElseThrow(() -> new BusinessException("讨论帖不存在: " + discussionId));

        // 只有帖子作者可以设置最佳答案 (Only post author can set best answer)
        if (!discussion.getAuthorId().equals(userId)) {
            throw new BusinessException("只有帖子作者可以设置最佳答案");
        }

        // 取消之前的最佳答案 (Cancel previous best answer)
        commentRepository.findByDiscussionIdAndIsBestAnswerTrue(discussionId)
                .ifPresent(oldBest -> {
                    oldBest.setIsBestAnswer(false);
                    commentRepository.save(oldBest);
                });

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new BusinessException("评论不存在: " + commentId));

        // 设置新的最佳答案 (Set new best answer)
        comment.setIsBestAnswer(true);
        Comment savedComment = commentRepository.save(comment);

        // 标记讨论帖为已解决 (Mark discussion as resolved)
        discussion.setResolved(true);
        discussionRepository.save(discussion);

        // 通知评论作者 (Notify comment author)
        if (!comment.getAuthorId().equals(userId)) {
            sendNotification(comment.getAuthorId(), userId, NotificationType.BEST_ANSWER,
                    "您的回答被选为最佳答案", "您在帖子\"" + discussion.getTitle() + "\"中的回答被选为最佳答案",
                    commentId, "comment");
        }

        log.info("Set best answer: {} for discussion: {}", commentId, discussionId);
        return convertToCommentDto(savedComment);
    }

    /**
     * 教师认可评论 (Teacher Approve Comment)
     * 
     * 教师可以认可优质评论，增加评论的可信度。
     * Teacher can approve quality comments to increase credibility.
     * 
     * @param commentId 评论ID (Comment ID)
     * @param teacherId 教师ID (Teacher ID)
     * @return 更新后的评论DTO (Updated comment DTO)
     * @throws BusinessException 当用户不存在、不是教师或评论不存在时 (When user not found, not teacher, or comment not found)
     */
    @Transactional
    public CommentDto approveComment(String commentId, String teacherId) {
        // 验证教师身份 (Validate teacher identity)
        User teacher = userRepository.findByUsername(teacherId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        if (teacher.getRole() != UserRole.TEACHER && teacher.getRole() != UserRole.ADMIN) {
            throw new BusinessException("只有教师可以认可评论");
        }

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new BusinessException("评论不存在: " + commentId));

        // 设置教师认可 (Set teacher approved)
        comment.setTeacherApproved(true);
        Comment savedComment = commentRepository.save(comment);

        // 通知评论作者 (Notify comment author)
        sendNotification(comment.getAuthorId(), teacherId, NotificationType.TEACHER_APPROVED,
                "您的回答获得了教师认可", "教师认可了您的回答",
                commentId, "comment");

        log.info("Teacher {} approved comment: {}", teacherId, commentId);
        return convertToCommentDto(savedComment);
    }

    // ==================== 讨论帖状态管理 (Discussion Status Management) ====================

    /**
     * 置顶/取消置顶讨论帖 (Toggle Pin Discussion)
     * 
     * 切换讨论帖的置顶状态。置顶的帖子会显示在列表顶部。
     * Toggles discussion pin status. Pinned posts appear at top of list.
     * 
     * @param discussionId 讨论帖ID (Discussion ID)
     * @return 更新后的讨论DTO (Updated discussion DTO)
     * @throws BusinessException 当讨论帖不存在时 (When discussion not found)
     */
    @Transactional
    public DiscussionDto togglePinDiscussion(String discussionId) {
        Discussion discussion = discussionRepository.findById(discussionId)
                .orElseThrow(() -> new BusinessException("讨论帖不存在: " + discussionId));

        // 切换置顶状态 (Toggle pin status)
        discussion.setPinned(!discussion.getPinned());
        Discussion savedDiscussion = discussionRepository.save(discussion);
        log.info("Toggled pin for discussion: {}, pinned: {}", discussionId, savedDiscussion.getPinned());
        return convertToDiscussionDto(savedDiscussion);
    }

    /**
     * 关闭/开启讨论帖 (Toggle Close Discussion)
     * 
     * 切换讨论帖的关闭状态。关闭的帖子不能添加新评论。
     * Toggles discussion close status. Closed posts cannot receive new comments.
     * 
     * @param discussionId 讨论帖ID (Discussion ID)
     * @return 更新后的讨论DTO (Updated discussion DTO)
     * @throws BusinessException 当讨论帖不存在时 (When discussion not found)
     */
    @Transactional
    public DiscussionDto toggleCloseDiscussion(String discussionId) {
        Discussion discussion = discussionRepository.findById(discussionId)
                .orElseThrow(() -> new BusinessException("讨论帖不存在: " + discussionId));

        // 切换关闭状态 (Toggle close status)
        discussion.setClosed(!discussion.getClosed());
        Discussion savedDiscussion = discussionRepository.save(discussion);
        log.info("Toggled close for discussion: {}, closed: {}", discussionId, savedDiscussion.getClosed());
        return convertToDiscussionDto(savedDiscussion);
    }

    /**
     * 删除讨论帖 (Delete Discussion)
     * 
     * 删除指定的讨论帖及其所有评论。
     * Deletes specified discussion and all its comments.
     * 
     * @param discussionId 讨论帖ID (Discussion ID)
     * @throws BusinessException 当讨论帖不存在时 (When discussion not found)
     */
    @Transactional
    public void deleteDiscussion(String discussionId) {
        if (!discussionRepository.existsById(discussionId)) {
            throw new BusinessException("讨论帖不存在: " + discussionId);
        }
        discussionRepository.deleteById(discussionId);
        log.info("Deleted discussion: {}", discussionId);
    }

    // ==================== 通知服务 (Notification Service) ====================

    /**
     * 发送通知 (Send Notification)
     * 
     * 向指定用户发送系统通知。
     * Sends system notification to specified user.
     * 
     * @param userId 接收用户ID (Recipient user ID)
     * @param senderId 发送者ID (Sender ID)
     * @param type 通知类型 (Notification type)
     * @param title 通知标题 (Notification title)
     * @param content 通知内容 (Notification content)
     * @param resourceId 关联资源ID (Related resource ID)
     * @param resourceType 资源类型 (Resource type)
     */
    private void sendNotification(String userId, String senderId, NotificationType type,
                                  String title, String content, String resourceId, String resourceType) {
        Notification notification = Notification.builder()
                .userId(userId)
                .senderId(senderId)
                .notificationType(type)
                .title(title)
                .content(content)
                .resourceId(resourceId)
                .resourceType(resourceType)
                .isRead(false)
                .build();
        notificationRepository.save(notification);
    }

    // ==================== 转换方法 (Conversion Methods) ====================

    /**
     * 转换为DiscussionDto (Convert to DiscussionDto)
     * 
     * 将讨论帖实体转换为DTO对象，包含作者信息和评论数。
     * Converts discussion entity to DTO object with author info and comment count.
     * 
     * @param discussion 讨论帖实体 (Discussion entity)
     * @return 讨论DTO (Discussion DTO)
     */
    private DiscussionDto convertToDiscussionDto(Discussion discussion) {
        // 获取作者信息 (Get author info)
        User author = userRepository.findByUsername(discussion.getAuthorId()).orElse(null);
        // 获取评论数 (Get comment count)
        long commentCount = commentRepository.countByDiscussionId(discussion.getId());

        return DiscussionDto.builder()
                .id(discussion.getId())
                .title(discussion.getTitle())
                .content(discussion.getContent())
                .chapterId(discussion.getChapterId())
                .authorId(discussion.getAuthorId())
                .authorName(author != null ? author.getFirstName() + " " + author.getLastName() : "Unknown")
                .authorAvatar(author != null ? author.getAvatar() : null)
                .viewCount(discussion.getViewCount())
                .pinned(discussion.getPinned())
                .resolved(discussion.getResolved())
                .closed(discussion.getClosed())
                .knowledgeNodeId(discussion.getKnowledgeNodeId())
                .tags(discussion.getTags())
                .commentCount((int) commentCount)
                .createdAt(discussion.getCreatedAt())
                .updatedAt(discussion.getUpdatedAt())
                .build();
    }

    /**
     * 转换为DiscussionDto(包含评论) (Convert to DiscussionDto with Comments)
     * 
     * 将讨论帖实体转换为DTO对象，包含完整的评论树结构。
     * Converts discussion entity to DTO object with complete comment tree structure.
     * 
     * @param discussion 讨论帖实体 (Discussion entity)
     * @return 讨论DTO (Discussion DTO)
     */
    private DiscussionDto convertToDiscussionDtoWithComments(Discussion discussion) {
        DiscussionDto dto = convertToDiscussionDto(discussion);
        
        // 获取顶级评论 (Get top-level comments)
        List<Comment> topLevelComments = commentRepository
                .findByDiscussionIdAndParentIdIsNullOrderByCreatedAtAsc(discussion.getId());
        
        // 转换评论并包含回复 (Convert comments with replies)
        dto.setComments(topLevelComments.stream()
                .map(this::convertToCommentDtoWithReplies)
                .collect(Collectors.toList()));
        
        return dto;
    }

    /**
     * 转换为CommentDto (Convert to CommentDto)
     * 
     * 将评论实体转换为DTO对象，包含作者信息。
     * Converts comment entity to DTO object with author info.
     * 
     * @param comment 评论实体 (Comment entity)
     * @return 评论DTO (Comment DTO)
     */
    private CommentDto convertToCommentDto(Comment comment) {
        // 获取作者信息 (Get author info)
        User author = userRepository.findByUsername(comment.getAuthorId()).orElse(null);

        return CommentDto.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .discussionId(comment.getDiscussion() != null ? comment.getDiscussion().getId() : null)
                .authorId(comment.getAuthorId())
                .authorName(author != null ? author.getFirstName() + " " + author.getLastName() : "Unknown")
                .authorAvatar(author != null ? author.getAvatar() : null)
                .authorRole(author != null ? author.getRole().name() : null)
                .parentId(comment.getParentId())
                .likeCount(comment.getLikeCount())
                .isBestAnswer(comment.getIsBestAnswer())
                .teacherApproved(comment.getTeacherApproved())
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .build();
    }

    /**
     * 转换为CommentDto(包含回复) (Convert to CommentDto with Replies)
     * 
     * 将评论实体转换为DTO对象，包含所有子回复。
     * Converts comment entity to DTO object with all child replies.
     * 
     * @param comment 评论实体 (Comment entity)
     * @return 评论DTO (Comment DTO)
     */
    private CommentDto convertToCommentDtoWithReplies(Comment comment) {
        CommentDto dto = convertToCommentDto(comment);
        
        // 获取子回复 (Get child replies)
        List<Comment> replies = commentRepository.findByParentIdOrderByCreatedAtAsc(comment.getId());
        dto.setReplies(replies.stream()
                .map(this::convertToCommentDto)
                .collect(Collectors.toList()));
        
        return dto;
    }
}
