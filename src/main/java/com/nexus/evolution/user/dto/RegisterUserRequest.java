package com.nexus.evolution.user.dto;

public record RegisterUserRequest(
	    String name,
	    String email,
	    String password
	) {}

