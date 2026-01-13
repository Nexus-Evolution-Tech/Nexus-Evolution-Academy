package com.nexus.evolution.course.dto;

import com.nexus.evolution.course.CourseStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateCourseRequest(
	    @NotBlank String title,
	    @Size(max = 500) String description,
	    CourseStatus status
	) {}
