package com.nexus.evolution.course.dto;

import java.math.BigDecimal;
import java.util.List;

import com.nexus.evolution.course.CourseCategory;
import com.nexus.evolution.course.CourseStatus;

public record CourseResponse(
	    Long id,
	    String title,
	    String description,
	    BigDecimal price,
	    CourseCategory category,
	    CourseStatus status,
	    List<ModuleResponse> modules
	) {}

