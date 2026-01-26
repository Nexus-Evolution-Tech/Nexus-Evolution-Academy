package com.nexus.evolution.chat;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findTop10ByChatOrderByCreatedAtDesc(CourseChat chat);

    List<ChatMessage> findByChatIdOrderByCreatedAtAsc(Long chatId);
}