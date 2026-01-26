package com.nexus.evolution.chat.dto;

import java.util.List;

public record ChatResponse(
        Long chatId,
        List<ChatMessageResponse> messages
) {}

