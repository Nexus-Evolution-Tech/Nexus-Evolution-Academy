package com.nexus.evolution.course.dto;

import java.math.BigDecimal;

import com.nexus.evolution.course.CourseCategory;
import com.nexus.evolution.course.CourseStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateCourseRequest(
	    @NotBlank String title,
	    @Size(max = 500) String description,
	    BigDecimal price
	) {}
