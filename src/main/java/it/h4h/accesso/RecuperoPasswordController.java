package it.h4h.accesso;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RecuperoPasswordController {

    static final String PERCORSO_RECUPERO = "/recupero-password";
    static final String VISTA_RECUPERO = "recupero-password";
    static final String MESSAGGIO_INVIATO =
            "Se l'indirizzo email è associato a un account, riceverai un link valido per 30 minuti.";

    @GetMapping(PERCORSO_RECUPERO)
    public String apriRecupero(Model model) {
        return VISTA_RECUPERO;
    }

    @PostMapping(PERCORSO_RECUPERO)
    public String inviaLink(
            @RequestParam(name = "email", defaultValue = "") String email,
            Model model) {
        String emailPulita = email.trim();
        model.addAttribute("email", emailPulita);
        if (emailPulita.isEmpty()) {
            model.addAttribute("messaggioErrore", "Inserisci un indirizzo email valido.");
        } else {
            model.addAttribute("messaggioSuccesso", MESSAGGIO_INVIATO);
        }
        return VISTA_RECUPERO;
    }
}
