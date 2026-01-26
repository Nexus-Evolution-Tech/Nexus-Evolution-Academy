package com.nexus.evolution.chat;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexus.evolution.chat.dto.ChatMessageResponse;
import com.nexus.evolution.chat.dto.ChatResponse;
import com.nexus.evolution.course.Course;
import com.nexus.evolution.course.CourseRepository;
import com.nexus.evolution.infrastructure.ai.CourseAIRepository;
import com.nexus.evolution.shared.exception.ResourceNotFoundException;

@Service
public class CourseChatService {

    private final CourseRepository courseRepository;
    private final CourseChatRepository chatRepository;
    private final ChatMessageRepository messageRepository;
    private final CourseAIRepository ai;

    public CourseChatService(
            CourseRepository courseRepository,
            CourseChatRepository chatRepository,
            ChatMessageRepository messageRepository,
            CourseAIRepository ai) {

        this.courseRepository = courseRepository;
        this.chatRepository = chatRepository;
        this.messageRepository = messageRepository;
        this.ai = ai;
    }
    
    public ChatResponse getChat(Long userId, Long courseId) {

        CourseChat chat = chatRepository
                .findByUserIdAndCourseId(userId, courseId)
                .orElseThrow(() -> new RuntimeException("Chat não encontrado"));

        List<ChatMessageResponse> messages = messageRepository
                .findByChatIdOrderByCreatedAtAsc(chat.getId())
                .stream()
                .map(m -> new ChatMessageResponse(
                        m.getId(),
                        m.getContent(),
                        m.getType(),
                        m.getCreatedAt()
                ))
                .toList();

        return new ChatResponse(chat.getId(), messages);
    }

    @Transactional
    public ChatMessage sendMessage(
            Long userId,
            Long courseId,
            String message) {

        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new ResourceNotFoundException("Course", courseId));

        CourseChat chat = chatRepository
            .findByUserIdAndCourseId(userId, courseId)
            .orElseGet(() -> {
                CourseChat c = new CourseChat();
                c.setUserId(userId);
                c.setCourseId(courseId);
                return chatRepository.save(c);
            });

        messageRepository.save(
            ChatMessage.user(chat, message)
        );

        List<ChatMessage> lastMessages =
            messageRepository.findTop10ByChatOrderByCreatedAtDesc(chat);

        StringBuilder prompt = new StringBuilder();
        for (int i = lastMessages.size() - 1; i >= 0; i--) {
            ChatMessage m = lastMessages.get(i);
            prompt.append(m.getType())
                  .append(": ")
                  .append(m.getContent())
                  .append("\n");
        }

        String aiResponse =
            ai.askCourseAssistant(course, prompt.toString());

        ChatMessage aiMsg =
            ChatMessage.ai(chat, aiResponse);

        messageRepository.save(aiMsg);

        return aiMsg;
    }
}

