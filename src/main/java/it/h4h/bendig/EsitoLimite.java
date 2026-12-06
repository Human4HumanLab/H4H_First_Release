package it.h4h.bendig;

/**
 * Esito di {@link GestoreUtilizzo#gestisciLimite}: nei flussi funzionali nessuna eccezione viene propagata.
 *
 * @h4h-trace UC-BEN-01 REQ-F-BEN-01
 */
public enum EsitoLimite {
    /** Limite impostato e persistito. */
    LIMITE_SALVATO,
    /** Limite rimosso e persistito. */
    LIMITE_RIMOSSO,
    /** Operazione annullata: nessun salvataggio, limite invariato. */
    OPERAZIONE_ANNULLATA,
    /** Durata non valida (fuori da 5..1200 o non multipla di 5): nessun salvataggio. */
    ERRORE_VALIDAZIONE,
    /** Salvataggio non riuscito: limite ripristinato al valore precedente. */
    ERRORE_PERSISTENZA
}
