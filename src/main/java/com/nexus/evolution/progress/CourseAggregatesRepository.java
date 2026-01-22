package com.nexus.evolution.progress;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.nexus.evolution.course.Course;


public interface CourseAggregatesRepository extends JpaRepository<Course, Long> {

    @Query("SELECT COUNT(l) FROM ModuleLesson l WHERE l.module.course.id = :courseId")
    Long countLessonsInCourse(@Param("courseId") Long courseId);

    @Query("SELECT COUNT(m) FROM CourseModule m WHERE m.course.id = :courseId")
    Long countModulesInCourse(@Param("courseId") Long courseId);
}