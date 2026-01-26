package com.nexus.evolution.infrastructure.ai;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class GeminiClient {

    private final Client client;

    public GeminiClient(@Value("${gemini.api.key}") String apiKey) {
        // Inicializa o client usando credenciais padrão (GOOGLE_API_KEY ou ADC)
        this.client = Client.builder().apiKey(apiKey).build();
    }

    public String generate(String prompt) {
        // Usa o modelo gratuito/preview
        GenerateContentResponse response = client.models.generateContent(
            "gemini-3-flash-preview", //gemini-3-pro-preview
            prompt,
            null // parâmetros adicionais podem ser null
        );

        return response.text();
    }
}
