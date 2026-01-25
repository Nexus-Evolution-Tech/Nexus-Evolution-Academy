package com.nexus.evolution.infrastructure.mail;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class BrevoEmailService implements EmailService {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${brevo.api-key}")
    private String apiKey;

    @Value("${app.frontend.confirm-url}")
    private String confirmUrl;

    @Override
    public void sendConfirmationEmail(String email, String token) {

        String url = "https://api.brevo.com/v3/smtp/email";

        HttpHeaders headers = new HttpHeaders();
        headers.set("api-key", apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = """
        {
          "sender": { "name": "Nexus Evolution Academy", "email": "noreply@gmail.com" },
          "to": [{ "email": "%s" }],
          "subject": "Confirme seu cadastro",
          "htmlContent": "<p>Clique para confirmar:</p><a href='%s?token=%s'>Confirmar</a>"
        }
        """.formatted(email, confirmUrl, token);

        restTemplate.postForEntity(
            url,
            new HttpEntity<>(body, headers),
            String.class
        );
    }
}
