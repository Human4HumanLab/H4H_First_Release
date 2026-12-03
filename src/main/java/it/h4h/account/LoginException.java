package it.h4h.account;

/**
 * Accesso rifiutato da {@link GestoreUtenti#autentica(String, String, boolean)} (UC-ACC-02).
 * Il motivo è verificabile tramite {@link #getMotivo()}; il messaggio non contiene mai la password.
 *
 * @h4h-trace UC-ACC-02 REQ-F-ACC-02 REQ-F-ACC-05
 */
public class LoginException extends RuntimeException {

    private final MotivoLogin motivo;

    public LoginException(MotivoLogin motivo) {
        super("Accesso rifiutato: " + motivo.name());
        this.motivo = motivo;
    }

    public MotivoLogin getMotivo() {
        return motivo;
    }
}
