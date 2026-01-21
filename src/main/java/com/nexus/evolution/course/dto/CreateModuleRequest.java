package com.nexus.evolution.course.dto;

public record CreateModuleRequest(
	String title,
	Integer orderIndex
) {}
