package com.nexus.evolution.course.dto;

public record UpdateLessonRequest(
	    String title,
	    String videoUrl,
	    Integer duration,
	    Integer orderIndex
	) {}