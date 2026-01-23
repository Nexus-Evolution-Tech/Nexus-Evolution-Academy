package com.nexus.evolution.user.dto;

public record UpdateUserRequest(
		String name,
		String email
	) {}
