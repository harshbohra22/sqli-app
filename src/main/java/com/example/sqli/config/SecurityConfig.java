package com.example.sqli.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Disable CSRF for this specific SQLi POC to make testing easier
            .authorizeHttpRequests(authz -> authz
                .anyRequest().permitAll() // Permit all for POC (since we're doing custom SQLi auth check anyway)
            )
            .headers(headers -> headers.frameOptions().disable()); // for H2 console
        
        return http.build();
    }
}
