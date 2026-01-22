package com.nexus.evolution.progress.dto;

/**
 * Progresso do usuário em um curso.
 */
public record CourseProgressResponse(
    Long courseId,
    String courseTitle,
    Integer totalLessons,
    Integer completedLessons,
    Integer totalModules,
    Integer completedModules,
    Double percent, // 0.0 - 100.0
    Boolean completed // true se curso inteiro concluído
) {}