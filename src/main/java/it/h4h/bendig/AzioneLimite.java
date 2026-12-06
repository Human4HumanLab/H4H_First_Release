package it.h4h.bendig;

/**
 * Azione richiesta dall'utente sul limite d'uso giornaliero (UC-BEN-01, categoria C2 della SDD).
 *
 * @h4h-trace UC-BEN-01 REQ-F-BEN-01
 */
public enum AzioneLimite {
    /** Impostazione o modifica del limite (C2.1). */
    IMPOSTA,
    /** Rimozione del limite dopo conferma (C2.2). */
    RIMUOVI,
    /** Annullamento: la modifica viene scartata (C2.3). */
    ANNULLA
}
