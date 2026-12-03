package it.h4h.account;

/**
 * Esito della registrazione di un profilo (UC-ACC-01).
 *
 * @h4h-trace UC-ACC-01 SD_ACC_01
 */
public enum EsitoRegistrazione {
    ERRORE_VALIDAZIONE,
    ERRORE_EMAIL_ESISTENTE,
    ERRORE_NICKNAME_ESISTENTE,
    ESITO_POSITIVO
}
