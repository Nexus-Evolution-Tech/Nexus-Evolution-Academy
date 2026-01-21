package com.nexus.evolution.course.dto;

import java.util.List;

public record ModuleResponse(
	    Long id,
	    String title,
	    Integer orderIndex,
	    List<LessonResponse> lessons
	) {}

