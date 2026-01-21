package com.nexus.evolution.course.dto;

public record CreateLessonRequest(
	String title,
	String videoUrl,
	Integer orderIndex,
	Integer duration
) {}
