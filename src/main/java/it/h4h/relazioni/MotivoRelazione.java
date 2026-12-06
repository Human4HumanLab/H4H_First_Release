package it.h4h.relazioni;

/**
 * Motivi di rifiuto delle azioni sulle relazioni (UC-REL-01 «segui», UC-REL-02 «smetti di seguire»,
 * SDD category partition).
 *
 * @h4h-trace UC-REL-01 REQ-F-REL-01 REQ-F-REL-04 UC-REL-02 REQ-F-REL-02
 */
public enum MotivoRelazione {
    TARGET_INESISTENTE,
    UTENTE_BLOCCATO,
    GIA_SEGUITO,
    OPERAZIONE_FALLITA
}
