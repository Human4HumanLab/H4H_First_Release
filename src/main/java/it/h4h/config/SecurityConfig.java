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
 * Configurazione di sicurezza per registrazione (UC-ACC-01) e login con pagina Home (UC-ACC-02).
 * Le altre aree restano negate. L'autenticazione applicativa è gestita da sessione in GestoreSessione,
 * non dal meccanismo di login di Spring Security.
 * Il {@link UserDetailsService} vuoto impedisce a Spring Boot di generare e stampare una password nei log.
 *
 * Il percorso della pubblicazione (UC-CON-01) è accessibile; la presenza della sessione è verificata dal controller.
 * Anche ricerca e profilo (UC-REL-01) sono accessibili; la sessione è verificata dal controller.
 * Il limite d'uso giornaliero (UC-BEN-01) ha accesso alla pagina impostazioni e all'endpoint di conteggio;
 * la sessione è verificata dal controller.
 *
 * @h4h-trace UC-ACC-01 UC-ACC-02 REQ-F-ACC-02 UC-CON-01 REQ-F-CON-01 UC-REL-01 REQ-F-REL-05 UC-BEN-01 REQ-F-BEN-01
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
                .requestMatchers("/css/**", "/js/**", "/images/**", "/registrazione", "/login", "/recupero-password", "/admin", "/admin/**", "/aggiorna-password", "/home", "/error", "/pubblicazione",
                        "/ricerca", "/profilo/**", "/impostazioni", "/benessere/minuto", "/benessere/stato").permitAll()
                .anyRequest().denyAll());
        return http.build();
    }
}




