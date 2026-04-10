package com.learning.platform.service;

import com.learning.platform.dto.StudentChapterMasteryDto;
import com.learning.platform.entity.StudentChapterMastery;
import com.learning.platform.exception.BusinessException;
import com.learning.platform.repository.StudentChapterMasteryRepository;
import com.learning.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentChapterMasteryService {

    public static final int PASS_THRESHOLD = 60;
    private static final int PASS_STREAK_TO_MASTER = 2;

    private final StudentChapterMasteryRepository masteryRepository;
    private final UserRepository userRepository;

    @Transactional
    public StudentChapterMastery updateMasteryAfterSubmit(
            String userId,
            String username,
            String courseId,
            String chapterId,
            String chapterTitle,
            int score,
            LocalDateTime attemptAt
    ) {
        StudentChapterMastery mastery = masteryRepository
                .findByUserIdAndCourseIdAndChapterId(userId, courseId, chapterId)
                .orElseGet(() -> StudentChapterMastery.builder()
                        .userId(userId)
                        .username(username)
                        .courseId(courseId)
                        .chapterId(chapterId)
                        .chapterTitle(chapterTitle)
                        .latestScore(0)
                        .bestScore(0)
                        .attemptCount(0)
                        .consecutivePassCount(0)
                        .consecutiveFailCount(0)
                        .masteryStatus("WEAK")
                        .isWeak(true)
                        .passThreshold(PASS_THRESHOLD)
                        .build());

        int safeScore = Math.max(0, Math.min(100, score));
        int attempts = mastery.getAttemptCount() != null ? mastery.getAttemptCount() : 0;
        int passCount = mastery.getConsecutivePassCount() != null ? mastery.getConsecutivePassCount() : 0;
        int failCount = mastery.getConsecutiveFailCount() != null ? mastery.getConsecutiveFailCount() : 0;
        int bestScore = mastery.getBestScore() != null ? mastery.getBestScore() : 0;

        mastery.setUsername(username);
        mastery.setChapterTitle(chapterTitle);
        mastery.setLatestScore(safeScore);
        mastery.setBestScore(Math.max(bestScore, safeScore));
        mastery.setAttemptCount(attempts + 1);
        mastery.setLastAttemptAt(attemptAt);

        if (safeScore >= PASS_THRESHOLD) {
            mastery.setConsecutivePassCount(passCount + 1);
            mastery.setConsecutiveFailCount(0);

            if (mastery.getConsecutivePassCount() >= PASS_STREAK_TO_MASTER) {
                mastery.setMasteryStatus("MASTERED");
                mastery.setIsWeak(false);
                mastery.setWeakResolvedAt(attemptAt);
            } else {
                mastery.setMasteryStatus("IMPROVING");
                // 首次通过但尚未连续达标，仍保留在弱项中，提醒继续稳固
                mastery.setIsWeak(true);
            }
        } else {
            mastery.setConsecutivePassCount(0);
            mastery.setConsecutiveFailCount(failCount + 1);
            mastery.setMasteryStatus("WEAK");
            mastery.setIsWeak(true);
            mastery.setWeakResolvedAt(null);
            if (mastery.getFirstWeakAt() == null) {
                mastery.setFirstWeakAt(attemptAt);
            }
        }

        return masteryRepository.save(mastery);
    }

    @Transactional(readOnly = true)
    public List<StudentChapterMasteryDto> getMyWeaknesses(String userId, String courseId, boolean includeImproving) {
        List<StudentChapterMastery> list = includeImproving
                ? masteryRepository.findByUserIdAndCourseId(userId, courseId)
                : masteryRepository.findByUserIdAndCourseIdAndIsWeakTrue(userId, courseId);

        return list.stream()
                .filter(item -> includeImproving || Boolean.TRUE.equals(item.getIsWeak()))
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StudentChapterMasteryDto> getMyWeaknessesByUsername(String username, String courseId, boolean includeImproving) {
        String userId = userRepository.findByUsername(username)
                .map(u -> u.getId())
                .orElseThrow(() -> new BusinessException("用户不存在: " + username));
        return getMyWeaknesses(userId, courseId, includeImproving);
    }

    @Transactional(readOnly = true)
    public List<StudentChapterMasteryDto> getWeaknessesForTeacher(String courseId, boolean onlyWeak) {
        List<StudentChapterMastery> list;
        if (courseId == null || courseId.isBlank()) {
            list = onlyWeak ? masteryRepository.findByIsWeakTrue() : masteryRepository.findAll();
        } else {
            list = onlyWeak ? masteryRepository.findByCourseIdAndIsWeakTrue(courseId) : masteryRepository.findByCourseId(courseId);
        }

        return list.stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public StudentChapterMasteryDto getByUserAndChapter(String userId, String courseId, String chapterId) {
        return masteryRepository.findByUserIdAndCourseIdAndChapterId(userId, courseId, chapterId)
                .map(this::toDto)
                .orElse(null);
    }

    private StudentChapterMasteryDto toDto(StudentChapterMastery entity) {
        boolean reachedByRetest = "MASTERED".equals(entity.getMasteryStatus()) &&
                (entity.getAttemptCount() != null && entity.getAttemptCount() > 1);

        return StudentChapterMasteryDto.builder()
                .userId(entity.getUserId())
                .username(entity.getUsername())
                .courseId(entity.getCourseId())
                .chapterId(entity.getChapterId())
                .chapterTitle(entity.getChapterTitle())
                .latestScore(entity.getLatestScore())
                .bestScore(entity.getBestScore())
                .attemptCount(entity.getAttemptCount())
                .consecutivePassCount(entity.getConsecutivePassCount())
                .consecutiveFailCount(entity.getConsecutiveFailCount())
                .masteryStatus(entity.getMasteryStatus())
                .weak(entity.getIsWeak())
                .passThreshold(entity.getPassThreshold())
                .lastAttemptAt(entity.getLastAttemptAt())
                .firstWeakAt(entity.getFirstWeakAt())
                .weakResolvedAt(entity.getWeakResolvedAt())
                .reachedByRetest(reachedByRetest)
                .build();
    }
}
