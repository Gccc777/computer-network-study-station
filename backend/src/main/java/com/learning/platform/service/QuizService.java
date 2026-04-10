package com.learning.platform.service;

import com.learning.platform.dto.*;
import com.learning.platform.entity.*;
import com.learning.platform.enums.QuestionType;
import com.learning.platform.enums.ActivityType;
import com.learning.platform.exception.BusinessException;
import com.learning.platform.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 测验服务类 (Quiz Service)
 * 
 * 该服务类提供在线测验的核心业务逻辑，包括测验创建、题目管理、
 * 答题提交、自动批改、错题本管理等功能。
 * 
 * This service class provides core business logic for online quizzes,
 * including quiz creation, question management, answer submission,
 * automatic grading, and wrong question book management.
 * 
 * 主要功能 (Main Features):
 * - 测验CRUD操作 (Quiz CRUD operations)
 * - 题目管理 (Question management)
 * - 自动批改系统 (Automatic grading system)
 * - 错题本功能 (Wrong question book feature)
 * - 答题历史记录 (Answer history tracking)
 * 
 * 支持的题型 (Supported Question Types):
 * - 单选题 (Single choice)
 * - 多选题 (Multiple choice)
 * - 判断题 (True/False)
 * - 填空题 (Fill in the blank)
 * - 简答题 (Short answer)
 * 
 * 验证: 需求 3.1 - 在线测验系统
 * Validation: Requirement 3.1 - Online Quiz System
 * 
 * @author Learning Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class QuizService {

    // ==================== 依赖注入 (Dependency Injection) ====================
    
    /** 测验数据仓库 (Quiz repository) */
    private final QuizRepository quizRepository;
    
    /** 题目数据仓库 (Question repository) */
    private final QuestionRepository questionRepository;
    
    /** 答题记录数据仓库 (Quiz attempt repository) */
    private final QuizAttemptRepository quizAttemptRepository;
    
    /** 错题数据仓库 (Wrong question repository) */
    private final WrongQuestionRepository wrongQuestionRepository;
    
    /** 章节数据仓库 (Chapter repository) */
    private final ChapterRepository chapterRepository;

    /** 用户数据仓库 (User repository) */
    private final UserRepository userRepository;

    /** 学习行为服务 (Learning behavior service) */
    private final LearningBehaviorService learningBehaviorService;


    /** 学生章节掌握状态服务 */
    private final StudentChapterMasteryService studentChapterMasteryService;

    // ==================== 测验管理 (Quiz Management) ====================

    /**
     * 创建测验 (Create Quiz)
     * 
     * 为指定章节创建新的测验，设置测验的基本属性。
     * Creates a new quiz for specified chapter with basic properties.
     * 
     * 默认设置 (Default Settings):
     * - 及格分数: 60分 (Passing score: 60)
     * - 允许重试: 是 (Allow retry: yes)
     * - 显示答案: 是 (Show answers: yes)
     * - 启用状态: 是 (Enabled: yes)
     * 
     * @param chapterId 章节ID (Chapter ID)
     * @param request 创建测验请求 (Create quiz request)
     * @return 创建的测验DTO (Created quiz DTO)
     * @throws BusinessException 当章节不存在时 (When chapter not found)
     */
    @Transactional
    public QuizDto createQuiz(String chapterId, CreateQuizRequest request) {
        // 验证章节存在 (Validate chapter exists)
        if (!chapterRepository.existsById(chapterId)) {
            throw new BusinessException("章节不存在: " + chapterId);
        }

        // 构建测验实体 (Build quiz entity)
        Quiz quiz = Quiz.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .chapterId(chapterId)
                .timeLimit(request.getTimeLimit())
                .passingScore(request.getPassingScore() != null ? request.getPassingScore() : 60)
                .allowRetry(request.getAllowRetry() != null ? request.getAllowRetry() : true)
                .maxAttempts(request.getMaxAttempts())
                .showAnswers(request.getShowAnswers() != null ? request.getShowAnswers() : true)
                .enabled(true)
                .build();

        Quiz savedQuiz = quizRepository.save(quiz);
        log.info("Created quiz: {} for chapter: {}", savedQuiz.getId(), chapterId);
        return convertToQuizDto(savedQuiz, false);
    }

    /**
     * 获取测验详情(包含题目) (Get Quiz with Questions)
     * 
     * 获取测验的完整信息，包括所有题目。可选择是否显示答案。
     * Gets complete quiz information including all questions. Can choose to show answers.
     * 
     * @param quizId 测验ID (Quiz ID)
     * @param showAnswers 是否显示答案 (Whether to show answers)
     * @return 测验DTO (Quiz DTO)
     * @throws BusinessException 当测验不存在时 (When quiz not found)
     */
    @Transactional(readOnly = true)
    public QuizDto getQuizWithQuestions(String quizId, boolean showAnswers) {
        Quiz quiz = quizRepository.findByIdWithQuestions(quizId)
                .orElseThrow(() -> new BusinessException("测验不存在: " + quizId));
        return convertToQuizDto(quiz, showAnswers);
    }

    /**
     * 获取章节的测验列表 (Get Quizzes by Chapter)
     * 
     * 获取指定章节下所有已启用的测验。
     * Gets all enabled quizzes under specified chapter.
     * 
     * @param chapterId 章节ID (Chapter ID)
     * @return 测验列表 (List of quizzes)
     */
    @Transactional(readOnly = true)
    public List<QuizDto> getQuizzesByChapter(String chapterId) {
        List<Quiz> quizzes = quizRepository.findByChapterIdAndEnabledTrue(chapterId);
        return quizzes.stream().map(q -> convertToQuizDto(q, false)).collect(Collectors.toList());
    }

    /**
     * 添加题目到测验 (Add Question to Quiz)
     * 
     * 向指定测验添加新题目，自动计算排序索引和更新测验总分。
     * Adds new question to specified quiz, auto-calculates order index and updates quiz total score.
     * 
     * @param quizId 测验ID (Quiz ID)
     * @param request 创建题目请求 (Create question request)
     * @return 创建的题目DTO (Created question DTO)
     * @throws BusinessException 当测验不存在时 (When quiz not found)
     */
    @Transactional
    public QuestionDto addQuestion(String quizId, CreateQuestionRequest request) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new BusinessException("测验不存在: " + quizId));

        // 计算排序索引 (Calculate order index)
        Integer maxOrderIndex = questionRepository.findMaxOrderIndexByQuizId(quizId);
        int orderIndex = request.getOrderIndex() != null ? request.getOrderIndex() : 
                (maxOrderIndex != null ? maxOrderIndex + 1 : 0);

        // 构建题目实体 (Build question entity)
        Question question = Question.builder()
                .quiz(quiz)
                .questionType(request.getQuestionType())
                .questionText(request.getQuestionText())
                .options(request.getOptions())
                .correctAnswer(request.getCorrectAnswer())
                .explanation(request.getExplanation())
                .score(request.getScore() != null ? request.getScore() : 10)
                .orderIndex(orderIndex)
                .knowledgeNodeId(request.getKnowledgeNodeId())
                .difficultyLevel(request.getDifficultyLevel() != null ? request.getDifficultyLevel() : 3)
                .build();

        Question savedQuestion = questionRepository.save(question);
        
        // 更新测验总分 (Update quiz total score)
        updateQuizTotalScore(quizId);
        
        log.info("Added question: {} to quiz: {}", savedQuestion.getId(), quizId);
        return convertToQuestionDto(savedQuestion, true);
    }

    // ==================== 答题与批改 (Answer Submission and Grading) ====================

    /**
     * 提交测验答案并自动批改 (Submit Quiz and Auto-Grade)
     * 
     * 学生提交测验答案，系统自动批改并记录成绩。
     * 同时处理错题本的更新。
     * 
     * Student submits quiz answers, system auto-grades and records score.
     * Also handles wrong question book updates.
     * 
     * 业务规则 (Business Rules):
     * - 检查是否允许重试 (Check if retry is allowed)
     * - 检查最大尝试次数 (Check max attempts)
     * - 自动批改各类题型 (Auto-grade all question types)
     * - 错题自动加入错题本 (Wrong answers auto-added to wrong question book)
     * - 答对的错题标记为已掌握 (Correct answers mark wrong questions as mastered)
     * 
     * 验证: 需求 3.2 - 自动批改系统
     * Validation: Requirement 3.2 - Automatic Grading System
     * 
     * @param userId 用户ID (User ID)
     * @param request 提交测验请求 (Submit quiz request)
     * @return 答题记录DTO (Quiz attempt DTO)
     * @throws BusinessException 当测验不存在、不允许重试或超过最大次数时 (When quiz not found, retry not allowed, or max attempts exceeded)
     */
    @Transactional
    public QuizAttemptDto submitQuiz(String userId, SubmitQuizRequest request) {
        String quizId = request.getQuizId();
        Quiz quiz = quizRepository.findByIdWithQuestions(quizId)
                .orElseThrow(() -> new BusinessException("测验不存在: " + quizId));

        // 检查是否允许重试 (Check if retry is allowed)
        if (!quiz.getAllowRetry()) {
            long attemptCount = quizAttemptRepository.countByUserIdAndQuizId(userId, quizId);
            if (attemptCount > 0) {
                throw new BusinessException("该测验不允许重复答题");
            }
        }

        // 检查最大尝试次数 (Check max attempts)
        if (quiz.getMaxAttempts() != null) {
            long attemptCount = quizAttemptRepository.countByUserIdAndQuizId(userId, quizId);
            if (attemptCount >= quiz.getMaxAttempts()) {
                throw new BusinessException("已达到最大尝试次数: " + quiz.getMaxAttempts());
            }
        }

        // 创建答题记录 (Create quiz attempt record)
        QuizAttempt attempt = QuizAttempt.builder()
                .userId(userId)
                .quizId(quizId)
                .totalScore(quiz.getTotalScore())
                .startedAt(LocalDateTime.now().minusSeconds(request.getTimeSpent() != null ? request.getTimeSpent() : 0))
                .submittedAt(LocalDateTime.now())
                .timeSpent(request.getTimeSpent())
                .attemptNumber((int) quizAttemptRepository.countByUserIdAndQuizId(userId, quizId) + 1)
                .build();

        // 批改答案 (Grade answers)
        Map<String, Question> questionMap = quiz.getQuestions().stream()
                .collect(Collectors.toMap(Question::getId, q -> q));

        int totalScore = 0;
        List<QuestionAnswer> answers = new ArrayList<>();

        // 遍历每个答案进行批改 (Iterate through each answer for grading)
        for (SubmitQuizRequest.AnswerItem answerItem : request.getAnswers()) {
            Question question = questionMap.get(answerItem.getQuestionId());
            if (question == null) continue;

            // 批改单个答案 (Grade single answer)
            boolean isCorrect = gradeAnswer(question, answerItem.getAnswer());
            int earnedScore = isCorrect ? question.getScore() : 0;
            totalScore += earnedScore;

            // 创建答案记录 (Create answer record)
            QuestionAnswer answer = QuestionAnswer.builder()
                    .quizAttempt(attempt)
                    .questionId(question.getId())
                    .userAnswer(answerItem.getAnswer())
                    .correct(isCorrect)
                    .score(earnedScore)
                    .timeSpent(answerItem.getTimeSpent())
                    .build();
            answers.add(answer);

            // 处理错题本 (Handle wrong question book)
            if (!isCorrect) {
                // 答错：加入错题本 (Wrong: add to wrong question book)
                addToWrongQuestions(userId, question, quizId, answerItem.getAnswer());
            } else {
                // 答对：标记错题为已掌握 (Correct: mark wrong question as mastered)
                markWrongQuestionAsMastered(userId, question.getId());
            }
        }

        // 设置答题记录结果 (Set attempt results)
        attempt.setAnswers(answers);
        attempt.setScore(totalScore);
        attempt.setPassed(totalScore >= quiz.getPassingScore());

        QuizAttempt savedAttempt = quizAttemptRepository.save(attempt);
        log.info("User {} submitted quiz {}, score: {}/{}", userId, quizId, totalScore, quiz.getTotalScore());

        return convertToQuizAttemptDto(savedAttempt, quiz);
    }

        /**
         * 提交章节阶段测试结果（本地题库兼容接口）
         */
        @Transactional
        public QuizAttemptDto submitChapterQuiz(String username, ChapterQuizSubmitRequest request) {
        String userId = userRepository.findByUsername(username)
            .map(User::getId)
            .orElseThrow(() -> new BusinessException("用户不存在: " + username));

        int score = request.getScore() != null ? request.getScore() : 0;
        int totalQuestions = request.getTotalQuestions() != null ? request.getTotalQuestions() : 0;
        int correctCount = request.getCorrectCount() != null ? request.getCorrectCount() : 0;
        int safeCorrectCount = Math.min(Math.max(correctCount, 0), totalQuestions);
        int safeScore = Math.min(Math.max(score, 0), 100);
        int safeTimeSpent = request.getTimeSpent() != null ? Math.max(request.getTimeSpent(), 0) : 0;

        String syntheticQuizId = "chapter-quiz:" + request.getCourseId() + ":" + request.getChapterId();
        int nextAttemptNumber = (int) quizAttemptRepository.countByUserIdAndQuizId(userId, syntheticQuizId) + 1;
        LocalDateTime submittedAt = LocalDateTime.now();

        QuizAttempt attempt = QuizAttempt.builder()
            .userId(userId)
            .quizId(syntheticQuizId)
            .score(safeScore)
            .totalScore(100)
            .passed(safeScore >= 60)
            .timeSpent(safeTimeSpent)
            .startedAt(submittedAt.minusSeconds(safeTimeSpent))
            .submittedAt(submittedAt)
            .attemptNumber(nextAttemptNumber)
            .build();

        QuizAttempt savedAttempt = quizAttemptRepository.save(attempt);

        LearningBehavior behavior = LearningBehavior.builder()
            .userId(userId)
            .actionType(ActivityType.SUBMIT_QUIZ)
            .resourceType("QUIZ")
            .resourceId(syntheticQuizId)
            .timestamp(submittedAt)
            .durationSeconds(safeTimeSpent)
            .completionPercentage(100)
            .score((double) safeScore)
            .isSuccess(safeScore >= 60)
            .metadata(String.format(
                "{\"courseId\":\"%s\",\"chapterId\":\"%s\",\"chapterTitle\":\"%s\",\"totalQuestions\":%d,\"correctCount\":%d,\"score\":%d}",
                request.getCourseId(),
                request.getChapterId(),
                request.getChapterTitle() != null ? request.getChapterTitle().replace("\"", "'") : "",
                totalQuestions,
                safeCorrectCount,
                safeScore
            ))
            .deviceType("WEB")
            .build();
        learningBehaviorService.recordBehavior(behavior);

        studentChapterMasteryService.updateMasteryAfterSubmit(
            userId,
            username,
            request.getCourseId(),
            request.getChapterId(),
            request.getChapterTitle(),
            safeScore,
            submittedAt
        );

        return QuizAttemptDto.builder()
            .id(savedAttempt.getId())
            .userId(userId)
            .quizId(syntheticQuizId)
            .quizTitle((request.getChapterTitle() != null ? request.getChapterTitle() : request.getChapterId()) + " 阶段测试")
            .score(safeScore)
            .totalScore(100)
            .passed(safeScore >= 60)
            .timeSpent(safeTimeSpent)
            .startedAt(savedAttempt.getStartedAt())
            .submittedAt(savedAttempt.getSubmittedAt())
            .attemptNumber(savedAttempt.getAttemptNumber())
            .correctCount(safeCorrectCount)
            .totalQuestions(totalQuestions)
            .createdAt(savedAttempt.getCreatedAt())
            .build();
        }

    /**
     * 自动批改答案 (Auto-Grade Answer)
     * 
     * 根据题型自动批改学生答案，支持多种题型的智能判断。
     * Auto-grades student answer based on question type, supports intelligent judgment for multiple types.
     * 
     * 批改规则 (Grading Rules):
     * - 单选题/判断题: 精确匹配，忽略大小写 (Single choice/True-False: exact match, case insensitive)
     * - 多选题: 答案用逗号分隔，顺序无关 (Multiple choice: comma separated, order independent)
     * - 填空题: 支持多个可接受答案，用|分隔 (Fill blank: multiple acceptable answers separated by |)
     * - 简答题: 简单关键词匹配 (Short answer: simple keyword matching)
     * 
     * @param question 题目对象 (Question object)
     * @param userAnswer 用户答案 (User answer)
     * @return 是否正确 (Whether correct)
     */
    private boolean gradeAnswer(Question question, String userAnswer) {
        // 空答案直接判错 (Empty answer is wrong)
        if (userAnswer == null || userAnswer.isBlank()) {
            return false;
        }

        String correctAnswer = question.getCorrectAnswer();
        QuestionType type = question.getQuestionType();

        switch (type) {
            case SINGLE_CHOICE:
            case TRUE_FALSE:
                // 单选题和判断题：精确匹配 (Single choice and True/False: exact match)
                return correctAnswer.equalsIgnoreCase(userAnswer.trim());
            
            case MULTIPLE_CHOICE:
                // 多选题：答案用逗号分隔，顺序无关 (Multiple choice: comma separated, order independent)
                Set<String> correctSet = Arrays.stream(correctAnswer.split(","))
                        .map(String::trim)
                        .map(String::toUpperCase)
                        .collect(Collectors.toSet());
                Set<String> userSet = Arrays.stream(userAnswer.split(","))
                        .map(String::trim)
                        .map(String::toUpperCase)
                        .collect(Collectors.toSet());
                return correctSet.equals(userSet);
            
            case FILL_BLANK:
                // 填空题：多个可接受答案用|分隔 (Fill blank: multiple acceptable answers separated by |)
                String[] acceptableAnswers = correctAnswer.split("\\|");
                for (String acceptable : acceptableAnswers) {
                    if (acceptable.trim().equalsIgnoreCase(userAnswer.trim())) {
                        return true;
                    }
                }
                return false;
            
            case SHORT_ANSWER:
                // 简答题：简单的关键词匹配 (Short answer: simple keyword matching)
                // 注意：实际应用中可能需要AI评分 (Note: may need AI grading in real applications)
                String normalizedCorrect = correctAnswer.toLowerCase().replaceAll("\\s+", " ");
                String normalizedUser = userAnswer.toLowerCase().replaceAll("\\s+", " ");
                return normalizedUser.contains(normalizedCorrect) || 
                       normalizedCorrect.contains(normalizedUser);
            
            default:
                return false;
        }
    }

    // ==================== 错题本管理 (Wrong Question Book Management) ====================

    /**
     * 添加到错题本 (Add to Wrong Question Book)
     * 
     * 将答错的题目添加到用户的错题本中。如果已存在则更新错误次数。
     * Adds wrong answer to user's wrong question book. Updates count if already exists.
     * 
     * 验证: 需求 3.3 - 错题本功能
     * Validation: Requirement 3.3 - Wrong Question Book Feature
     * 
     * @param userId 用户ID (User ID)
     * @param question 题目对象 (Question object)
     * @param quizId 测验ID (Quiz ID)
     * @param wrongAnswer 错误答案 (Wrong answer)
     */
    private void addToWrongQuestions(String userId, Question question, String quizId, String wrongAnswer) {
        Optional<WrongQuestion> existing = wrongQuestionRepository.findByUserIdAndQuestionId(userId, question.getId());
        
        if (existing.isPresent()) {
            // 已存在：更新错误次数和最后错误信息 (Exists: update wrong count and last wrong info)
            WrongQuestion wq = existing.get();
            wq.setWrongCount(wq.getWrongCount() + 1);
            wq.setLastWrongAnswer(wrongAnswer);
            wq.setLastWrongAt(LocalDateTime.now());
            wq.setMastered(false);  // 重置掌握状态 (Reset mastered status)
            wq.setMasteredAt(null);
            wrongQuestionRepository.save(wq);
        } else {
            // 不存在：创建新记录 (Not exists: create new record)
            WrongQuestion wq = WrongQuestion.builder()
                    .userId(userId)
                    .questionId(question.getId())
                    .quizId(quizId)
                    .lastWrongAnswer(wrongAnswer)
                    .wrongCount(1)
                    .mastered(false)
                    .lastWrongAt(LocalDateTime.now())
                    .build();
            wrongQuestionRepository.save(wq);
        }
    }

    /**
     * 标记错题为已掌握 (Mark Wrong Question as Mastered)
     * 
     * 当用户答对之前的错题时，标记该题为已掌握。
     * Marks question as mastered when user answers previously wrong question correctly.
     * 
     * @param userId 用户ID (User ID)
     * @param questionId 题目ID (Question ID)
     */
    private void markWrongQuestionAsMastered(String userId, String questionId) {
        wrongQuestionRepository.findByUserIdAndQuestionId(userId, questionId)
                .ifPresent(wq -> {
                    wq.setMastered(true);
                    wq.setMasteredAt(LocalDateTime.now());
                    wrongQuestionRepository.save(wq);
                });
    }

    /**
     * 获取用户的错题本 (Get User's Wrong Question Book)
     * 
     * 分页获取用户未掌握的错题列表。
     * Gets paginated list of user's unmastered wrong questions.
     * 
     * @param userId 用户ID (User ID)
     * @param pageable 分页参数 (Pagination parameters)
     * @return 分页错题列表 (Paginated wrong question list)
     */
    @Transactional(readOnly = true)
    public Page<WrongQuestionDto> getWrongQuestions(String userId, Pageable pageable) {
        return wrongQuestionRepository.findByUserIdAndMasteredFalse(userId, pageable)
                .map(this::convertToWrongQuestionDto);
    }

    /**
     * 为错题添加笔记 (Add Note to Wrong Question)
     * 
     * 用户可以为错题添加学习笔记，帮助复习。
     * User can add study notes to wrong questions for review.
     * 
     * @param userId 用户ID (User ID)
     * @param questionId 题目ID (Question ID)
     * @param notes 笔记内容 (Note content)
     * @return 更新后的错题DTO (Updated wrong question DTO)
     * @throws BusinessException 当错题记录不存在时 (When wrong question record not found)
     */
    @Transactional
    public WrongQuestionDto addNoteToWrongQuestion(String userId, String questionId, String notes) {
        WrongQuestion wq = wrongQuestionRepository.findByUserIdAndQuestionId(userId, questionId)
                .orElseThrow(() -> new BusinessException("错题记录不存在"));
        wq.setNotes(notes);
        WrongQuestion saved = wrongQuestionRepository.save(wq);
        return convertToWrongQuestionDto(saved);
    }

    // ==================== 答题历史 (Answer History) ====================

    /**
     * 获取答题记录详情 (Get Quiz Attempt Details)
     * 
     * 获取指定答题记录的完整信息，包括每道题的答案和批改结果。
     * Gets complete information of specified quiz attempt, including answers and grading results.
     * 
     * @param attemptId 答题记录ID (Attempt ID)
     * @return 答题记录DTO (Quiz attempt DTO)
     * @throws BusinessException 当答题记录或测验不存在时 (When attempt or quiz not found)
     */
    @Transactional(readOnly = true)
    public QuizAttemptDto getQuizAttempt(String attemptId) {
        QuizAttempt attempt = quizAttemptRepository.findByIdWithAnswers(attemptId)
                .orElseThrow(() -> new BusinessException("答题记录不存在: " + attemptId));
        Quiz quiz = quizRepository.findById(attempt.getQuizId())
                .orElseThrow(() -> new BusinessException("测验不存在"));
        return convertToQuizAttemptDto(attempt, quiz);
    }

    /**
     * 获取用户在某测验的答题历史 (Get User's Quiz Attempt History)
     * 
     * 获取用户在指定测验的所有答题记录，按时间降序排列。
     * Gets all quiz attempts of user for specified quiz, ordered by time descending.
     * 
     * @param userId 用户ID (User ID)
     * @param quizId 测验ID (Quiz ID)
     * @return 答题记录列表 (List of quiz attempts)
     * @throws BusinessException 当测验不存在时 (When quiz not found)
     */
    @Transactional(readOnly = true)
    public List<QuizAttemptDto> getUserQuizAttempts(String userId, String quizId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new BusinessException("测验不存在: " + quizId));
        List<QuizAttempt> attempts = quizAttemptRepository.findByUserIdAndQuizIdOrderByCreatedAtDesc(userId, quizId);
        return attempts.stream().map(a -> convertToQuizAttemptDto(a, quiz)).collect(Collectors.toList());
    }

    // ==================== 辅助方法 (Helper Methods) ====================

    /**
     * 更新测验总分 (Update Quiz Total Score)
     * 
     * 根据测验下所有题目的分数计算并更新测验总分。
     * Calculates and updates quiz total score based on all questions' scores.
     * 
     * @param quizId 测验ID (Quiz ID)
     */
    private void updateQuizTotalScore(String quizId) {
        Integer totalScore = questionRepository.sumScoreByQuizId(quizId);
        Quiz quiz = quizRepository.findById(quizId).orElse(null);
        if (quiz != null && totalScore != null) {
            quiz.setTotalScore(totalScore);
            quizRepository.save(quiz);
        }
    }

    // ==================== 转换方法 (Conversion Methods) ====================

    /**
     * 转换为QuizDto (Convert to QuizDto)
     * 
     * 将测验实体转换为DTO对象。
     * Converts quiz entity to DTO object.
     * 
     * @param quiz 测验实体 (Quiz entity)
     * @param showAnswers 是否显示答案 (Whether to show answers)
     * @return 测验DTO (Quiz DTO)
     */
    private QuizDto convertToQuizDto(Quiz quiz, boolean showAnswers) {
        return QuizDto.builder()
                .id(quiz.getId())
                .title(quiz.getTitle())
                .description(quiz.getDescription())
                .chapterId(quiz.getChapterId())
                .timeLimit(quiz.getTimeLimit())
                .passingScore(quiz.getPassingScore())
                .totalScore(quiz.getTotalScore())
                .allowRetry(quiz.getAllowRetry())
                .maxAttempts(quiz.getMaxAttempts())
                .showAnswers(quiz.getShowAnswers())
                .enabled(quiz.getEnabled())
                .questionCount(quiz.getQuestions() != null ? quiz.getQuestions().size() : 0)
                .questions(quiz.getQuestions() != null ? 
                        quiz.getQuestions().stream()
                                .map(q -> convertToQuestionDto(q, showAnswers))
                                .collect(Collectors.toList()) : null)
                .createdAt(quiz.getCreatedAt())
                .updatedAt(quiz.getUpdatedAt())
                .build();
    }

    /**
     * 转换为QuestionDto (Convert to QuestionDto)
     * 
     * 将题目实体转换为DTO对象。
     * Converts question entity to DTO object.
     * 
     * @param question 题目实体 (Question entity)
     * @param showAnswers 是否显示答案和解析 (Whether to show answers and explanation)
     * @return 题目DTO (Question DTO)
     */
    private QuestionDto convertToQuestionDto(Question question, boolean showAnswers) {
        return QuestionDto.builder()
                .id(question.getId())
                .quizId(question.getQuiz() != null ? question.getQuiz().getId() : null)
                .questionType(question.getQuestionType())
                .questionText(question.getQuestionText())
                .options(question.getOptions())
                .correctAnswer(showAnswers ? question.getCorrectAnswer() : null)
                .explanation(showAnswers ? question.getExplanation() : null)
                .score(question.getScore())
                .orderIndex(question.getOrderIndex())
                .knowledgeNodeId(question.getKnowledgeNodeId())
                .difficultyLevel(question.getDifficultyLevel())
                .createdAt(question.getCreatedAt())
                .updatedAt(question.getUpdatedAt())
                .build();
    }

    /**
     * 转换为QuizAttemptDto (Convert to QuizAttemptDto)
     * 
     * 将答题记录实体转换为DTO对象，包含详细的答题信息。
     * Converts quiz attempt entity to DTO object with detailed answer information.
     * 
     * @param attempt 答题记录实体 (Quiz attempt entity)
     * @param quiz 测验实体 (Quiz entity)
     * @return 答题记录DTO (Quiz attempt DTO)
     */
    private QuizAttemptDto convertToQuizAttemptDto(QuizAttempt attempt, Quiz quiz) {
        // 构建题目映射 (Build question map)
        Map<String, Question> questionMap = quiz.getQuestions() != null ?
                quiz.getQuestions().stream().collect(Collectors.toMap(Question::getId, q -> q)) :
                Collections.emptyMap();

        // 转换答案列表 (Convert answer list)
        List<QuestionAnswerDto> answerDtos = attempt.getAnswers() != null ?
                attempt.getAnswers().stream().map(a -> {
                    Question q = questionMap.get(a.getQuestionId());
                    return QuestionAnswerDto.builder()
                            .id(a.getId())
                            .questionId(a.getQuestionId())
                            .questionText(q != null ? q.getQuestionText() : null)
                            .options(q != null ? q.getOptions() : null)
                            .userAnswer(a.getUserAnswer())
                            .correctAnswer(quiz.getShowAnswers() && q != null ? q.getCorrectAnswer() : null)
                            .explanation(quiz.getShowAnswers() && q != null ? q.getExplanation() : null)
                            .correct(a.getCorrect())
                            .score(a.getScore())
                            .maxScore(q != null ? q.getScore() : 0)
                            .timeSpent(a.getTimeSpent())
                            .createdAt(a.getCreatedAt())
                            .build();
                }).collect(Collectors.toList()) : null;

        // 计算正确题数 (Calculate correct count)
        long correctCount = attempt.getAnswers() != null ?
                attempt.getAnswers().stream().filter(QuestionAnswer::getCorrect).count() : 0;

        return QuizAttemptDto.builder()
                .id(attempt.getId())
                .userId(attempt.getUserId())
                .quizId(attempt.getQuizId())
                .quizTitle(quiz.getTitle())
                .score(attempt.getScore())
                .totalScore(attempt.getTotalScore())
                .passed(attempt.getPassed())
                .timeSpent(attempt.getTimeSpent())
                .startedAt(attempt.getStartedAt())
                .submittedAt(attempt.getSubmittedAt())
                .attemptNumber(attempt.getAttemptNumber())
                .correctCount((int) correctCount)
                .totalQuestions(quiz.getQuestions() != null ? quiz.getQuestions().size() : 0)
                .answers(answerDtos)
                .createdAt(attempt.getCreatedAt())
                .build();
    }

    /**
     * 转换为WrongQuestionDto (Convert to WrongQuestionDto)
     * 
     * 将错题实体转换为DTO对象，包含题目详情和测验信息。
     * Converts wrong question entity to DTO object with question details and quiz info.
     * 
     * @param wq 错题实体 (Wrong question entity)
     * @return 错题DTO (Wrong question DTO)
     */
    private WrongQuestionDto convertToWrongQuestionDto(WrongQuestion wq) {
        // 获取关联的题目和测验 (Get related question and quiz)
        Question question = questionRepository.findById(wq.getQuestionId()).orElse(null);
        Quiz quiz = quizRepository.findById(wq.getQuizId()).orElse(null);

        return WrongQuestionDto.builder()
                .id(wq.getId())
                .userId(wq.getUserId())
                .questionId(wq.getQuestionId())
                .quizId(wq.getQuizId())
                .quizTitle(quiz != null ? quiz.getTitle() : null)
                .questionType(question != null ? question.getQuestionType() : null)
                .questionText(question != null ? question.getQuestionText() : null)
                .options(question != null ? question.getOptions() : null)
                .correctAnswer(question != null ? question.getCorrectAnswer() : null)
                .explanation(question != null ? question.getExplanation() : null)
                .lastWrongAnswer(wq.getLastWrongAnswer())
                .wrongCount(wq.getWrongCount())
                .mastered(wq.getMastered())
                .notes(wq.getNotes())
                .lastWrongAt(wq.getLastWrongAt())
                .masteredAt(wq.getMasteredAt())
                .createdAt(wq.getCreatedAt())
                .build();
    }
}
