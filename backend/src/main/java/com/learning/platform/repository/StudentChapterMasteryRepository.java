package com.learning.platform.repository;

import com.learning.platform.entity.StudentChapterMastery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentChapterMasteryRepository extends JpaRepository<StudentChapterMastery, String> {

    Optional<StudentChapterMastery> findByUserIdAndCourseIdAndChapterId(String userId, String courseId, String chapterId);

    List<StudentChapterMastery> findByUserIdAndCourseId(String userId, String courseId);

    List<StudentChapterMastery> findByUserIdAndCourseIdAndIsWeakTrue(String userId, String courseId);

    List<StudentChapterMastery> findByCourseId(String courseId);

    List<StudentChapterMastery> findByCourseIdAndIsWeakTrue(String courseId);

    List<StudentChapterMastery> findByIsWeakTrue();

    long countByUserIdAndMasteryStatus(String userId, String masteryStatus);
}
