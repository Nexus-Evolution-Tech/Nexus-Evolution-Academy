package com.nexus.evolution.progress.dto;

import java.util.List;

/**
 * Progresso por usuário — lista de progressos por curso.
 */
public record UserProgressResponse(
    Long userId,
    List<CourseProgressResponse> courses
) {}