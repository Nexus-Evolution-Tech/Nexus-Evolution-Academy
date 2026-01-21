package com.nexus.evolution.course.dto;

public record UpdateModuleRequest(
    String title,
    Integer orderIndex
) {}