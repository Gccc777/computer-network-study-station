package com.learning.platform.service;

import com.learning.platform.dto.ChapterMasteryCheckinOptionDto;
import com.learning.platform.dto.ChapterMasteryCheckinRequest;
import com.learning.platform.dto.ChapterMasteryCheckinResultDto;
import com.learning.platform.dto.ChapterQuizSubmitRequest;
import com.learning.platform.dto.QuizAttemptDto;
import com.learning.platform.dto.StudentChapterMasteryDto;
import com.learning.platform.entity.Achievement;
import com.learning.platform.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChapterMasteryCheckinService {

    private final QuizService quizService;
    private final StudentChapterMasteryService masteryService;
    private final AchievementService achievementService;

    public ChapterMasteryCheckinOptionDto getCheckinOptions(String courseId, String chapterId, String chapterTitle) {
        String safeTitle = chapterTitle != null && !chapterTitle.isBlank() ? chapterTitle : chapterId;
        List<String> defaults = Arrays.asList(
                safeTitle + " 核心概念理解",
                safeTitle + " 关键机制与流程",
                safeTitle + " 典型题型应用"
        );

        return ChapterMasteryCheckinOptionDto.builder()
                .courseId(courseId)
                .chapterId(chapterId)
                .chapterTitle(safeTitle)
                .knowledgePoints(defaults)
                .build();
    }

    public ChapterMasteryCheckinResultDto submitCheckin(String username, ChapterMasteryCheckinRequest request) {
        if (request.getAssessments() == null || request.getAssessments().isEmpty()) {
            throw new BusinessException("请至少填写一个知识点掌握程度");
        }

        int total = request.getAssessments().size();
        double sum = 0;
        int highLevelCount = 0;

        for (ChapterMasteryCheckinRequest.KnowledgeSelfAssessmentItem item : request.getAssessments()) {
            int level = item.getMasteryLevel() == null ? 1 : item.getMasteryLevel();
            level = Math.max(1, Math.min(4, level));
            sum += level;
            if (level >= 3) {
                highLevelCount++;
            }
        }

        double avgLevel = sum / total;
        int score = (int) Math.round((avgLevel - 1.0) / 3.0 * 100.0);
        score = Math.max(0, Math.min(100, score));

        QuizAttemptDto attempt = quizService.submitChapterQuiz(
                username,
                ChapterQuizSubmitRequest.builder()
                        .courseId(request.getCourseId())
                        .chapterId(request.getChapterId())
                        .chapterTitle(request.getChapterTitle())
                        .totalQuestions(total)
                        .correctCount(highLevelCount)
                        .score(score)
                        .timeSpent(request.getTimeSpent())
                        .build()
        );

        StudentChapterMasteryDto mastery = masteryService.getByUserAndChapter(
                attempt.getUserId(),
                request.getCourseId(),
                request.getChapterId()
        );

        List<Achievement> newlyUnlocked;
        try {
            newlyUnlocked = achievementService.checkAndUpdateAchievements(attempt.getUserId());
        } catch (Exception ex) {
            log.error("Failed to check achievements after mastery checkin, userId={}", attempt.getUserId(), ex);
            newlyUnlocked = Collections.emptyList();
        }

        return ChapterMasteryCheckinResultDto.builder()
                .score(score)
                .averageLevel(avgLevel)
                .attemptId(attempt.getId())
                .masteryStatus(mastery != null ? mastery.getMasteryStatus() : null)
                .weak(mastery != null ? mastery.getWeak() : score < StudentChapterMasteryService.PASS_THRESHOLD)
                .consecutivePassCount(mastery != null ? mastery.getConsecutivePassCount() : 0)
                .attemptCount(mastery != null ? mastery.getAttemptCount() : 1)
                .unlockedBadges(toUnlockedBadgesSafe(newlyUnlocked, attempt.getUserId()))
                .suggestions(buildSuggestions(score, avgLevel))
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

    private List<String> buildSuggestions(int score, double avgLevel) {
        List<String> suggestions = new ArrayList<>();
        if (score < StudentChapterMasteryService.PASS_THRESHOLD) {
            suggestions.add("建议先回看本章教材并完成一次章节总结");
            suggestions.add("优先复习你评为1-2级的知识点");
            suggestions.add("24小时后进行一次重测，观察掌握变化");
            return suggestions;
        }

        if (avgLevel < 3.5) {
            suggestions.add("你已达标，建议通过1-2道综合题巩固关键知识点");
            suggestions.add("若下次仍保持达标，可判定为稳定掌握");
            return suggestions;
        }

        suggestions.add("当前掌握度较好，建议进入下一章节学习");
        return suggestions;
    }
}
