package com.nexus.evolution.course.aggregate;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ModuleLessonRepository extends JpaRepository<ModuleLesson, Long> {

    @Query("SELECT COALESCE(MAX(l.orderIndex), 0) FROM ModuleLesson l WHERE l.module.id = :moduleId")
    int findMaxOrderIndexByModuleId(@Param("moduleId") Long moduleId);

    List<ModuleLesson> findByModuleIdOrderByOrderIndexAsc(Long moduleId);

    @Query("SELECT COUNT(l) FROM ModuleLesson l WHERE l.module.course.id = :courseId")
    Long countByCourseId(@Param("courseId") Long courseId);
}