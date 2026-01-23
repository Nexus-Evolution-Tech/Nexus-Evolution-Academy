package com.nexus.evolution.user.dto;

public record CreateUserRequest(
		String name,
		String email,
		String password
	) {}
