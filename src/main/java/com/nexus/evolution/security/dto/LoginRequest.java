package com.nexus.evolution.security.dto;

public record LoginRequest(
    String email,
    String password
) {}

