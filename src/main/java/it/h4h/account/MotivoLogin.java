package it.h4h.account;

/**
 * Motivi di rifiuto dell'accesso (UC-ACC-02, SDD category partition).
 * Account inesistente e password errata usano lo stesso motivo {@link #CREDENZIALI}.
 *
 * @h4h-trace UC-ACC-02 REQ-F-ACC-02 REQ-F-ACC-05
 */
public enum MotivoLogin {
    EMAIL,
    PASSWORD,
    CREDENZIALI,
    BANNATO
}
