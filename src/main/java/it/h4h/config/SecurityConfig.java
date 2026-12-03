package it.h4h.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configurazione di sicurezza minima per la registrazione (UC-ACC-01).
 * Il login e le aree riservate sono di UC-ACC-02: fino ad allora tutto il resto è negato.
 * Il {@link UserDetailsService} vuoto impedisce a Spring Boot di generare e stampare una password nei log.
 *
 * @h4h-trace UC-ACC-01
 */
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return new InMemoryUserDetailsManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/registrazione", "/error").permitAll()
                .anyRequest().denyAll());
        return http.build();
    }
}
