package it.h4h.accesso;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Dati del modulo di registrazione e messaggi di errore per campo.
 * La password non viene mai riproposta nel form dopo un errore.
 *
 * @h4h-trace UC-ACC-01 SD_ACC_01
 */
public class FormRegistrazione {

    private final String nickname;
    private final String nome;
    private final String cognome;
    private final String email;
    private final String password;
    private final Map<String, String> errori = new LinkedHashMap<>();

    public FormRegistrazione() {
        this("", "", "", "", "");
    }

    public FormRegistrazione(String nickname, String nome, String cognome, String email, String password) {
        this.nickname = nickname;
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.password = password;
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

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public void aggiungiErrore(String campo, String messaggio) {
        errori.put(campo, messaggio);
    }

    public Map<String, String> getErrori() {
        return Collections.unmodifiableMap(errori);
    }
}
