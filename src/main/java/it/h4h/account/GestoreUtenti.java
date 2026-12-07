package it.h4h.account;

import it.h4h.accesso.FormRegistrazione;
import it.h4h.storage.UtenteRepository;
import java.util.regex.Pattern;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Control di accesso: registrazione (UC-ACC-01) e autenticazione (UC-ACC-02).
 * La registrazione valida i dati, verifica l'univocità di e-mail e nickname, calcola l'hash della password
 * e avvia la sessione. Il login valida i campi, cerca l'utente per e-mail e verifica la password
 * (la sessione è avviata dal chiamante con l'{@link EsitoLogin} restituito).
 * La password non viene mai scritta nei log né inclusa nei messaggi.
 *
 * @h4h-trace UC-ACC-01 SD_ACC_01 UC-ACC-02 REQ-F-ACC-02 REQ-F-ACC-05
 */
@Service
public class GestoreUtenti {

    static final String CAMPO_OBBLIGATORIO = "Campo obbligatorio";
    static final String EMAIL_NON_VALIDA = "Formato e-mail non valido";
    static final String PASSWORD_NON_CONFORME =
            "La password deve contenere almeno 8 caratteri, una lettera maiuscola, un numero e un simbolo speciale";
    static final String CREDENZIALI_GIA_IN_USO = "Credenziali già in uso";
    static final String NICKNAME_GIA_IN_USO = "Nickname già in uso";

    static final int LUNGHEZZA_MINIMA_PASSWORD = 8;

    // Regole concordate con il PM (issue #1, risposte 1-2 e 3).
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern MAIUSCOLA = Pattern.compile("\\p{Lu}");
    private static final Pattern NUMERO = Pattern.compile("[0-9]");
    private static final Pattern SIMBOLO = Pattern.compile("[^a-zA-Z0-9\\s]");

    private final UtenteRepository utenteRepository;
    private final PasswordEncoder passwordEncoder;

    public GestoreUtenti(UtenteRepository utenteRepository, PasswordEncoder passwordEncoder) {
        this.utenteRepository = utenteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registra un nuovo profilo. In caso di errore popola i messaggi per campo in {@code form}.
     *
     * @param form dati del modulo di registrazione
     * @return esito della registrazione
     */
    @Transactional
    public EsitoRegistrazione registra(FormRegistrazione form) {
        String nickname = form.getNickname() == null ? "" : form.getNickname().trim();
        String nome = form.getNome() == null ? "" : form.getNome().trim();
        String cognome = form.getCognome() == null ? "" : form.getCognome().trim();
        String email = form.getEmail() == null ? "" : form.getEmail().trim().toLowerCase(java.util.Locale.ROOT);
        String password = form.getPassword();

        validaTesto(form, "nickname", nickname);
        validaTesto(form, "nome", nome);
        validaTesto(form, "cognome", cognome);
        validaEmail(form, email);
        validaPassword(form, password);
        if (!form.getErrori().isEmpty()) {
            return EsitoRegistrazione.ERRORE_VALIDAZIONE;
        }

        boolean emailEsistente = utenteRepository.existsByImpostazioni_Email(email);
        if (emailEsistente) {
            form.aggiungiErrore("email", CREDENZIALI_GIA_IN_USO);
        }
        if (utenteRepository.existsByNickname(nickname)) {
            form.aggiungiErrore("nickname", NICKNAME_GIA_IN_USO);
        }
        if (emailEsistente) {
            return EsitoRegistrazione.ERRORE_EMAIL_ESISTENTE;
        }
        if (!form.getErrori().isEmpty()) {
            return EsitoRegistrazione.ERRORE_NICKNAME_ESISTENTE;
        }

        ImpostazioniUtente impostazioni = new ImpostazioniUtente(email, passwordEncoder.encode(password));
        Utente utente = new Utente(nickname, nome, cognome, impostazioni);
        utenteRepository.save(utente);
        GestoreSessione.getInstance().avviaSessione(utente);
        return EsitoRegistrazione.ESITO_POSITIVO;
    }

    /**
     * Autentica un profilo registrato (UC-ACC-02). Ordine dei controlli: campi obbligatori, formato e-mail,
     * ricerca per e-mail normalizzata, verifica della password con {@link PasswordEncoder#matches},
     * stato «bannato». Non avvia la sessione e non modifica la password.
     *
     * @param email e-mail inserita (normalizzata con trim e minuscolo)
     * @param password password in chiaro inserita, confrontata solo tramite hash
     * @param mantieniAccesso opzione «Mantieni accesso»: determina {@link EsitoLogin#isPersistente()}
     * @return esito con l'utente autenticato
     * @throws LoginException con il {@link MotivoLogin} del rifiuto
     */
    @Transactional(readOnly = true)
    public EsitoLogin autentica(String email, String password, boolean mantieniAccesso) {
        if (email == null || email.trim().isEmpty()) {
            throw new LoginException(MotivoLogin.EMAIL);
        }
        if (password == null || password.trim().isEmpty()) {
            throw new LoginException(MotivoLogin.PASSWORD);
        }
        String emailNormalizzata = email.trim().toLowerCase(java.util.Locale.ROOT);
        if (!emailLoginValida(emailNormalizzata)) {
            throw new LoginException(MotivoLogin.EMAIL);
        }
        Utente utente = utenteRepository.findByImpostazioni_Email(emailNormalizzata)
                .orElseThrow(() -> new LoginException(MotivoLogin.CREDENZIALI));
        if (!passwordEncoder.matches(password, utente.getImpostazioni().getPassword())) {
            throw new LoginException(MotivoLogin.CREDENZIALI);
        }
        if (utente.getImpostazioni().isBannato()) {
            throw new LoginException(MotivoLogin.BANNATO);
        }
        return new EsitoLogin(utente, mantieniAccesso);
    }

    /** Regola SDD UC-ACC-02: una sola «@», parte locale e dominio non vuoti, almeno un «.» nel dominio. */
    private static boolean emailLoginValida(String email) {
        int chiocciola = email.indexOf('@');
        return chiocciola > 0
                && chiocciola == email.lastIndexOf('@')
                && chiocciola < email.length() - 1
                && email.substring(chiocciola + 1).indexOf('.') >= 0;
    }

    private static void validaTesto(FormRegistrazione form, String campo, String valore) {
        if (valore.isEmpty()) {
            form.aggiungiErrore(campo, CAMPO_OBBLIGATORIO);
        }
    }

    private static void validaEmail(FormRegistrazione form, String email) {
        if (email.isEmpty()) {
            form.aggiungiErrore("email", CAMPO_OBBLIGATORIO);
        } else if (!EMAIL.matcher(email).matches()) {
            form.aggiungiErrore("email", EMAIL_NON_VALIDA);
        }
    }

    private static void validaPassword(FormRegistrazione form, String password) {
        if (password == null || password.trim().isEmpty()) {
            form.aggiungiErrore("password", CAMPO_OBBLIGATORIO);
        } else if (!passwordConforme(password)) {
            form.aggiungiErrore("password", PASSWORD_NON_CONFORME);
        }
    }

    private static boolean passwordConforme(String password) {
        return password.length() >= LUNGHEZZA_MINIMA_PASSWORD
                && password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72
                && MAIUSCOLA.matcher(password).find()
                && NUMERO.matcher(password).find()
                && SIMBOLO.matcher(password).find();
    }
}
