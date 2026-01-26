package com.nexus.evolution.infrastructure.ai.dto;

public record GeminiResponse(Output[] outputs) {

    public String getText() {
        if (outputs != null && outputs.length > 0) {
            return outputs[0].content();
        }
        return "";
    }

    public record Output(String content) {}
}
