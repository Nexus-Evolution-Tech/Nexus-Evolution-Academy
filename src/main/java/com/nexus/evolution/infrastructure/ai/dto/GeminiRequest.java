package com.nexus.evolution.infrastructure.ai.dto;

import java.util.Map;

public record GeminiRequest(String prompt, Map<String, Object> options) {

    public static GeminiRequest from(String prompt) {
        return new GeminiRequest(
            prompt,
            Map.of(
                "temperature", 0.7,
                "maxOutputTokens", 500
            )
        );
    }
}