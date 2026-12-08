package it.h4h.accesso;

import it.h4h.account.ImpostazioniUtente;
import it.h4h.account.Utente;
import it.h4h.storage.UtenteRepository;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AggiornaPasswordController {

    static final String PERCORSO_AGGIORNA = "/aggiorna-password";
    static final String VISTA_AGGIORNA = "aggiorna-password";
    static final String MESSAGGIO_AGGIORNATA =
            "La tua password è stata aggiornata. Ora puoi accedere con le nuove credenziali.";
    static final String MESSAGGIO_REQUISITI =
            "La password deve contenere almeno 8 caratteri, una lettera maiuscola, un numero e un simbolo speciale.";

    private static final Pattern MAIUSCOLA = Pattern.compile("\\p{Lu}");
    private static final Pattern NUMERO = Pattern.compile("[0-9]");
    private static final Pattern SIMBOLO = Pattern.compile("[^a-zA-Z0-9\\s]");

    private final UtenteRepository utenteRepository;
    private final PasswordEncoder passwordEncoder;

    public AggiornaPasswordController(UtenteRepository utenteRepository, PasswordEncoder passwordEncoder) {
        this.utenteRepository = utenteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping(PERCORSO_AGGIORNA)
    public String apriAggiornaPassword(
            @RequestParam(name = "email", defaultValue = "") String email,
            Model model) {
        model.addAttribute("email", email.trim());
        return VISTA_AGGIORNA;
    }

    @PostMapping(PERCORSO_AGGIORNA)
    @Transactional
    public String salvaNuovaPassword(
            @RequestParam(name = "email", defaultValue = "") String email,
            @RequestParam(name = "nuovaPassword", defaultValue = "") String nuovaPassword,
            @RequestParam(name = "confermaPassword", defaultValue = "") String confermaPassword,
            Model model) {
        String emailPulita = email.trim().toLowerCase(Locale.ROOT);
        model.addAttribute("email", emailPulita);

        if (nuovaPassword.isBlank() || confermaPassword.isBlank()) {
            model.addAttribute("messaggioErrore", "Compila entrambi i campi password.");
            return VISTA_AGGIORNA;
        }
        if (!nuovaPassword.equals(confermaPassword)) {
            model.addAttribute("messaggioErrore", "Le password inserite non coincidono.");
            return VISTA_AGGIORNA;
        }
        if (!passwordValida(nuovaPassword)) {
            model.addAttribute("messaggioErrore", MESSAGGIO_REQUISITI);
            return VISTA_AGGIORNA;
        }

        if (!emailPulita.isEmpty()) {
            Optional<Utente> utenteOpt = utenteRepository.findByImpostazioni_Email(emailPulita);
            utenteOpt.ifPresent(utente -> {
                ImpostazioniUtente vecchie = utente.getImpostazioni();
                ImpostazioniUtente aggiornate = new ImpostazioniUtente(
                        vecchie.getEmail(),
                        passwordEncoder.encode(nuovaPassword)
                );
                aggiornate.setBannato(vecchie.isBannato());
                aggiornate.setLimiteGiornaliero(vecchie.getLimiteGiornaliero());
                utenteRepository.save(utente);
            });
        }

        model.addAttribute("passwordAggiornata", true);
        model.addAttribute("messaggioSuccesso", MESSAGGIO_AGGIORNATA);
        return VISTA_AGGIORNA;
    }

    private static boolean passwordValida(String password) {
        return password.length() >= 8
                && password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72
                && MAIUSCOLA.matcher(password).find()
                && NUMERO.matcher(password).find()
                && SIMBOLO.matcher(password).find();
    }
}