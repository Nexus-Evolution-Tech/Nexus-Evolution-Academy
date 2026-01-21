package com.nexus.evolution.user.dto;

import com.nexus.evolution.user.Role;

public record UserResponse(
		Long id,
		String nome,
		String email,
		Role role
	) {}
