package com.nexus.evolution.user.dto;

import com.nexus.evolution.user.Role;

public record UpdateUserRequest(
		String nome,
		String email,
		Role role
	) {}
