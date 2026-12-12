package com.volunteer.volunteer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security is used for BCrypt hashing and sane HTTP headers. Authentication and role checks
 * are done per-endpoint via the HTTP session (see CurrentUser), so the filter chain lets requests
 * through. CSRF protection is off because the API is JSON-only and the session cookie is SameSite=Lax.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }
}
