package it.h4h.storage;

import it.h4h.account.Utente;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accesso alla persistenza degli utenti (aggregato Utente + ImpostazioniUtente).
 *
 * @h4h-trace UC-ACC-01 UC-ACC-02 REQ-F-ACC-02
 */
public interface UtenteRepository extends JpaRepository<Utente, Long> {

    boolean existsByImpostazioni_Email(String email);

    boolean existsByNickname(String nickname);

    Optional<Utente> findByImpostazioni_Email(String email);
}
