package com.nexus.evolution.course.dto;

import java.util.List;

import com.nexus.evolution.course.CourseStatus;

public record CourseResponse(
	    Long id,
	    String title,
	    String description,
	    Double price,
	    CourseStatus status,
	    List<ModuleResponse> modules
	) {}

