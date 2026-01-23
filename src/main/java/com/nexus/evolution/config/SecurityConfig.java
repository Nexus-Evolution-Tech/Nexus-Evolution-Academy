package com.nexus.evolution.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // API moderna → CSRF desativado
            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth
                // rotas públicas
                .requestMatchers("/auth/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/users").permitAll()
                .requestMatchers(HttpMethod.GET, "/courses/**").permitAll()

                // rotas administrativas
                .requestMatchers("/admin/**").hasRole("ADMIN")

                // resto exige login
                .anyRequest().authenticated()
            )

            // login padrão (temporário)
            .formLogin(Customizer.withDefaults())

            // útil para Postman / testes
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * APENAS PARA TESTES
     * Depois isso vira um UserDetailsService com JPA
     */
    @Bean
    public UserDetailsService users(PasswordEncoder encoder) {
        UserDetails user = User.builder()
            .username("nexus")
            .password(encoder.encode("nexus123"))
            .roles("USER")
            .build();

        return new InMemoryUserDetailsManager(user);
    }
}
