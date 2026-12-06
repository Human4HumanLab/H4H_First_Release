package it.h4h.relazioni;

/**
 * Motivi di rifiuto dell'azione di seguire (UC-REL-01, SDD category partition).
 *
 * @h4h-trace UC-REL-01 REQ-F-REL-01 REQ-F-REL-04
 */
public enum MotivoRelazione {
    TARGET_INESISTENTE,
    UTENTE_BLOCCATO,
    GIA_SEGUITO
}
