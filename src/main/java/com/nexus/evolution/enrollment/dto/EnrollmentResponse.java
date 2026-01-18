package com.nexus.evolution.enrollment.dto;

import java.time.LocalDateTime;

import com.nexus.evolution.course.Course;
import com.nexus.evolution.enrollment.EnrollmentStatus;
import com.nexus.evolution.user.User;

public record EnrollmentResponse(
		Long id,
		Long userId,
		Long courseId,
		EnrollmentStatus status,
		LocalDateTime enrolledAt
	) {}
