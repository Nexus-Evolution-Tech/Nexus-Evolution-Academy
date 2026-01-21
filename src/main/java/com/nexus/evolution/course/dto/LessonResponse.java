package com.nexus.evolution.course.dto;

public record LessonResponse(
	    Long id,
	    String title,
	    String videoUrl,
	    Integer orderIndex,
	    Integer duration
	) {}

