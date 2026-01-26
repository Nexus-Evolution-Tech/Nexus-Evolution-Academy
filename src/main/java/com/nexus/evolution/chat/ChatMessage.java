package com.nexus.evolution.chat;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chat_id")
    private CourseChat chat;

    @Column(length = 5000)
    private String content;

    @Enumerated(EnumType.STRING)
    private MessageType type;

    private LocalDateTime createdAt = LocalDateTime.now();

    public ChatMessage(Object object, String aiResponseText, String string, LocalDateTime now) {
		// TODO Auto-generated constructor stub
	}
    
    public ChatMessage() {}

	public static ChatMessage user(CourseChat chat, String content) {
        ChatMessage m = new ChatMessage();
        m.setChat(chat);
        m.setContent(content);
        m.setType(MessageType.USER);
        return m;
    }

    public static ChatMessage ai(CourseChat chat, String content) {
        ChatMessage m = new ChatMessage();
        m.setChat(chat);
        m.setContent(content);
        m.setType(MessageType.AI);
        return m;
    }
}

