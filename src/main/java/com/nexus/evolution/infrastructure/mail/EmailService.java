package com.nexus.evolution.infrastructure.mail;

public interface EmailService {

    void sendConfirmationEmail(String email, String token);
}
