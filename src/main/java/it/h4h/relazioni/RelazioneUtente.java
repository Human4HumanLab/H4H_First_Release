package it.h4h.relazioni;

import it.h4h.account.Utente;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Relazione orientata tra due utenti: {@code origine} segue o blocca {@code destinazione}.
 * Non esiste relazione inversa implicita: seguire un utente crea una sola riga (UC-REL-01).
 *
 * @h4h-trace UC-REL-01 REQ-F-REL-01 REQ-F-REL-04
 */
@Entity
@Table(name = "relazione_utente",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_origine", "id_destinazione", "tipo"}))
public class RelazioneUtente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idRelazione;

    @Enumerated(EnumType.STRING)
    private TipoRelazione tipo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_origine", nullable = false)
    private Utente origine;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_destinazione", nullable = false)
    private Utente destinazione;

    protected RelazioneUtente() {
        // richiesto da JPA
    }

    public RelazioneUtente(TipoRelazione tipo, Utente origine, Utente destinazione) {
        this.tipo = tipo;
        this.origine = origine;
        this.destinazione = destinazione;
    }

    public Long getIdRelazione() {
        return idRelazione;
    }

    public TipoRelazione getTipo() {
        return tipo;
    }

    public Utente getOrigine() {
        return origine;
    }

    public Utente getDestinazione() {
        return destinazione;
    }
}
