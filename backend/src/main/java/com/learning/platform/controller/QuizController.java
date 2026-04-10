package com.learning.platform.controller;

import com.learning.platform.common.ApiResponse;
import com.learning.platform.dto.*;
import com.learning.platform.service.ChapterQuizBankService;
import com.learning.platform.service.ChapterMasteryCheckinService;
import com.learning.platform.service.QuizService;
import com.learning.platform.service.StudentChapterMasteryService;
import com.learning.platform.service.AchievementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 测验管理控制器
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "测验管理", description = "测验CRUD操作、答题和错题本管理")
public class QuizController {

    private final QuizService quizService;
    private final ChapterQuizBankService chapterQuizBankService;
    private final ChapterMasteryCheckinService chapterMasteryCheckinService;
    private final StudentChapterMasteryService studentChapterMasteryService;
    private final AchievementService achievementService;

    @PostMapping("/chapters/{chapterId}/quizzes")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @Operation(summary = "创建测验", description = "为章节创建新测验")
    public ResponseEntity<ApiResponse<QuizDto>> createQuiz(
            @PathVariable String chapterId,
            @Valid @RequestBody CreateQuizRequest request) {
        QuizDto quiz = quizService.createQuiz(chapterId, request);
        return ResponseEntity.ok(ApiResponse.success(quiz, "测验创建成功"));
    }

    @GetMapping("/chapters/{chapterId}/quizzes")
    @Operation(summary = "获取章节测验列表", description = "获取章节的所有测验")
    public ResponseEntity<ApiResponse<List<QuizDto>>> getQuizzesByChapter(
            @PathVariable String chapterId) {
        List<QuizDto> quizzes = quizService.getQuizzesByChapter(chapterId);
        return ResponseEntity.ok(ApiResponse.success(quizzes));
    }

    @GetMapping("/quizzes/{quizId}")
    @Operation(summary = "获取测验详情", description = "获取测验详细信息包括题目(学生端不显示答案)")
    public ResponseEntity<ApiResponse<QuizDto>> getQuiz(
            @PathVariable String quizId,
            @RequestParam(defaultValue = "false") boolean showAnswers) {
        QuizDto quiz = quizService.getQuizWithQuestions(quizId, showAnswers);
        return ResponseEntity.ok(ApiResponse.success(quiz));
    }

    @GetMapping("/chapter-quizzes/{courseId}/{chapterId}")
    @Operation(summary = "获取章节阶段测试题目", description = "获取课程指定章节的阶段测试题目")
    public ResponseEntity<ApiResponse<List<ChapterQuizQuestionDto>>> getChapterQuizQuestions(
            @PathVariable String courseId,
            @PathVariable String chapterId) {
        List<ChapterQuizQuestionDto> questions = chapterQuizBankService.getChapterQuizQuestions(courseId, chapterId);
        return ResponseEntity.ok(ApiResponse.success(questions));
    }

    @GetMapping("/quizzes/{quizId}/teacher")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @Operation(summary = "获取测验详情(教师端)", description = "获取测验详细信息包括答案")
    public ResponseEntity<ApiResponse<QuizDto>> getQuizForTeacher(@PathVariable String quizId) {
        QuizDto quiz = quizService.getQuizWithQuestions(quizId, true);
        return ResponseEntity.ok(ApiResponse.success(quiz));
    }

    @PostMapping("/quizzes/{quizId}/questions")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    @Operation(summary = "添加题目", description = "为测验添加题目")
    public ResponseEntity<ApiResponse<QuestionDto>> addQuestion(
            @PathVariable String quizId,
            @Valid @RequestBody CreateQuestionRequest request) {
        QuestionDto question = quizService.addQuestion(quizId, request);
        return ResponseEntity.ok(ApiResponse.success(question, "题目添加成功"));
    }

    @PostMapping("/quizzes/submit")
    @Operation(summary = "提交测验答案", description = "提交测验答案并获取自动批改结果")
    public ResponseEntity<ApiResponse<QuizAttemptDto>> submitQuiz(
            @Valid @RequestBody SubmitQuizRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        QuizAttemptDto result = quizService.submitQuiz(userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success(result, "测验提交成功"));
    }

    @PostMapping("/quizzes/chapter-submit")
    @Operation(summary = "提交章节阶段测试", description = "提交课程章节阶段测试结果，写入测验尝试与学习行为")
    public ResponseEntity<ApiResponse<QuizAttemptDto>> submitChapterQuiz(
            @Valid @RequestBody ChapterQuizSubmitRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        QuizAttemptDto result = quizService.submitChapterQuiz(userDetails.getUsername(), request);
        try {
            achievementService.checkAndUpdateAchievements(result.getUserId());
        } catch (Exception ex) {
            log.error("Failed to check achievements after legacy chapter submit, userId={}", result.getUserId(), ex);
        }
        return ResponseEntity.ok(ApiResponse.success(result, "章节阶段测试提交成功"));
    }

    @PostMapping("/chapter-quizzes/submit")
    @Operation(summary = "提交章节阶段测试答案", description = "提交章节阶段测试答案并返回判分结果")
    public ResponseEntity<ApiResponse<ChapterQuizSubmitResultDto>> submitChapterQuizAnswers(
            @Valid @RequestBody ChapterQuizSubmitAnswersRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        ChapterQuizSubmitResultDto result = chapterQuizBankService.submitChapterQuizAnswers(userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success(result, "章节阶段测试提交成功"));
    }

    @GetMapping("/chapter-quizzes/my-weaknesses")
    @Operation(summary = "获取我的章节薄弱项", description = "返回当前学生在指定课程的章节掌握状态")
    public ResponseEntity<ApiResponse<List<StudentChapterMasteryDto>>> getMyChapterWeaknesses(
            @RequestParam String courseId,
            @RequestParam(defaultValue = "true") boolean onlyWeak,
            @RequestParam(defaultValue = "true") boolean includeImproving,
            @AuthenticationPrincipal UserDetails userDetails) {
        List<StudentChapterMasteryDto> result = studentChapterMasteryService.getMyWeaknessesByUsername(
                userDetails.getUsername(),
                courseId,
                !onlyWeak && includeImproving
        );
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/chapter-mastery-checkins/{courseId}/{chapterId}")
    @Operation(summary = "获取章节掌握度自评选项", description = "返回章节知识掌握度自评建议项")
    public ResponseEntity<ApiResponse<ChapterMasteryCheckinOptionDto>> getChapterMasteryCheckinOptions(
            @PathVariable String courseId,
            @PathVariable String chapterId,
            @RequestParam(required = false) String chapterTitle) {
        ChapterMasteryCheckinOptionDto dto = chapterMasteryCheckinService.getCheckinOptions(courseId, chapterId, chapterTitle);
        return ResponseEntity.ok(ApiResponse.success(dto));
    }

    @PostMapping("/chapter-mastery-checkins/submit")
    @Operation(summary = "提交章节掌握度自评", description = "通过知识点掌握程度选择提交章节掌握结果")
    public ResponseEntity<ApiResponse<ChapterMasteryCheckinResultDto>> submitChapterMasteryCheckin(
            @Valid @RequestBody ChapterMasteryCheckinRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        ChapterMasteryCheckinResultDto result = chapterMasteryCheckinService.submitCheckin(userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success(result, "章节掌握度自评提交成功"));
    }

    @GetMapping("/quizzes/{quizId}/attempts")
    @Operation(summary = "获取答题历史", description = "获取用户在某测验的答题历史")
    public ResponseEntity<ApiResponse<List<QuizAttemptDto>>> getUserQuizAttempts(
            @PathVariable String quizId,
            @AuthenticationPrincipal UserDetails userDetails) {
        List<QuizAttemptDto> attempts = quizService.getUserQuizAttempts(userDetails.getUsername(), quizId);
        return ResponseEntity.ok(ApiResponse.success(attempts));
    }

    @GetMapping("/quiz-attempts/{attemptId}")
    @Operation(summary = "获取答题记录详情", description = "获取答题记录详细信息包括每题答案")
    public ResponseEntity<ApiResponse<QuizAttemptDto>> getQuizAttempt(@PathVariable String attemptId) {
        QuizAttemptDto attempt = quizService.getQuizAttempt(attemptId);
        return ResponseEntity.ok(ApiResponse.success(attempt));
    }

    @GetMapping("/wrong-questions")
    @Operation(summary = "获取错题本", description = "获取用户的错题列表")
    public ResponseEntity<ApiResponse<Page<WrongQuestionDto>>> getWrongQuestions(
            @AuthenticationPrincipal UserDetails userDetails,
            Pageable pageable) {
        Page<WrongQuestionDto> wrongQuestions = quizService.getWrongQuestions(userDetails.getUsername(), pageable);
        return ResponseEntity.ok(ApiResponse.success(wrongQuestions));
    }

    @PostMapping("/wrong-questions/{questionId}/notes")
    @Operation(summary = "添加错题笔记", description = "为错题添加学习笔记")
    public ResponseEntity<ApiResponse<WrongQuestionDto>> addNoteToWrongQuestion(
            @PathVariable String questionId,
            @RequestBody String notes,
            @AuthenticationPrincipal UserDetails userDetails) {
        WrongQuestionDto wrongQuestion = quizService.addNoteToWrongQuestion(
                userDetails.getUsername(), questionId, notes);
        return ResponseEntity.ok(ApiResponse.success(wrongQuestion, "笔记添加成功"));
    }
}
