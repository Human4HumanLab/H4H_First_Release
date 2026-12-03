package it.h4h.accesso;

import it.h4h.account.EsitoLogin;
import it.h4h.account.GestoreSessione;
import it.h4h.account.GestoreUtenti;
import it.h4h.account.LoginException;
import it.h4h.account.MotivoLogin;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Interfaccia del login (UC-ACC-02): presenta il modulo, delega a {@link GestoreUtenti#autentica} e,
 * in caso di successo, avvia la sessione e reindirizza alla Home. In caso di rifiuto nessuna sessione viene avviata.
 *
 * @h4h-trace UC-ACC-02 REQ-F-ACC-02 REQ-F-ACC-05
 */
@Controller
public class LoginController {

    static final String VISTA_LOGIN = "login";
    static final String REDIRECT_HOME = "redirect:/home";
    static final String ERRORE_CAMPI_VUOTI = "Campi credenziali incompleti e/o vuoti";
    static final String ERRORE_CREDENZIALI = "Credenziali non corrette";
    static final String ERRORE_BANNATO = "Il tuo account è stato bannato da un amministratore";

    private final GestoreUtenti gestoreUtenti;

    public LoginController(GestoreUtenti gestoreUtenti) {
        this.gestoreUtenti = gestoreUtenti;
    }

    @GetMapping("/login")
    public String apriLogin(Model model) {
        model.addAttribute("form", new FormLogin());
        return VISTA_LOGIN;
    }

    @PostMapping("/login")
    public String accedi(
            @RequestParam(defaultValue = "") String email,
            @RequestParam(defaultValue = "") String password,
            @RequestParam(defaultValue = "false") boolean mantieniAccesso,
            Model model) {
        try {
            EsitoLogin esito = gestoreUtenti.autentica(email, password, mantieniAccesso);
            GestoreSessione.getInstance().avviaSessione(esito.getUtente(), esito.isPersistente());
            return REDIRECT_HOME;
        } catch (LoginException eccezione) {
            model.addAttribute("form", new FormLogin(email));
            model.addAttribute("messaggioErrore", messaggioPer(eccezione.getMotivo()));
            return VISTA_LOGIN;
        }
    }

    private static String messaggioPer(MotivoLogin motivo) {
        return switch (motivo) {
            case EMAIL, PASSWORD -> ERRORE_CAMPI_VUOTI;
            case CREDENZIALI -> ERRORE_CREDENZIALI;
            case BANNATO -> ERRORE_BANNATO;
        };
    }
}
