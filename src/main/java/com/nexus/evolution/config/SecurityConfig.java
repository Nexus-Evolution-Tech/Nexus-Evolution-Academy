package com.nexus.evolution.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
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
	        .csrf(csrf -> csrf.disable())  // CSRF desativado
	        .authorizeHttpRequests(auth -> auth
	            .requestMatchers(HttpMethod.GET, "/**").permitAll()   // GET público
	            .requestMatchers(HttpMethod.POST, "/**").authenticated() // POST precisa autenticar
	            .anyRequest().authenticated() // qualquer outro método também precisa autenticar
	        )
	        .httpBasic(Customizer.withDefaults()); // Basic Auth

	    return http.build();
	}

    @Bean
    public UserDetailsService users() {
        UserDetails user = User.builder()
            .username("igor")
            .password("{noop}senha")  // sem codificação
            .roles("USER")
            .build();
        return new InMemoryUserDetailsManager(user);
    }
}
