package it.h4h.bendig;

import it.h4h.account.GestoreSessione;
import it.h4h.account.ImpostazioniUtente;
import it.h4h.account.Utente;
import it.h4h.storage.UtenteRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class BenessereController {

    static final String PERCORSO_IMPOSTAZIONI = "/impostazioni";
    static final String VISTA_IMPOSTAZIONI = "impostazioni";
    static final String PERCORSO_LOGIN = "redirect:/login";
    static final String REDIRECT_IMPOSTAZIONI = "redirect:/impostazioni";
    static final String PERCORSO_MINUTO = "/benessere/minuto";
    static final String PERCORSO_STATO = "/benessere/stato";
    static final ZoneId FUSO_ORARIO = ZoneId.of("Europe/Rome");
    static final String CONFERMA_RIMOZIONE = "rimozione";

    static final String MESSAGGIO_SALVATO = "Limite salvato.";
    static final String MESSAGGIO_RIMOSSO = "Limite rimosso.";
    static final String MESSAGGIO_VALIDAZIONE =
            "Durata non valida: scegli un valore tra 5 minuti e 20 ore, a multipli di 5 minuti.";
    static final String MESSAGGIO_PERSISTENZA = "Impossibile salvare il limite. Riprova.";

    private final GestoreUtilizzo gestoreUtilizzo;
    private final UtenteRepository utenteRepository;

    public BenessereController(GestoreUtilizzo gestoreUtilizzo, UtenteRepository utenteRepository) {
        this.gestoreUtilizzo = gestoreUtilizzo;
        this.utenteRepository = utenteRepository;
    }

    private void resetUtilizzoOggi(Utente utente) {
        LocalDate oggi = LocalDate.now(FUSO_ORARIO);
        UtilizzoGiornaliero utilizzo = utente.getUtilizzo();
        if (utilizzo == null) {
            utente.setUtilizzo(new UtilizzoGiornaliero(0, oggi));
        } else {
            utilizzo.setTempoDiUtilizzo(0);
            utilizzo.setData(oggi);
        }
    }

    @GetMapping(PERCORSO_IMPOSTAZIONI)
    public String apriImpostazioni(
            @RequestParam(name = "conferma", required = false) String conferma,
            Model model) {
        Optional<Utente> utente = utenteCorrente();
        if (utente.isEmpty()) {
            return PERCORSO_LOGIN;
        }
        popolaModello(utente.get(), model);
        model.addAttribute("confermaRimozione", CONFERMA_RIMOZIONE.equals(conferma));
        return VISTA_IMPOSTAZIONI;
    }

    @PostMapping(PERCORSO_IMPOSTAZIONI)
    public Object aggiornaLimite(
            @RequestParam(name = "azione", required = false) String azione,
            @RequestParam(name = "minuti", required = false) String minuti,
            @RequestHeader(name = "X-Requested-With", required = false) String richiesta,
            Model model) {
        boolean asincrona = "XMLHttpRequest".equals(richiesta);
        Optional<Utente> utente = utenteCorrente();
        if (utente.isEmpty()) {
            if (asincrona) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Sessione non valida."));
            }
            return PERCORSO_LOGIN;
        }
        if ("SIMULA_1_MINUTO".equalsIgnoreCase(azione != null ? azione.trim() : "")) {
            ImpostazioniUtente impostazioni = utente.get().getImpostazioni();
            Integer precedente = impostazioni.getLimiteGiornaliero();
            impostazioni.setLimiteGiornaliero(1);
            resetUtilizzoOggi(utente.get());
            boolean salvato;
            try {
                utenteRepository.save(utente.get());
                salvato = true;
            } catch (DataAccessException errore) {
                impostazioni.setLimiteGiornaliero(precedente);
                salvato = false;
            }
            String msgSimula = salvato ? "Simulazione attiva: limite impostato a 1 minuto." : MESSAGGIO_PERSISTENZA;
            if (asincrona) {
                Map<String, Object> corpo = new LinkedHashMap<>();
                corpo.put("success", salvato);
                corpo.put("message", msgSimula);
                corpo.put("limite", gestoreUtilizzo.recuperaLimite(utente.get()));
                corpo.put("minutiRimanenti", salvato ? 1 : -1);
                return ResponseEntity.status(salvato ? HttpStatus.OK : HttpStatus.BAD_REQUEST).body(corpo);
            }
            popolaModello(utente.get(), model);
            model.addAttribute("messaggioEsito", msgSimula);
            model.addAttribute("esitoErrore", !salvato);
            return VISTA_IMPOSTAZIONI;
        }
        AzioneLimite azioneLimite = parseAzione(azione);
        if (azioneLimite == null) {
            if (asincrona) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "Azione non valida."));
            }
            return REDIRECT_IMPOSTAZIONI;
        }
        Integer minutiParsati = parseMinuti(minuti);
        EsitoLimite esito = gestoreUtilizzo.gestisciLimite(utente.get(), azioneLimite, minutiParsati);
        if (esito == EsitoLimite.LIMITE_SALVATO) {
            resetUtilizzoOggi(utente.get());
            try {
                utenteRepository.save(utente.get());
            } catch (DataAccessException ignored) {
            }
        }
        String messaggio = messaggio(esito);
        boolean errore = esito == EsitoLimite.ERRORE_VALIDAZIONE || esito == EsitoLimite.ERRORE_PERSISTENZA;

        if (asincrona) {
            Integer limiteAggiornato = gestoreUtilizzo.recuperaLimite(utente.get());
            Map<String, Object> corpo = new LinkedHashMap<>();
            corpo.put("success", !errore);
            corpo.put("message", messaggio != null ? messaggio : "");
            corpo.put("limite", limiteAggiornato);
            corpo.put("minutiRimanenti", limiteAggiornato != null ? limiteAggiornato : -1);
            HttpStatus stato = errore ? HttpStatus.BAD_REQUEST : HttpStatus.OK;
            return ResponseEntity.status(stato).body(corpo);
        }

        popolaModello(utente.get(), model);
        if (messaggio != null) {
            model.addAttribute("messaggioEsito", messaggio);
            model.addAttribute("esitoErrore", errore);
        }
        return VISTA_IMPOSTAZIONI;
    }

    @GetMapping(PERCORSO_STATO)
    public ResponseEntity<?> statoLimite() {
        Optional<Utente> utente = utenteCorrente();
        if (utente.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Integer limite = gestoreUtilizzo.recuperaLimite(utente.get());
        UtilizzoGiornaliero utilizzo = utente.get().getUtilizzo();
        LocalDate oggi = LocalDate.now(FUSO_ORARIO);
        int usatoOggi = (utilizzo != null && oggi.equals(utilizzo.getData())) ? utilizzo.getTempoDiUtilizzo() : 0;
        boolean raggiunto = limite != null && usatoOggi >= limite;
        int rimanenti = limite != null ? Math.max(0, limite - usatoOggi) : -1;
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("limiteRaggiunto", raggiunto);
        corpo.put("limite", limite);
        corpo.put("minutiRimanenti", rimanenti);
        return ResponseEntity.ok(corpo);
    }

    @PostMapping(PERCORSO_MINUTO)
    public ResponseEntity<?> registraMinuto() {
        Optional<Utente> utente = utenteCorrente();
        if (utente.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        LocalDate oggi = LocalDate.now(FUSO_ORARIO);
        boolean raggiunto = gestoreUtilizzo.registraMinuto(utente.get(), oggi);
        Integer limite = gestoreUtilizzo.recuperaLimite(utente.get());
        UtilizzoGiornaliero utilizzo = utente.get().getUtilizzo();
        int usatoOggi = (utilizzo != null && oggi.equals(utilizzo.getData())) ? utilizzo.getTempoDiUtilizzo() : 0;
        int rimanenti = limite != null ? Math.max(0, limite - usatoOggi) : -1;
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("limiteRaggiunto", raggiunto);
        corpo.put("limite", limite);
        corpo.put("minutiRimanenti", rimanenti);
        return ResponseEntity.ok(corpo);
    }

    private Optional<Utente> utenteCorrente() {
        Utente sessione = GestoreSessione.getInstance().getUtenteSessione();
        if (sessione == null) {
            return Optional.empty();
        }
        return utenteRepository.findById(sessione.getIdUtente());
    }

    private void popolaModello(Utente utente, Model model) {
        model.addAttribute("limite", gestoreUtilizzo.recuperaLimite(utente));
        model.addAttribute("minutiMinimi", GestoreUtilizzo.MINUTI_MINIMI);
        model.addAttribute("minutiMassimi", GestoreUtilizzo.MINUTI_MASSIMI);
        model.addAttribute("passoMinuti", GestoreUtilizzo.PASSO_MINUTI);
    }

    private static AzioneLimite parseAzione(String azione) {
        if (azione == null) {
            return null;
        }
        try {
            return AzioneLimite.valueOf(azione.trim());
        } catch (IllegalArgumentException errore) {
            return null;
        }
    }

    private static Integer parseMinuti(String minuti) {
        if (minuti == null || minuti.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(minuti.trim());
        } catch (NumberFormatException errore) {
            return null;
        }
    }

    private static String messaggio(EsitoLimite esito) {
        return switch (esito) {
            case LIMITE_SALVATO -> MESSAGGIO_SALVATO;
            case LIMITE_RIMOSSO -> MESSAGGIO_RIMOSSO;
            case OPERAZIONE_ANNULLATA -> null;
            case ERRORE_VALIDAZIONE -> MESSAGGIO_VALIDAZIONE;
            case ERRORE_PERSISTENZA -> MESSAGGIO_PERSISTENZA;
        };
    }
}