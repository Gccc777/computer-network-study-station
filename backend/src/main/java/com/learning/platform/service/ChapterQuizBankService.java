package com.learning.platform.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learning.platform.dto.ChapterQuizQuestionDto;
import com.learning.platform.dto.ChapterQuizSubmitAnswersRequest;
import com.learning.platform.dto.ChapterQuizSubmitRequest;
import com.learning.platform.dto.ChapterQuizSubmitResultDto;
import com.learning.platform.dto.QuizAttemptDto;
import com.learning.platform.dto.StudentChapterMasteryDto;
import com.learning.platform.entity.Achievement;
import com.learning.platform.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 章节阶段测试题库服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ChapterQuizBankService {

    private final ObjectMapper objectMapper;
    private final QuizService quizService;
    private final StudentChapterMasteryService studentChapterMasteryService;
    private final AchievementService achievementService;

    private Map<String, Map<String, List<ChapterQuizQuestionDto>>> quizBank = new HashMap<>();

    @PostConstruct
    public void init() {
        try {
            ClassPathResource resource = new ClassPathResource("chapter-quiz-bank.json");
            try (InputStream in = resource.getInputStream()) {
                TypeReference<Map<String, Map<String, List<Map<String, Object>>>>> typeRef =
                        new TypeReference<>() {};
                Map<String, Map<String, List<Map<String, Object>>>> rawBank = objectMapper.readValue(in, typeRef);

                Map<String, Map<String, List<ChapterQuizQuestionDto>>> loaded = new HashMap<>();
                for (Map.Entry<String, Map<String, List<Map<String, Object>>>> courseEntry : rawBank.entrySet()) {
                    String courseId = courseEntry.getKey();
                    Map<String, List<ChapterQuizQuestionDto>> chapterMap = new HashMap<>();

                    for (Map.Entry<String, List<Map<String, Object>>> chapterEntry : courseEntry.getValue().entrySet()) {
                        String chapterId = chapterEntry.getKey();
                        List<ChapterQuizQuestionDto> questions = new ArrayList<>();

                        List<Map<String, Object>> rawQuestions = chapterEntry.getValue();
                        for (int i = 0; i < rawQuestions.size(); i++) {
                            Map<String, Object> rawQuestion = rawQuestions.get(i);
                            Map<String, String> options = objectMapper.convertValue(
                                    rawQuestion.getOrDefault("options", Collections.emptyMap()),
                                    new TypeReference<Map<String, String>>() {});

                            questions.add(ChapterQuizQuestionDto.builder()
                                    .id(courseId + ":" + chapterId + ":" + i)
                                    .type((String) rawQuestion.get("type"))
                                    .year((String) rawQuestion.get("year"))
                                    .question((String) rawQuestion.get("question"))
                                    .options(options)
                                    .answer((String) rawQuestion.get("answer"))
                                    .analysis((String) rawQuestion.get("analysis"))
                                    .build());
                        }

                        chapterMap.put(chapterId, questions);
                    }

                    loaded.put(courseId, chapterMap);
                }

                quizBank = loaded;
                log.info("Loaded chapter quiz bank for {} courses", quizBank.size());
            }
        } catch (Exception e) {
            log.error("Failed to load chapter quiz bank", e);
            quizBank = new HashMap<>();
        }
    }

    public List<ChapterQuizQuestionDto> getChapterQuizQuestions(String courseId, String chapterId) {
        Map<String, List<ChapterQuizQuestionDto>> chapters = quizBank.getOrDefault(courseId, Collections.emptyMap());
        List<ChapterQuizQuestionDto> questions = chapters.getOrDefault(chapterId, Collections.emptyList());

        if (questions.isEmpty()) {
            return Collections.emptyList();
        }

        return new ArrayList<>(questions);
    }

    public ChapterQuizSubmitResultDto submitChapterQuizAnswers(String username, ChapterQuizSubmitAnswersRequest request) {
        List<ChapterQuizQuestionDto> questions = getChapterQuizQuestions(request.getCourseId(), request.getChapterId());
        if (questions.isEmpty()) {
            throw new BusinessException("该章节暂无阶段测试题目");
        }

        Map<String, String> answerMap = new HashMap<>();
        if (request.getAnswers() != null) {
            for (ChapterQuizSubmitAnswersRequest.AnswerItem item : request.getAnswers()) {
                if (item != null && item.getQuestionId() != null) {
                    answerMap.put(item.getQuestionId(), item.getAnswer());
                }
            }
        }

        int correctCount = 0;
        List<ChapterQuizSubmitResultDto.QuestionResult> results = new ArrayList<>();

        for (ChapterQuizQuestionDto question : questions) {
            String userAnswer = answerMap.get(question.getId());
            boolean isCorrect = normalize(userAnswer).equals(normalize(question.getAnswer()));
            if (isCorrect) {
                correctCount++;
            }

            results.add(ChapterQuizSubmitResultDto.QuestionResult.builder()
                    .questionId(question.getId())
                    .userAnswer(userAnswer)
                    .correctAnswer(question.getAnswer())
                    .correct(isCorrect)
                    .build());
        }

        int total = questions.size();
        int score = total > 0 ? Math.round((correctCount * 100.0f) / total) : 0;

        QuizAttemptDto attempt = quizService.submitChapterQuiz(
                username,
                ChapterQuizSubmitRequest.builder()
                        .courseId(request.getCourseId())
                        .chapterId(request.getChapterId())
                        .chapterTitle(request.getChapterTitle())
                        .totalQuestions(total)
                        .correctCount(correctCount)
                        .score(score)
                        .timeSpent(request.getTimeSpent())
                        .build()
        );

                StudentChapterMasteryDto mastery = studentChapterMasteryService.getByUserAndChapter(
                    attempt.getUserId(),
                    request.getCourseId(),
                    request.getChapterId()
                );

        List<Achievement> newlyUnlocked;
        try {
            newlyUnlocked = achievementService.checkAndUpdateAchievements(attempt.getUserId());
        } catch (Exception ex) {
            log.error("Failed to check achievements after chapter quiz submit, userId={}", attempt.getUserId(), ex);
            newlyUnlocked = Collections.emptyList();
        }

        return ChapterQuizSubmitResultDto.builder()
                .totalQuestions(total)
                .correctCount(correctCount)
                .score(score)
                .attemptId(attempt.getId())
                    .masteryStatus(mastery != null ? mastery.getMasteryStatus() : null)
                    .weak(mastery != null ? mastery.getWeak() : score < StudentChapterMasteryService.PASS_THRESHOLD)
                    .consecutivePassCount(mastery != null ? mastery.getConsecutivePassCount() : 0)
                    .attemptCount(mastery != null ? mastery.getAttemptCount() : 1)
                    .unlockedBadges(toUnlockedBadgesSafe(newlyUnlocked, attempt.getUserId()))
                .questionResults(results)
                .build();
    }

    private List<com.learning.platform.dto.UnlockedBadgeDto> toUnlockedBadgesSafe(List<Achievement> achievements, String userId) {
        try {
            return achievementService.toUnlockedBadgeDtos(achievements);
        } catch (Exception ex) {
            log.error("Failed to convert unlocked badges dto, userId={}", userId, ex);
            return Collections.emptyList();
        }
    }

    private String normalize(String answer) {
        return answer == null ? "" : answer.trim();
    }
}
