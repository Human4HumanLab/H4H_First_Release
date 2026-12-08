package it.h4h.accesso;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminController {

    static final String PERCORSO_ADMIN = "/admin";
    static final String VISTA_ADMIN = "admin";

    public record ContenutoAdmin(
            int id,
            String titolo,
            String estratto,
            String autore,
            String data,
            String tipo
    ) {}

    public record UtenteAdmin(
            int id,
            String iniziali,
            String nome,
            String email,
            String stato,
            String registratoIl
    ) {}

    private final List<ContenutoAdmin> contenuti = new ArrayList<>(List.of(
            new ContenutoAdmin(1, "Il valore del tempo", "Un breve riflessione sul...", "Marco Bianchi", "30 ott 2026 \u00b7 14:32", "Articolo"),
            new ContenutoAdmin(2, "Mindfulness nella vita...", "Consigli pratici per...", "Laura Rossi", "29 ott 2026 \u00b7 10:17", "Articolo"),
            new ContenutoAdmin(3, "Prenditi una pausa", "Piccoli gesti per stare...", "Giulia Verdi", "28 ott 2026 \u00b7 09:45", "Post")
    ));

    private final List<UtenteAdmin> utenti = new ArrayList<>(List.of(
            new UtenteAdmin(1, "MG", "Marco Gallo", "marco.gallo@email.com", "Attivo", "12 mag 2026"),
            new UtenteAdmin(2, "GV", "Giulia Verdi", "giulia.verdi@email.com", "Attivo", "18 giu 2026"),
            new UtenteAdmin(3, "TR", "Tommaso Ricci", "tommaso.ricci@email.com", "Bloccato", "22 lug 2026")
    ));

    private final List<String> cronologia = new ArrayList<>();

    @GetMapping(PERCORSO_ADMIN)
    public String apriAdmin(Model model) {
        popolaModello(model, null);
        return VISTA_ADMIN;
    }

    @PostMapping("/admin/elimina-contenuti")
    public String eliminaContenuti(
            @RequestParam(name = "ids", required = false) List<Integer> ids,
            Model model) {
        if (ids != null && !ids.isEmpty()) {
            contenuti.removeIf(c -> ids.contains(c.id()));
            cronologia.add("Eliminati " + ids.size() + " contenuti.");
            popolaModello(model, "Contenuti selezionati eliminati.");
        } else {
            popolaModello(model, "Seleziona almeno un contenuto da eliminare.");
        }
        return VISTA_ADMIN;
    }

    @PostMapping("/admin/blocca-utenti")
    public String bloccaUtenti(
            @RequestParam(name = "ids", required = false) List<Integer> ids,
            Model model) {
        if (ids != null && !ids.isEmpty()) {
            for (int i = 0; i < utenti.size(); i++) {
                UtenteAdmin u = utenti.get(i);
                if (ids.contains(u.id())) {
                    utenti.set(i, new UtenteAdmin(u.id(), u.iniziali(), u.nome(), u.email(), "Bloccato", u.registratoIl()));
                }
            }
            cronologia.add("Bloccati " + ids.size() + " utenti.");
            popolaModello(model, "Utenti selezionati bloccati.");
        } else {
            popolaModello(model, "Seleziona almeno un utente da bloccare.");
        }
        return VISTA_ADMIN;
    }

    private void popolaModello(Model model, String messaggio) {
        model.addAttribute("contenuti", contenuti);
        model.addAttribute("utenti", utenti);
        model.addAttribute("cronologia", cronologia);
        if (messaggio != null) {
            model.addAttribute("messaggioEsito", messaggio);
        }
    }
}