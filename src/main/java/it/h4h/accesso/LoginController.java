package it.h4h.accesso;

import it.h4h.account.EsitoLogin;
import it.h4h.account.GestoreSessione;
import it.h4h.account.GestoreUtenti;
import it.h4h.account.LoginException;
import it.h4h.account.MotivoLogin;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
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
    public Object accedi(
            @RequestParam(defaultValue = "") String email,
            @RequestParam(defaultValue = "") String password,
            @RequestParam(defaultValue = "false") boolean mantieniAccesso,
            @RequestHeader(name = "X-Requested-With", required = false) String richiesta,
            Model model) {

        boolean asincrona = "XMLHttpRequest".equals(richiesta);

        try {
            EsitoLogin esito = gestoreUtenti.autentica(
                    email, password, mantieniAccesso);

            GestoreSessione.getInstance().avviaSessione(
                    esito.getUtente(), esito.isPersistente());

            if (asincrona) {
                return ResponseEntity.ok(Map.of(
                        "success", true,
                        "message", "Accesso effettuato.",
                        "redirect", "/home"
                ));
            }

            return REDIRECT_HOME;

        } catch (LoginException eccezione) {

            String messaggio = messaggioPer(eccezione.getMotivo());

            if (asincrona) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of(
                                "success", false,
                                "message", messaggio
                        ));
            }

            model.addAttribute("form", new FormLogin(email));
            model.addAttribute("messaggioErrore", messaggio);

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
