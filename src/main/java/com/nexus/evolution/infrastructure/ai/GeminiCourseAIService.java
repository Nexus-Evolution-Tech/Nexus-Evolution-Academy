package com.nexus.evolution.infrastructure.ai;

import org.springframework.stereotype.Service;

import com.nexus.evolution.course.Course;

@Service
public class GeminiCourseAIService implements CourseAIRepository {

    private final GeminiClient client;

    public GeminiCourseAIService(GeminiClient client) {
        this.client = client;
    }

    @Override
    public String askCourseAssistant(Course course, String prompt) {

        String systemPrompt = """
        Você é o NexBot, assistente educacional do curso "%s".

        Descrição do curso:
        %s

        Regras:
        - Explique de forma didática
        - Não invente conteúdo fora do curso
        - Se não souber, diga que o tema não foi abordado
        """.formatted(
            course.getTitle(),
            course.getDescription()
        );

        return client.generate(systemPrompt + "\n\n" + prompt);
    }
}


