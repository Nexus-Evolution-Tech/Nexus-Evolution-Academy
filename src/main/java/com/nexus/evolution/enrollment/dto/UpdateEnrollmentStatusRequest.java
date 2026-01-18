package com.nexus.evolution.enrollment.dto;

import com.nexus.evolution.enrollment.EnrollmentStatus;

public record UpdateEnrollmentStatusRequest(
		Long enrollmentId,
		EnrollmentStatus status
	) {}
