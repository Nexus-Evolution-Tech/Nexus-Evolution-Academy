package com.nexus.evolution.security;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.nexus.evolution.security.dto.LoginRequest;
import com.nexus.evolution.user.UserRegistrationService;
import com.nexus.evolution.user.dto.ConfirmEmailResponse;
import com.nexus.evolution.user.dto.RegisterUserRequest;

import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/auth")
@Tag(name = "Auth", description = "Endpoint para autenticar usuário ")
public class AuthController {

    private final AuthService authService;
    private final UserRegistrationService userRegistrationService;

    public AuthController(AuthService authService, UserRegistrationService userRegistrationService) {
        this.authService = authService;
        this.userRegistrationService = userRegistrationService;
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginRequest request) {
        return authService.authenticate(request);
    }
    
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@RequestBody RegisterUserRequest dto) {
    	userRegistrationService.register(dto);
    }

    @GetMapping("/confirm")
    public ConfirmEmailResponse confirm(@RequestParam String token) {
    	userRegistrationService.confirm(token);
        return new ConfirmEmailResponse("Conta confirmada com sucesso");
    }
}
