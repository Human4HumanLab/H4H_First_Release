package it.h4h.relazioni;

import it.h4h.account.GestoreSessione;
import it.h4h.account.Utente;
import it.h4h.storage.UtenteRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Interfaccia di ricerca utenti e profilo con azioni «Segui» (UC-REL-01) e «Smetti di seguire» (UC-REL-02).
 * Delega a {@link GestoreRelazioni} e reperisce il profilo tramite {@link UtenteRepository}. Richiede un utente
 * in sessione; senza sessione reindirizza al login.
 *
 * @h4h-trace UC-REL-01 UC-REL-02 REQ-F-REL-01 REQ-F-REL-02 REQ-F-REL-03 REQ-F-REL-04 REQ-F-REL-05 REQ-NF-USA-03
 */
@Controller
public class RelazioniController {

    static final String PERCORSO_RICERCA = "/ricerca";
    static final String VISTA_RICERCA = "ricerca";
    static final String VISTA_PROFILO = "profilo";
    static final String PERCORSO_LOGIN = "redirect:/login";
    static final String PERCORSO_PROFILO = "redirect:/profilo/";
    static final String MESSAGGIO_NESSUN_ACCOUNT = "Non esiste alcun account con questo nome utente.";

    private final GestoreRelazioni gestoreRelazioni;
    private final UtenteRepository utenteRepository;

    public RelazioniController(GestoreRelazioni gestoreRelazioni, UtenteRepository utenteRepository) {
        this.gestoreRelazioni = gestoreRelazioni;
        this.utenteRepository = utenteRepository;
    }

    @GetMapping(PERCORSO_RICERCA)
    public String cerca(@RequestParam(name = "q", required = false) String query, Model model) {
        Utente richiedente = GestoreSessione.getInstance().getUtenteSessione();
        if (richiedente == null) {
            return PERCORSO_LOGIN;
        }
        String testo = query == null ? "" : query.trim();
        List<Utente> risultati = testo.isEmpty()
                ? List.of()
                : gestoreRelazioni.cercaUtenti(richiedente.getIdUtente(), testo);
        model.addAttribute("query", testo);
        model.addAttribute("risultati", risultati);
        if (!testo.isEmpty() && risultati.isEmpty()) {
            model.addAttribute("messaggioRicerca", MESSAGGIO_NESSUN_ACCOUNT);
        }
        return VISTA_RICERCA;
    }

    @GetMapping("/profilo/{id}")
    public String apriProfilo(@PathVariable Long id, Model model) {
        Utente richiedente = GestoreSessione.getInstance().getUtenteSessione();
        if (richiedente == null) {
            return PERCORSO_LOGIN;
        }
        Optional<Utente> target = utenteRepository.findById(id);
        if (target.isEmpty()) {
            model.addAttribute("messaggioErrore", messaggio(MotivoRelazione.TARGET_INESISTENTE));
            return VISTA_PROFILO;
        }
        if (gestoreRelazioni.isBloccatoDa(richiedente.getIdUtente(), id)) {
            model.addAttribute("messaggioErrore", messaggio(MotivoRelazione.UTENTE_BLOCCATO));
            return VISTA_PROFILO;
        }
        model.addAttribute("profilo", target.get());
        model.addAttribute("staSeguendo", gestoreRelazioni.staSeguendo(richiedente.getIdUtente(), id));
        model.addAttribute("mostraSegui", !id.equals(richiedente.getIdUtente()));
        return VISTA_PROFILO;
    }

    @PostMapping("/profilo/{id}/segui")
    public String segui(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Utente richiedente = GestoreSessione.getInstance().getUtenteSessione();
        if (richiedente == null) {
            return PERCORSO_LOGIN;
        }
        try {
            gestoreRelazioni.segui(richiedente.getIdUtente(), id);
        } catch (RelazioneException errore) {
            redirectAttributes.addFlashAttribute("messaggioErrore", messaggio(errore.getMotivo()));
        }
        return PERCORSO_PROFILO + id;
    }

    @PostMapping("/profilo/{id}/smetti-di-seguire")
    public String smettiDiSeguire(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Utente richiedente = GestoreSessione.getInstance().getUtenteSessione();
        if (richiedente == null) {
            return PERCORSO_LOGIN;
        }
        try {
            gestoreRelazioni.smettiDiSeguire(richiedente.getIdUtente(), id);
        } catch (RelazioneException errore) {
            redirectAttributes.addFlashAttribute("messaggioErrore", messaggio(errore.getMotivo()));
        }
        return PERCORSO_PROFILO + id;
    }

    static String messaggio(MotivoRelazione motivo) {
        return switch (motivo) {
            case TARGET_INESISTENTE -> "Account non disponibile o eliminato.";
            case UTENTE_BLOCCATO -> "Account non disponibile.";
            case GIA_SEGUITO -> "Segui già questo utente.";
            case OPERAZIONE_FALLITA -> "Impossibile completare l'operazione. Riprova";
        };
    }
}
