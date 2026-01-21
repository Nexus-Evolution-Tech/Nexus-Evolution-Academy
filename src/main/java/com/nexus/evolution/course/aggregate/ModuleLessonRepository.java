package com.nexus.evolution.course.aggregate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ModuleLessonRepository extends JpaRepository<ModuleLesson, Long> {

    @Query("SELECT COUNT(l) FROM ModuleLesson l WHERE l.module.course.id = :courseId")
    Long countByCourseId(@Param("courseId") Long courseId);

    @Query("SELECT CASE WHEN COUNT(l) > 0 THEN true ELSE false END FROM ModuleLesson l " +
           "WHERE l.id = :lessonId AND l.module.course.id = :courseId")
    Boolean existsByIdAndCourseId(@Param("lessonId") Long lessonId, @Param("courseId") Long courseId);
}