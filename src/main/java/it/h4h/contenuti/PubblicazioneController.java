package it.h4h.contenuti;

import it.h4h.account.GestoreSessione;
import it.h4h.account.Utente;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Interfaccia della pubblicazione (UC-CON-01): presenta il modulo e delega a {@link GestoreContenuti}.
 * Richiede un utente in sessione; senza sessione reindirizza al login.
 *
 * @h4h-trace UC-CON-01 SD_CON_01 REQ-F-CON-01 REQ-NF-USA-07
 */
@Controller
public class PubblicazioneController {

    static final String PERCORSO_PUBBLICAZIONE = "/pubblicazione";
    static final String VISTA_PUBBLICAZIONE = "pubblicazione";
    static final String PERCORSO_LOGIN = "redirect:/login";
    static final String PERCORSO_HOME = "redirect:/home";
    static final String MESSAGGIO_SUCCESSO = "Post pubblicato.";
    static final String MESSAGGIO_FILE_TROPPO_GRANDE = "Il file supera la dimensione massima di 5 MB";

    private final GestoreContenuti gestoreContenuti;

    public PubblicazioneController(GestoreContenuti gestoreContenuti) {
        this.gestoreContenuti = gestoreContenuti;
    }

    @GetMapping(PERCORSO_PUBBLICAZIONE)
    public String apriForm(Model model) {
        if (GestoreSessione.getInstance().getUtenteSessione() == null) {
            return PERCORSO_LOGIN;
        }
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new FormPubblicazione());
        }
        return VISTA_PUBBLICAZIONE;
    }

    @PostMapping(PERCORSO_PUBBLICAZIONE)
    public String pubblica(
            @RequestParam(required = false) String testo,
            @RequestParam(required = false) MultipartFile file,
            RedirectAttributes redirectAttributes) {
        Utente autore = GestoreSessione.getInstance().getUtenteSessione();
        if (autore == null) {
            return PERCORSO_LOGIN;
        }
        try {
            gestoreContenuti.pubblicaPost(autore, testo, file);
        } catch (IllegalArgumentException errore) {
            // Nessun salvataggio: il testo digitato torna nel form, il file viene scartato.
            FormPubblicazione form = new FormPubblicazione();
            form.setTesto(testo);
            redirectAttributes.addFlashAttribute("form", form);
            redirectAttributes.addFlashAttribute("messaggioErrore", errore.getMessage());
            return "redirect:" + PERCORSO_PUBBLICAZIONE;
        }
        redirectAttributes.addFlashAttribute("messaggioSuccesso", MESSAGGIO_SUCCESSO);
        return PERCORSO_HOME;
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String fileTroppoGrande(Model model) {
        model.addAttribute("form", new FormPubblicazione());
        model.addAttribute("messaggioErrore", MESSAGGIO_FILE_TROPPO_GRANDE);
        return VISTA_PUBBLICAZIONE;
    }
}
