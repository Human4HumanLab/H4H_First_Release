package it.h4h.account;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Dati privati dell'utente: e-mail, password (hash) e ruolo. Parte in composizione 1-1 di {@link Utente}.
 * La password memorizzata è sempre l'hash calcolato da {@link GestoreUtenti}; non è mai esposta da toString.
 * Il flag {@code bannato} è impostato dall'Admin (fuori ambito di UC-ACC-02); il login ne legge solo il valore.
 * Il limite d'uso giornaliero ({@code limiteGiornaliero}, in minuti) è {@code null} quando non è impostato.
 *
 * @h4h-trace UC-ACC-01 UC-ACC-02 REQ-F-ACC-02 UC-BEN-01 REQ-F-BEN-01
 */
@Entity
@Table(name = "impostazioni_utente")
public class ImpostazioniUtente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Ruolo ruolo = Ruolo.UTENTE;

    // Default false anche per le righe già presenti (ADD COLUMN su database esistenti).
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean bannato = false;

    // Null = nessun limite d'uso giornaliero (UC-BEN-01); vale anche per le righe già presenti.
    @Column(nullable = true)
    private Integer limiteGiornaliero;

    protected ImpostazioniUtente() {
        // richiesto da JPA
    }

    public ImpostazioniUtente(String email, String passwordHash) {
        this.email = email;
        this.password = passwordHash;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public Ruolo getRuolo() {
        return ruolo;
    }

    public boolean isBannato() {
        return bannato;
    }

    public void setBannato(boolean bannato) {
        this.bannato = bannato;
    }

    public Integer getLimiteGiornaliero() {
        return limiteGiornaliero;
    }

    public void setLimiteGiornaliero(Integer limiteGiornaliero) {
        this.limiteGiornaliero = limiteGiornaliero;
    }
}
