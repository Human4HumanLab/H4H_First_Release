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
 *
 * @h4h-trace UC-ACC-01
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
}
