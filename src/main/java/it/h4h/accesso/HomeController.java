package it.h4h.accesso;

import it.h4h.account.GestoreSessione;
import it.h4h.account.Utente;
import it.h4h.contenuti.GestoreContenuti;
import it.h4h.relazioni.GestoreRelazioni;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Home raggiunta dopo il login (UC-ACC-02). Mostra il feed dei soli utenti seguiti (UC-REL-01) e il modulo di ricerca.
 *
 * @h4h-trace UC-ACC-02 REQ-F-ACC-02 UC-REL-01 REQ-F-REL-03 REQ-NF-FUN-01
 */
@Controller
public class HomeController {

    static final String VISTA_HOME = "home";

    private final GestoreRelazioni gestoreRelazioni;
    private final GestoreContenuti gestoreContenuti;

    public HomeController(GestoreRelazioni gestoreRelazioni, GestoreContenuti gestoreContenuti) {
        this.gestoreRelazioni = gestoreRelazioni;
        this.gestoreContenuti = gestoreContenuti;
    }

    @GetMapping("/home")
    public String apriHome(Model model) {
        Utente utente = GestoreSessione.getInstance().getUtenteSessione();
        model.addAttribute("nickname", utente == null ? "" : utente.getNickname());
        if (utente != null) {
            model.addAttribute("feed", gestoreContenuti.feedSeguiti(
                    gestoreRelazioni.getUtentiSeguiti(utente.getIdUtente())));
        }
        return VISTA_HOME;
    }
}
