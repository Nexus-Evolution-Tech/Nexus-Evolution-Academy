package com.nexus.evolution.course.dto;

import java.util.List;

import com.nexus.evolution.course.CourseStatus;

public record CourseSummaryResponse(
	    Long id,
	    String title,
	    CourseStatus status
	) {}
