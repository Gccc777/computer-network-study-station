package com.learning.platform.service;

import com.learning.platform.dto.*;
import com.learning.platform.entity.*;
import com.learning.platform.enums.QuestionType;
import com.learning.platform.exception.BusinessException;
import com.learning.platform.repository.*;
import net.jqwik.api.*;
import net.jqwik.api.lifecycle.BeforeProperty;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 测验完整流程属性测试
 * Feature: network-security-learning-platform, Property 8: 测验完整流程
 * 验证: 需求 3.2, 3.3
 * 
 * 需求 3.2: WHEN 学生完成章节学习 THEN THE Platform SHALL 提供相应的随堂测验
 * 需求 3.3: WHEN 学生提交测验答案 THEN THE Platform SHALL 自动批改并显示正确答案
 */
class QuizCompleteWorkflowPropertyTest {

    private QuizRepository quizRepository;
    private QuestionRepository questionRepository;
    private QuizAttemptRepository quizAttemptRepository;
    private WrongQuestionRepository wrongQuestionRepository;
    private ChapterRepository chapterRepository;
    private QuizService quizService;

    @BeforeProperty
    void setUp() {
        quizRepository = Mockito.mock(QuizRepository.class);
        questionRepository = Mockito.mock(QuestionRepository.class);
        quizAttemptRepository = Mockito.mock(QuizAttemptRepository.class);
        wrongQuestionRepository = Mockito.mock(WrongQuestionRepository.class);
        chapterRepository = Mockito.mock(ChapterRepository.class);

        quizService = new QuizService(
                quizRepository,
                questionRepository,
                quizAttemptRepository,
                wrongQuestionRepository,
                chapterRepository
        );
    }

    /**
     * 属性 8: 测验完整流程
     * 对于任何章节学习完成后，系统应该提供测验并能自动批改答案显示正确结果
     * 
     * Feature: network-security-learning-platform, Property 8: 测验完整流程
     * **验证: 需求 3.2, 3.3**
     * 
     * 测试策略:
     * 1. 生成包含各种题型的测验
     * 2. 生成用户答案(包括正确和错误答案)
     * 3. 验证自动批改的正确性
     * 4. 验证正确答案的显示
     */
    @Property(tries = 100)
    void quizCompleteWorkflow(
            @ForAll("validUserIds") String userId,
            @ForAll("quizzesWithQuestions") Quiz quiz,
            @ForAll("answerStrategies") AnswerStrategy answerStrategy
    ) {
        // Skip if quiz has no questions
        if (quiz.getQuestions() == null || quiz.getQuestions().isEmpty()) {
            return;
        }

        // Generate user answers based on strategy
        List<SubmitQuizRequest.AnswerItem> userAnswers = generateUserAnswers(quiz, answerStrategy);

        // Mock repository behaviors
        when(quizRepository.findByIdWithQuestions(quiz.getId())).thenReturn(Optional.of(quiz));
        when(quizAttemptRepository.countByUserIdAndQuizId(userId, quiz.getId())).thenReturn(0L);
        when(quizAttemptRepository.save(any(QuizAttempt.class))).thenAnswer(invocation -> {
            QuizAttempt attempt = invocation.getArgument(0);
            attempt.setId("attempt-" + UUID.randomUUID().toString().substring(0, 8));
            return attempt;
        });
        when(wrongQuestionRepository.findByUserIdAndQuestionId(anyString(), anyString()))
                .thenReturn(Optional.empty());
        when(wrongQuestionRepository.save(any(WrongQuestion.class))).thenAnswer(invocation -> {
            WrongQuestion wq = invocation.getArgument(0);
            wq.setId("wq-" + UUID.randomUUID().toString().substring(0, 8));
            return wq;
        });

        // Create submit request
        SubmitQuizRequest request = SubmitQuizRequest.builder()
                .quizId(quiz.getId())
                .answers(userAnswers)
                .timeSpent(300)
                .build();

        // ===== 验证需求 3.2 & 3.3: 提交测验答案并自动批改 =====
        QuizAttemptDto result = quizService.submitQuiz(userId, request);

        // 1. 验证答题记录创建成功
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getUserId()).isEqualTo(userId);
        assertThat(result.getQuizId()).isEqualTo(quiz.getId());

        // 2. 验证自动批改结果
        assertThat(result.getScore()).isNotNull();
        assertThat(result.getScore()).isGreaterThanOrEqualTo(0);
        assertThat(result.getScore()).isLessThanOrEqualTo(result.getTotalScore());

        // 3. 验证每道题的批改结果
        assertThat(result.getAnswers()).isNotNull();
        assertThat(result.getAnswers()).hasSameSizeAs(userAnswers);

        // 4. 验证批改逻辑的正确性
        int expectedScore = 0;
        int expectedCorrectCount = 0;
        Map<String, Question> questionMap = quiz.getQuestions().stream()
                .collect(Collectors.toMap(Question::getId, q -> q));

        for (QuestionAnswerDto answerDto : result.getAnswers()) {
            Question question = questionMap.get(answerDto.getQuestionId());
            assertThat(question).isNotNull();

            // 找到对应的用户答案
            String userAnswer = userAnswers.stream()
                    .filter(a -> a.getQuestionId().equals(answerDto.getQuestionId()))
                    .map(SubmitQuizRequest.AnswerItem::getAnswer)
                    .findFirst()
                    .orElse(null);

            // 验证批改结果与预期一致
            boolean expectedCorrect = isAnswerCorrect(question, userAnswer);
            assertThat(answerDto.getCorrect())
                    .as("题目 %s 的批改结果应该正确", question.getId())
                    .isEqualTo(expectedCorrect);

            if (expectedCorrect) {
                expectedScore += question.getScore();
                expectedCorrectCount++;
            }

            // 5. 验证正确答案显示(需求 3.3)
            if (quiz.getShowAnswers()) {
                assertThat(answerDto.getCorrectAnswer())
                        .as("应该显示正确答案")
                        .isEqualTo(question.getCorrectAnswer());
                assertThat(answerDto.getExplanation())
                        .as("应该显示答案解析")
                        .isEqualTo(question.getExplanation());
            }
        }

        // 6. 验证总分计算正确
        assertThat(result.getScore())
                .as("总分应该等于所有正确题目的分数之和")
                .isEqualTo(expectedScore);

        // 7. 验证正确题目数量
        assertThat(result.getCorrectCount())
                .as("正确题目数量应该正确")
                .isEqualTo(expectedCorrectCount);

        // 8. 验证是否通过
        boolean expectedPassed = expectedScore >= quiz.getPassingScore();
        assertThat(result.getPassed())
                .as("通过状态应该正确")
                .isEqualTo(expectedPassed);

        // Reset mocks for next iteration
        Mockito.reset(quizRepository, quizAttemptRepository, wrongQuestionRepository);
    }

    /**
     * 验证答案是否正确(与QuizService中的gradeAnswer逻辑一致)
     */
    private boolean isAnswerCorrect(Question question, String userAnswer) {
        if (userAnswer == null || userAnswer.isBlank()) {
            return false;
        }

        String correctAnswer = question.getCorrectAnswer();
        QuestionType type = question.getQuestionType();

        switch (type) {
            case SINGLE_CHOICE:
            case TRUE_FALSE:
                return correctAnswer.equalsIgnoreCase(userAnswer.trim());

            case MULTIPLE_CHOICE:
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
                String[] acceptableAnswers = correctAnswer.split("\\|");
                for (String acceptable : acceptableAnswers) {
                    if (acceptable.trim().equalsIgnoreCase(userAnswer.trim())) {
                        return true;
                    }
                }
                return false;

            case SHORT_ANSWER:
                String normalizedCorrect = correctAnswer.toLowerCase().replaceAll("\\s+", " ");
                String normalizedUser = userAnswer.toLowerCase().replaceAll("\\s+", " ");
                return normalizedUser.contains(normalizedCorrect) ||
                       normalizedCorrect.contains(normalizedUser);

            default:
                return false;
        }
    }

    /**
     * 根据策略生成用户答案
     */
    private List<SubmitQuizRequest.AnswerItem> generateUserAnswers(Quiz quiz, AnswerStrategy strategy) {
        List<SubmitQuizRequest.AnswerItem> answers = new ArrayList<>();
        Random random = new Random();

        for (Question question : quiz.getQuestions()) {
            String answer;
            switch (strategy) {
                case ALL_CORRECT:
                    answer = question.getCorrectAnswer();
                    break;
                case ALL_WRONG:
                    answer = generateWrongAnswer(question);
                    break;
                case RANDOM:
                default:
                    answer = random.nextBoolean() ? 
                            question.getCorrectAnswer() : generateWrongAnswer(question);
                    break;
            }

            answers.add(SubmitQuizRequest.AnswerItem.builder()
                    .questionId(question.getId())
                    .answer(answer)
                    .timeSpent(random.nextInt(60) + 10)
                    .build());
        }

        return answers;
    }

    /**
     * 生成错误答案
     */
    private String generateWrongAnswer(Question question) {
        QuestionType type = question.getQuestionType();
        String correctAnswer = question.getCorrectAnswer();

        switch (type) {
            case SINGLE_CHOICE:
                // 返回一个不同的选项
                List<String> options = Arrays.asList("A", "B", "C", "D");
                return options.stream()
                        .filter(o -> !o.equalsIgnoreCase(correctAnswer))
                        .findFirst()
                        .orElse("X");

            case MULTIPLE_CHOICE:
                // 返回部分正确或完全错误的答案
                return "A";

            case TRUE_FALSE:
                return correctAnswer.equalsIgnoreCase("true") ? "false" : "true";

            case FILL_BLANK:
                return "错误答案";

            case SHORT_ANSWER:
                return "这是一个完全不相关的答案";

            default:
                return "wrong";
        }
    }

    /**
     * 答案策略枚举
     */
    enum AnswerStrategy {
        ALL_CORRECT,    // 全部正确
        ALL_WRONG,      // 全部错误
        RANDOM          // 随机
    }

    /**
     * Generator for valid user IDs
     */
    @Provide
    Arbitrary<String> validUserIds() {
        return Arbitraries.strings()
                .withCharRange('a', 'z')
                .ofMinLength(5)
                .ofMaxLength(10)
                .map(s -> "user-" + s);
    }

    /**
     * Generator for answer strategies
     */
    @Provide
    Arbitrary<AnswerStrategy> answerStrategies() {
        return Arbitraries.of(AnswerStrategy.values());
    }

    /**
     * Generator for quizzes with questions
     */
    @Provide
    Arbitrary<Quiz> quizzesWithQuestions() {
        return Combinators.combine(
                validQuizIds(),
                validQuizTitles(),
                Arbitraries.integers().between(60, 100),  // passingScore
                Arbitraries.of(true, false),              // showAnswers
                Arbitraries.integers().between(2, 6)      // questionCount
        ).flatAs((quizId, title, passingScore, showAnswers, questionCount) -> {
            return generateQuestions(questionCount).map(questions -> {
                Quiz quiz = Quiz.builder()
                        .id(quizId)
                        .title(title)
                        .description("测试测验描述")
                        .chapterId("chapter-001")
                        .passingScore(passingScore)
                        .totalScore(questions.stream().mapToInt(Question::getScore).sum())
                        .allowRetry(true)
                        .showAnswers(showAnswers)
                        .enabled(true)
                        .questions(questions)
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build();

                // Set quiz reference for all questions
                questions.forEach(q -> q.setQuiz(quiz));

                return quiz;
            });
        });
    }

    /**
     * Generator for quiz IDs
     */
    @Provide
    Arbitrary<String> validQuizIds() {
        return Arbitraries.strings()
                .withCharRange('a', 'z')
                .ofMinLength(5)
                .ofMaxLength(10)
                .map(s -> "quiz-" + s);
    }

    /**
     * Generator for quiz titles
     */
    @Provide
    Arbitrary<String> validQuizTitles() {
        return Arbitraries.of(
                "TCP/IP协议测验",
                "网络安全基础测验",
                "加密算法测验",
                "防火墙配置测验",
                "入侵检测测验",
                "网络层协议测验",
                "传输层协议测验",
                "应用层协议测验"
        );
    }

    /**
     * Generate a list of questions
     */
    private Arbitrary<List<Question>> generateQuestions(int count) {
        List<Arbitrary<Question>> questionArbitraries = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            final int index = i;
            questionArbitraries.add(generateQuestion(index));
        }

        return Combinators.combine(questionArbitraries).as(ArrayList::new);
    }

    /**
     * Generate a single question
     */
    private Arbitrary<Question> generateQuestion(int index) {
        return Arbitraries.of(QuestionType.values()).flatMap(questionType -> {
            return Combinators.combine(
                    questionTexts(),
                    Arbitraries.integers().between(5, 20)  // score
            ).as((questionText, score) -> {
                Question.QuestionBuilder builder = Question.builder()
                        .id("question-" + index + "-" + UUID.randomUUID().toString().substring(0, 8))
                        .questionType(questionType)
                        .questionText(questionText)
                        .score(score)
                        .orderIndex(index)
                        .difficultyLevel(3);

                // Set options and correct answer based on question type
                populateQuestionByType(builder, questionType, index);

                return builder.build();
            });
        });
    }

    /**
     * Populate question fields based on question type
     */
    private void populateQuestionByType(Question.QuestionBuilder builder, QuestionType type, int index) {
        switch (type) {
            case SINGLE_CHOICE:
                builder.options("[{\"key\":\"A\",\"value\":\"选项A\"},{\"key\":\"B\",\"value\":\"选项B\"},{\"key\":\"C\",\"value\":\"选项C\"},{\"key\":\"D\",\"value\":\"选项D\"}]")
                       .correctAnswer(Arrays.asList("A", "B", "C", "D").get(index % 4))
                       .explanation("正确答案解析：这是单选题的解析");
                break;

            case MULTIPLE_CHOICE:
                builder.options("[{\"key\":\"A\",\"value\":\"选项A\"},{\"key\":\"B\",\"value\":\"选项B\"},{\"key\":\"C\",\"value\":\"选项C\"},{\"key\":\"D\",\"value\":\"选项D\"}]")
                       .correctAnswer("A,B")
                       .explanation("正确答案解析：这是多选题的解析");
                break;

            case TRUE_FALSE:
                builder.options("[{\"key\":\"true\",\"value\":\"正确\"},{\"key\":\"false\",\"value\":\"错误\"}]")
                       .correctAnswer(index % 2 == 0 ? "true" : "false")
                       .explanation("正确答案解析：这是判断题的解析");
                break;

            case FILL_BLANK:
                builder.options(null)
                       .correctAnswer("TCP|传输控制协议")
                       .explanation("正确答案解析：TCP是传输控制协议的缩写");
                break;

            case SHORT_ANSWER:
                builder.options(null)
                       .correctAnswer("网络安全是保护网络系统免受攻击")
                       .explanation("正确答案解析：这是简答题的参考答案");
                break;
        }
    }

    /**
     * Generator for question texts
     */
    @Provide
    Arbitrary<String> questionTexts() {
        return Arbitraries.of(
                "TCP协议的全称是什么？",
                "以下哪个是网络层协议？",
                "HTTP协议默认使用的端口号是？",
                "SSL/TLS协议用于什么目的？",
                "防火墙的主要功能是什么？",
                "以下哪些是对称加密算法？",
                "DNS协议使用的传输层协议是？",
                "IP地址分为几类？",
                "子网掩码的作用是什么？",
                "ARP协议的功能是什么？"
        );
    }
}
