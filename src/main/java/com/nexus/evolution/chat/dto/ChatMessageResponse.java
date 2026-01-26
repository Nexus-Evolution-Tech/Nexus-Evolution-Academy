package com.nexus.evolution.chat.dto;

import java.time.LocalDateTime;

import com.nexus.evolution.chat.ChatMessage;
import com.nexus.evolution.chat.MessageType;

public record ChatMessageResponse(
	    Long id,
	    String content,
	    MessageType type,
	    LocalDateTime createdAt
	) {
	    public static ChatMessageResponse from(ChatMessage msg) {
	        return new ChatMessageResponse(
	            msg.getId(),
	            msg.getContent(),
	            msg.getType(),
	            msg.getCreatedAt()
	        );
	    }
	}
