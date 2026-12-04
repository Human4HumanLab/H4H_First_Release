package it.h4h.contenuti;

import it.h4h.account.Utente;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Contenuto pubblicato da un utente: testo e/o un'immagine allegata (UC-CON-01).
 *
 * @h4h-trace UC-CON-01 SD_CON_01 REQ-F-CON-01 REQ-NF-USA-07
 */
@Entity
@Table(name = "post")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPost;

    @Column(columnDefinition = "TEXT")
    private String testo;

    private LocalDateTime dataPubblicazione;

    @ManyToOne(optional = false)
    private Utente autore;

    @OneToOne(cascade = CascadeType.ALL)
    private Immagine immagine;

    protected Post() {
        // richiesto da JPA
    }

    public Post(Utente autore, String testo, Immagine immagine) {
        this.autore = autore;
        this.testo = testo;
        this.immagine = immagine;
        this.dataPubblicazione = LocalDateTime.now();
    }

    public Long getIdPost() {
        return idPost;
    }

    public String getTesto() {
        return testo;
    }

    public LocalDateTime getDataPubblicazione() {
        return dataPubblicazione;
    }

    public Utente getAutore() {
        return autore;
    }

    public Immagine getImmagine() {
        return immagine;
    }
}
