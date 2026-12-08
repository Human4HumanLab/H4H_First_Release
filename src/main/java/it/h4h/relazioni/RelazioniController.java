package it.h4h.relazioni;

import it.h4h.account.GestoreSessione;
import it.h4h.account.Utente;
import it.h4h.storage.UtenteRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
    public Object cerca(
            @RequestParam(name = "q", required = false) String query,
            @RequestHeader(name = "X-Requested-With", required = false) String richiesta,
            Model model) {
        boolean asincrona = "XMLHttpRequest".equals(richiesta);
        Utente richiedente = GestoreSessione.getInstance().getUtenteSessione();
        if (richiedente == null) {
            if (asincrona) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Sessione non valida."));
            }
            return PERCORSO_LOGIN;
        }
        String testo = query == null ? "" : query.trim();
        List<Utente>
 risultati = testo.isEmpty()
                ? List.of()
                : gestoreRelazioni.cercaUtenti(richiedente.getIdUtente(), testo);

        if (asincrona) {
            List
<
Map<String, Object>
>
 elementi = new ArrayList<>
();
            for (Utente utente : risultati) {
                Map<String, Object>
 elemento = new LinkedHashMap<>
();
                elemento.put("id", utente.getIdUtente());
                elemento.put("nickname", utente.getNickname());
                elemento.put("url", "/profilo/" + utente.getIdUtente());
                elementi.add(elemento);
            }
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "risultati", elementi
            ));
        }

        model.addAttribute("query", testo);
        model.addAttribute("risultati", risultati);
        if (!testo.isEmpty() && risultati.isEmpty()) {
            model.addAttribute("messaggioRicerca", MESSAGGIO_NESSUN_ACCOUNT);
        }
        return VISTA_RICERCA;
    }

        @GetMapping("/profilo")
    public String apriProfiloCorrente() {
        Utente richiedente = GestoreSessione.getInstance().getUtenteSessione();
        if (richiedente == null) {
            return PERCORSO_LOGIN;
        }
        return PERCORSO_PROFILO + richiedente.getIdUtente();
    }

    @GetMapping("/profilo/{id}")
    public String apriProfilo(@PathVariable Long id, Model model) {
        Utente richiedente = GestoreSessione.getInstance().getUtenteSessione();
        if (richiedente == null) {
            return PERCORSO_LOGIN;
        }
        Optional<Utente>
 target = utenteRepository.findById(id);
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

    @GetMapping("/ricerca/api")
    public ResponseEntity<?>
 cercaUtentiApi(
            @RequestParam(name = "q", required = false) String query) {
        Utente richiedente = GestoreSessione.getInstance().getUtenteSessione();
        if (richiedente == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "success", false,
                            "message", "Sessione scaduta. Accedi nuovamente."
                    ));
        }
        String testo = query == null ? "" : query.trim();
        List
<
Map<String, Object>
>
 risultati = new ArrayList<>
();
        if (!testo.isEmpty()) {
            for (Utente utente : gestoreRelazioni.cercaUtenti(richiedente.getIdUtente(), testo)) {
                Map<String, Object>
 elemento = new LinkedHashMap<>
();
                elemento.put("id", utente.getIdUtente());
                elemento.put("nickname", utente.getNickname());
                elemento.put("url", "/profilo/" + utente.getIdUtente());
                risultati.add(elemento);
            }
        }
        return ResponseEntity.ok(Map.of(
                "success", true,
                "risultati", risultati
        ));
    }

    @PostMapping("/profilo/{id}/segui")
    public Object segui(
            @PathVariable Long id,
            @RequestHeader(name = "X-Requested-With", required = false) String richiesta,
            RedirectAttributes redirectAttributes) {
        boolean asincrona = "XMLHttpRequest".equals(richiesta);
        Utente richiedente = GestoreSessione.getInstance().getUtenteSessione();
        if (richiedente == null) {
            return asincrona
                    ? ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(Map.of("success", false, "message", "Sessione scaduta. Accedi nuovamente."))
                    : PERCORSO_LOGIN;
        }
        try {
            gestoreRelazioni.segui(richiedente.getIdUtente(), id);
            return asincrona
                    ? ResponseEntity.ok(Map.of(
                            "success", true,
                            "following", true,
                            "message", "Ora segui questo utente."))
                    : PERCORSO_PROFILO + id;
        } catch (RelazioneException errore) {
            String testo = messaggio(errore.getMotivo());
            if (asincrona) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("success", false, "message", testo));
            }
            redirectAttributes.addFlashAttribute("messaggioErrore", testo);
            return PERCORSO_PROFILO + id;
        }
    }

    @PostMapping("/profilo/{id}/smetti-di-seguire")
    public Object smettiDiSeguire(
            @PathVariable Long id,
            @RequestHeader(name = "X-Requested-With", required = false) String richiesta,
            RedirectAttributes redirectAttributes) {
        boolean asincrona = "XMLHttpRequest".equals(richiesta);
        Utente richiedente = GestoreSessione.getInstance().getUtenteSessione();
        if (richiedente == null) {
            if (asincrona) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Sessione non valida."));
            }
            return PERCORSO_LOGIN;
        }
        try {
            gestoreRelazioni.smettiDiSeguire(richiedente.getIdUtente(), id);
            if (asincrona) {
                return ResponseEntity.ok(Map.of(
                        "success", true,
                        "following", false,
                        "message", "Hai smesso di seguire questo utente."
                ));
            }
        } catch (RelazioneException errore) {
            String testo = messaggio(errore.getMotivo());
            if (asincrona) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("success", false, "message", testo));
            }
            redirectAttributes.addFlashAttribute("messaggioErrore", testo);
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

