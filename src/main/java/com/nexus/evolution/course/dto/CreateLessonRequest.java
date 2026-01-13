package com.nexus.evolution.course.dto;

public record CreateLessonRequest(
	String title,
	String videoUrl,
	Integer order,
	Integer duration
) {}
