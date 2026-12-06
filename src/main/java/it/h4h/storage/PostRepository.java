package it.h4h.storage;

import it.h4h.account.Utente;
import it.h4h.contenuti.Post;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accesso alla persistenza dei post (UC-CON-01). Stesso stile di {@link UtenteRepository}.
 *
 * @h4h-trace UC-CON-01 SD_CON_01 REQ-F-CON-01 UC-REL-01 REQ-F-REL-03 REQ-NF-FUN-01
 */
public interface PostRepository extends JpaRepository<Post, Long> {

    List<Post> findByAutoreInOrderByDataPubblicazioneDesc(List<Utente> autori);
}
