package it.h4h.relazioni;

/**
 * Azione «segui» rifiutata da {@link GestoreRelazioni#segui(Long, Long)} (UC-REL-01).
 * Il motivo è verificabile tramite {@link #getMotivo()}; il messaggio non contiene dati personali.
 *
 * @h4h-trace UC-REL-01 REQ-F-REL-01 REQ-F-REL-04
 */
public class RelazioneException extends RuntimeException {

    private final MotivoRelazione motivo;

    public RelazioneException(MotivoRelazione motivo) {
        super("Relazione rifiutata: " + motivo.name());
        this.motivo = motivo;
    }

    public MotivoRelazione getMotivo() {
        return motivo;
    }
}
