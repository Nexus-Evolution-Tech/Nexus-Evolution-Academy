package com.nexus.evolution.progress;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {
	Long countByEnrollmentId(Long enrollmentId);
    Boolean existsByEnrollmentIdAndLessonId(Long enrollmentId, Long lessonId);
    Optional<LessonProgress> findByEnrollmentIdAndLessonId(Long enrollmentId, Long lessonId);
}
