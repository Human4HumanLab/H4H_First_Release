package it.h4h.accesso;

/**
 * Dati del modulo di login (UC-ACC-02). La password non viene mai riproposta nel form.
 *
 * @h4h-trace UC-ACC-02 REQ-F-ACC-02 REQ-F-ACC-05
 */
public class FormLogin {

    private final String email;

    public FormLogin() {
        this("");
    }

    public FormLogin(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}
