package com.nexus.evolution.shared.dto;

public record ApiError(
        Integer status,
        String error,
        String message,
        String path
) {}

