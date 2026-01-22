package com.nexus.evolution.progress;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository existente (ajustado para incluir query que conta módulos completados por enrollment).
 * Presume tabela SQL:
 *  - modules (id, course_id, ...)
 *  - lessons (id, module_id, ...)
 *  - lesson_progress (id, enrollment_id, lesson_id, completed, ...)
 */
public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {

    Long countByEnrollmentId(Long enrollmentId);

    Boolean existsByEnrollmentIdAndLessonId(Long enrollmentId, Long lessonId);

    Optional<LessonProgress> findByEnrollmentIdAndLessonId(Long enrollmentId, Long lessonId);
    
    @Query("""
        SELECT COUNT(lp)
        FROM LessonProgress lp
        WHERE lp.enrollment.id = :enrollmentId
          AND lp.completed = true
    """)
    Long countCompletedLessonsByEnrollment(@Param("enrollmentId") Long enrollmentId);

    /**
     * Conta quantos módulos do curso foram totalmente concluídos pela matrícula (enrollment).
     * A lógica: para cada módulo do curso, compara total de lessons do módulo com o número de lesson_progress
     * concluídos (ou presentes) para esta enrollment. Conta módulos onde totals = completed.
     *
     * Query native SQL (Postgres/MySQL compatible) — ajuste nomes de colunas se necessário.
     */
    @Query("""
        SELECT COUNT(DISTINCT m.id)
        FROM CourseModule m
        WHERE m.course.id = (
            SELECT e.course.id FROM Enrollment e WHERE e.id = :enrollmentId
        )
        AND (
            SELECT COUNT(l)
            FROM ModuleLesson l
            WHERE l.module = m
        ) = (
            SELECT COUNT(lp)
            FROM LessonProgress lp
            WHERE lp.lesson.module = m
              AND lp.enrollment.id = :enrollmentId
              AND lp.completed = true
        )
    """)
    Long countCompletedModulesByEnrollment(@Param("enrollmentId") Long enrollmentId);
}