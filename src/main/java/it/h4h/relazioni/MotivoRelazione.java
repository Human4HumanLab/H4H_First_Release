package it.h4h.relazioni;

/**
 * Motivi di rifiuto delle azioni di relazione: seguire (UC-REL-01) e smettere di seguire (UC-REL-02),
 * SDD category partition.
 *
 * @h4h-trace UC-REL-01 UC-REL-02 REQ-F-REL-01 REQ-F-REL-02 REQ-F-REL-04
 */
public enum MotivoRelazione {
    TARGET_INESISTENTE,
    UTENTE_BLOCCATO,
    GIA_SEGUITO,
    OPERAZIONE_FALLITA
}
