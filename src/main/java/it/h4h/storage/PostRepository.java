package it.h4h.storage;

import it.h4h.contenuti.Post;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accesso alla persistenza dei post (UC-CON-01). Stesso stile di {@link UtenteRepository}.
 *
 * @h4h-trace UC-CON-01 SD_CON_01 REQ-F-CON-01
 */
public interface PostRepository extends JpaRepository<Post, Long> {
}
