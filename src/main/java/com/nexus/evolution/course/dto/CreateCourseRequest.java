package com.nexus.evolution.course.dto;

import java.math.BigDecimal;

import com.nexus.evolution.course.CourseCategory;
import com.nexus.evolution.course.CourseStatus;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record CreateCourseRequest(
	String title,
	String description,
	
	@NotNull
	@DecimalMin(value = "0.0", inclusive = true)
	BigDecimal price,
	
	CourseCategory category,
	CourseStatus status
) {}
