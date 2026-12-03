package it.h4h.accesso;

import it.h4h.account.EsitoRegistrazione;
import it.h4h.account.GestoreUtenti;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Interfaccia della registrazione (UC-ACC-01): presenta il modulo e delega a {@link GestoreUtenti}.
 *
 * @h4h-trace UC-ACC-01 SD_ACC_01
 */
@Controller
public class RegistrazioneController {

    static final String VISTA_REGISTRAZIONE = "registrazione";
    static final String MESSAGGIO_SUCCESSO = "Registrazione completata: il profilo è stato creato.";

    private final GestoreUtenti gestoreUtenti;

    public RegistrazioneController(GestoreUtenti gestoreUtenti) {
        this.gestoreUtenti = gestoreUtenti;
    }

    @GetMapping("/registrazione")
    public String apriRegistrazione(Model model) {
        model.addAttribute("form", new FormRegistrazione());
        return VISTA_REGISTRAZIONE;
    }

    @PostMapping("/registrazione")
    public String registraUtente(
            @RequestParam(defaultValue = "") String nickname,
            @RequestParam(defaultValue = "") String nome,
            @RequestParam(defaultValue = "") String cognome,
            @RequestParam(defaultValue = "") String email,
            @RequestParam(defaultValue = "") String password,
            Model model) {
        FormRegistrazione form = new FormRegistrazione(nickname, nome, cognome, email, password);
        EsitoRegistrazione esito = gestoreUtenti.registra(form);
        model.addAttribute("form", form);
        if (esito == EsitoRegistrazione.ESITO_POSITIVO) {
            model.addAttribute("messaggioSuccesso", MESSAGGIO_SUCCESSO);
        }
        return VISTA_REGISTRAZIONE;
    }
}
