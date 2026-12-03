package it.h4h.accesso;

import it.h4h.account.GestoreSessione;
import it.h4h.account.Utente;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Home minimale raggiunta dopo il login (UC-ACC-02). Il contenuto completo è fuori ambito.
 *
 * @h4h-trace UC-ACC-02 REQ-F-ACC-02
 */
@Controller
public class HomeController {

    static final String VISTA_HOME = "home";

    @GetMapping("/home")
    public String apriHome(Model model) {
        Utente utente = GestoreSessione.getInstance().getUtenteSessione();
        model.addAttribute("nickname", utente == null ? "" : utente.getNickname());
        return VISTA_HOME;
    }
}
