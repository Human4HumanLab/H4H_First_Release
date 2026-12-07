package it.h4h.accesso;

import it.h4h.account.GestoreSessione;
import it.h4h.account.Utente;
import it.h4h.contenuti.GestoreContenuti;
import it.h4h.contenuti.Immagine;
import it.h4h.contenuti.Post;
import it.h4h.relazioni.GestoreRelazioni;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Home raggiunta dopo il login (UC-ACC-02). Mostra il feed dei soli utenti seguiti (UC-REL-01) e il modulo di ricerca.
 *
 * @h4h-trace UC-ACC-02 REQ-F-ACC-02 UC-REL-01 REQ-F-REL-03 REQ-NF-FUN-01 REQ-F-CON-01 REQ-NF-USA-02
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
            List<Post> feed = gestoreContenuti.feedSeguiti(
            gestoreRelazioni.getUtentiSeguiti(utente.getIdUtente()));
            model.addAttribute("feed", feed);
            model.addAttribute("immaginiFeed", immaginiPerFeed(feed));
        }
        return VISTA_HOME;
    }

     private static List<String> immaginiPerFeed(List<Post> feed) {
            if (feed == null || feed.isEmpty()) {
                return List.of();
            }
            List<String> immagini = new ArrayList<>(feed.size());
            for (Post post : feed) {
                immagini.add(post == null ? null : dataUriPer(post.getImmagine()));
            }
            return immagini;
        }
    
        private static String dataUriPer(Immagine immagine) {
            if (immagine == null || immagine.getFile() == null || immagine.getFile().length == 0) {
                return null;
            }
            String mime = mimePerFormato(immagine.getFormato());
            if (mime == null) {
                return null;
            }
            return "data:" + mime + ";base64," + Base64.getEncoder().encodeToString(immagine.getFile());
        }
    
        private static String mimePerFormato(String formato) {
            if ("JPG".equalsIgnoreCase(formato)) {
                return "image/jpeg";
            }
            if ("PNG".equalsIgnoreCase(formato)) {
                return "image/png";
            }
            return null;
        }
}
