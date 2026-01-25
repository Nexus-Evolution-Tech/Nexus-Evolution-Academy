package com.nexus.evolution.user;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexus.evolution.infrastructure.mail.EmailService;
import com.nexus.evolution.shared.exception.ResourceNotFoundException;
import com.nexus.evolution.user.dto.RegisterUserRequest;

@Service
public class UserRegistrationService {

    private final UserVerificationRepository verificationRepo;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public UserRegistrationService(
        UserVerificationRepository verificationRepo,
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        EmailService emailService
    ) {
        this.verificationRepo = verificationRepo;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @Transactional
    public void register(RegisterUserRequest dto) {

        // 1. Usuário real já existe
        if (userRepository.existsByEmail(dto.email())) {
            throw new IllegalArgumentException("Email já cadastrado");
        }

        // 2. Verificação pendente?
        UserVerification existing = verificationRepo.findByEmail(dto.email()).orElse(null);

        if (existing != null) {

            // ainda válida → reenviar e SAIR
            if (existing.getExpiresAt().isAfter(LocalDateTime.now())) {
                emailService.sendConfirmationEmail(existing.getEmail(), existing.getToken());
                return;
            }

            // expirada → remover
            verificationRepo.deleteByEmail(existing.getEmail());
        }

        // 3. Criar nova verificação
        String token = UUID.randomUUID().toString();

        UserVerification verification = new UserVerification();
        verification.setEmail(dto.email());
        verification.setName(dto.name());
        verification.setPasswordHash(passwordEncoder.encode(dto.password()));
        verification.setToken(token);
        verification.setExpiresAt(LocalDateTime.now().plusHours(24));

        verificationRepo.save(verification);

        emailService.sendConfirmationEmail(dto.email(), token);
    }

    @Transactional
    public void confirm(String token) {

        UserVerification verification = verificationRepo.findByToken(token)
            .orElseThrow(() -> new ResourceNotFoundException("Token inválido", token));

        if (verification.isConfirmed()) {
            return;
        }

        if (verification.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Token expirado");
        }
        
        // Se não existir nenhum OWNER em users, esse usuário será um OWNER (o primeiro que for registrado será um OWNER)
        Role role = userRepository.existsByRole(Role.OWNER)
            ? Role.STUDENT
            : Role.OWNER;

        User user = new User();
        user.setName(verification.getName());
        user.setEmail(verification.getEmail());
        user.setPassword(verification.getPasswordHash());
        user.setRole(role);
        user.setActive(true);

        userRepository.save(user);

        verification.setConfirmed(true);
    }
}

