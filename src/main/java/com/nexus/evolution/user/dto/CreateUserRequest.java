package com.nexus.evolution.user.dto;

import com.nexus.evolution.user.Role;

public record CreateUserRequest(
		String nome,
		String email,
		String password,
		Role role
	) {}
