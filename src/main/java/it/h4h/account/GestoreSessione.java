package it.h4h.account;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Singleton di gestione della sessione (DPD §2.5). Non conserva alcun utente in un campo dell'istanza:
 * l'utente autenticato è scritto e letto dalla HttpSession della richiesta corrente.
 *
 * @h4h-trace UC-ACC-01
 */
public final class GestoreSessione {

    static final String ATTRIBUTO_UTENTE = "h4h.utenteSessione";

    private static final GestoreSessione ISTANZA = new GestoreSessione();

    private GestoreSessione() {
        // Singleton: istanza unica di classe
    }

    public static GestoreSessione getInstance() {
        return ISTANZA;
    }

    /**
     * Avvia la sessione per l'utente indicato. Richiede una richiesta HTTP attiva.
     *
     * @param utente utente autenticato da associare alla sessione
     * @throws IllegalStateException se non c'è una richiesta HTTP attiva
     */
    public void avviaSessione(Utente utente) {
        ServletRequestAttributes attributi = richiestaCorrente();
        if (attributi == null) {
            throw new IllegalStateException("Nessuna richiesta HTTP attiva per avviare la sessione");
        }
        attributi.getRequest().getSession(true).setAttribute(ATTRIBUTO_UTENTE, utente);
        attributi.getRequest().changeSessionId();
    }

    /**
     * @return l'utente della sessione corrente, o {@code null} se nessuno è autenticato
     */
    public Utente getUtenteSessione() {
        ServletRequestAttributes attributi = richiestaCorrente();
        if (attributi == null) {
            return null;
        }
        HttpSession sessione = attributi.getRequest().getSession(false);
        return sessione == null ? null : (Utente) sessione.getAttribute(ATTRIBUTO_UTENTE);
    }

    /**
     * Termina la sessione corrente, se esiste.
     */
    public void invalidaSessione() {
        ServletRequestAttributes attributi = richiestaCorrente();
        if (attributi == null) {
            return;
        }
        HttpSession sessione = attributi.getRequest().getSession(false);
        if (sessione != null) {
            sessione.invalidate();
        }
    }

    private static ServletRequestAttributes richiestaCorrente() {
        RequestAttributes attributi = RequestContextHolder.getRequestAttributes();
        return attributi instanceof ServletRequestAttributes servletAttributi ? servletAttributi : null;
    }
}
