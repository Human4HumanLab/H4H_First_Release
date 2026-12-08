package it.h4h.accesso;

import it.h4h.account.EsitoRegistrazione;
import it.h4h.account.GestoreUtenti;
import java.util.LinkedHashMap;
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
 * Interfaccia della registrazione (UC-ACC-01): presenta il modulo e delega a {@link GestoreUtenti}.
 *
 * @h4h-trace UC-ACC-01 SD_ACC_01
 */
@Controller
public class RegistrazioneController {

    static final String VISTA_REGISTRAZIONE = "registrazione";
    static final String MESSAGGIO_SUCCESSO = "Registrazione completata: il profilo è stato creato.";
    static final String MESSAGGIO_ERRORE = "Controlla i dati inseriti.";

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
    public Object registraUtente(
            @RequestParam(defaultValue = "") String nickname,
            @RequestParam(defaultValue = "") String nome,
            @RequestParam(defaultValue = "") String cognome,
            @RequestParam(defaultValue = "") String email,
            @RequestParam(defaultValue = "") String password,
            @RequestHeader(name = "X-Requested-With", required = false) String richiesta,
            Model model) {
        boolean asincrona = "XMLHttpRequest".equals(richiesta);
        FormRegistrazione form = new FormRegistrazione(nickname, nome, cognome, email, password);
        EsitoRegistrazione esito = gestoreUtenti.registra(form);
        boolean successo = esito == EsitoRegistrazione.ESITO_POSITIVO;

        if (asincrona) {
            Map<String, Object>
 corpo = new LinkedHashMap<>
();
            corpo.put("success", successo);
            if (successo) {
                corpo.put("message", MESSAGGIO_SUCCESSO);
                return ResponseEntity.ok(corpo);
            }
            corpo.put("message", MESSAGGIO_ERRORE);
            corpo.put("errors", form.getErrori());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(corpo);
        }

        model.addAttribute("form", form);
        if (successo) {
            model.addAttribute("messaggioSuccesso", MESSAGGIO_SUCCESSO);
        }
        return VISTA_REGISTRAZIONE;
    }
}

