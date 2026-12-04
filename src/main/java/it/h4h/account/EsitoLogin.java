package it.h4h.account;

/**
 * Esito di un'autenticazione riuscita (UC-ACC-02): utente autenticato e tipo di sessione richiesto
 * dall'opzione «Mantieni accesso».
 *
 * @h4h-trace UC-ACC-02 REQ-F-ACC-02 REQ-F-ACC-05
 */
public class EsitoLogin {

    private final Utente utente;
    private final boolean persistente;

    public EsitoLogin(Utente utente, boolean persistente) {
        this.utente = utente;
        this.persistente = persistente;
    }

    public Utente getUtente() {
        return utente;
    }

    public boolean isPersistente() {
        return persistente;
    }
}
