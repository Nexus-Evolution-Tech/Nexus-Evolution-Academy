package com.nexus.evolution.course.dto;

import com.nexus.evolution.course.CourseCategory;
import com.nexus.evolution.course.CourseStatus;

public record CreateCourseRequest(
	String title,
	String description,
	Double price,
	CourseCategory category,
	CourseStatus status
) {}
