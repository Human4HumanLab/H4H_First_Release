package it.h4h.storage;

import it.h4h.account.Utente;
import it.h4h.relazioni.RelazioneUtente;
import it.h4h.relazioni.TipoRelazione;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accesso alla persistenza delle relazioni tra utenti (UC-REL-01). Stesso stile di {@link UtenteRepository}.
 *
 * @h4h-trace UC-REL-01 REQ-F-REL-01 REQ-F-REL-04
 */
public interface RelazioneRepository extends JpaRepository<RelazioneUtente, Long> {

    boolean existsByOrigineAndDestinazioneAndTipo(Utente origine, Utente destinazione, TipoRelazione tipo);

    List<RelazioneUtente> findByOrigineAndTipo(Utente origine, TipoRelazione tipo);

    List<RelazioneUtente> findByDestinazioneAndTipo(Utente destinazione, TipoRelazione tipo);
}
