package it.h4h.account;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * Profilo pubblico dell'utente. Composizione 1-1 con {@link ImpostazioniUtente}.
 *
 * @h4h-trace UC-ACC-01
 */
@Entity
@Table(name = "utente")
public class Utente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idUtente;

    @Column(nullable = false, unique = true)
    private String nickname;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String cognome;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, optional = false)
    private ImpostazioniUtente impostazioni;

    protected Utente() {
        // richiesto da JPA
    }

    public Utente(String nickname, String nome, String cognome, ImpostazioniUtente impostazioni) {
        this.nickname = nickname;
        this.nome = nome;
        this.cognome = cognome;
        this.impostazioni = impostazioni;
    }

    public Long getIdUtente() {
        return idUtente;
    }

    public String getNickname() {
        return nickname;
    }

    public String getNome() {
        return nome;
    }

    public String getCognome() {
        return cognome;
    }

    public ImpostazioniUtente getImpostazioni() {
        return impostazioni;
    }
}
