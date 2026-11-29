package com.example.cryptoexchange.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Swagger UI - публичный доступ
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html",
                        "/v3/api-docs/**", "/swagger-resources/**").permitAll()
                // Публичные эндпоинты
                .requestMatchers("/health", "/api/auth/**").permitAll()
                // GET-запросы доступны всем (включая анонимных)
                .requestMatchers(HttpMethod.GET, "/api/users/**", "/api/orders/**").permitAll()
                // POST и PUT — только MANAGER или ADMIN
                .requestMatchers(HttpMethod.POST, "/api/users/**", "/api/orders/**")
                    .hasAnyRole("MANAGER", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/users/**", "/api/orders/**")
                    .hasAnyRole("MANAGER", "ADMIN")
                // DELETE — только ADMIN
                .requestMatchers(HttpMethod.DELETE, "/api/users/**", "/api/orders/**")
                    .hasRole("ADMIN")
                // Всё остальное требует аутентификации
                .anyRequest().authenticated()
            )
            .httpBasic(basic -> {});

        return http.build();
    }
}