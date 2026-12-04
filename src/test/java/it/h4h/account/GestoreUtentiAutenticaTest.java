package it.h4h.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import it.h4h.storage.UtenteRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Test unitari di {@link GestoreUtenti#autentica(String, String, boolean)}.
 *
 * <p>Fonti degli oracoli: docs/sdd/UC-ACC-02-category-partition.md (test frame TF-ACC-02-01..08,
 * esiti ES-*), docs/rad/UC-ACC-02.md (flussi 3, 4, 4a, 4b, 5).
 * Il repository e' simulato con Mockito; l'encoder e' BCrypt reale, come da SDD.
 *
 * @h4h-trace UC-ACC-02
 */
@ExtendWith(MockitoExtension.class)
class GestoreUtentiAutenticaTest {

    private static final String EMAIL_MARTA = "marta.rossi@example.com";
    private static final String PASSWORD_MARTA = "Marta!2026";
    private static final String EMAIL_ACHILLE = "achille.bianchi@example.com";
    private static final String PASSWORD_ACHILLE = "Achille!2026";
    private static final String EMAIL_INESISTENTE = "utente.inesistente@example.com";

    @Mock
    private UtenteRepository utenteRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private GestoreUtenti gestoreUtenti;

    @BeforeEach
    void setUp() {
        gestoreUtenti = new GestoreUtenti(utenteRepository, passwordEncoder);
    }

    /** Fixture: utente registrato con password hashata e stato bannato indicato. */
    private Utente utenteRegistrato(String email, String passwordInChiaro, boolean bannato) {
        ImpostazioniUtente impostazioni =
                new ImpostazioniUtente(email, passwordEncoder.encode(passwordInChiaro));
        impostazioni.setBannato(bannato);
        return new Utente("nickname-fixture", "Nome-fixture", "Cognome-fixture", impostazioni);
    }

    /** TF-ACC-02-01: login valido, sessione standard. Esito atteso ES-OK-STD. */
    @Test
    void tf01_loginValidoConSessioneStandard() {
        Utente marta = utenteRegistrato(EMAIL_MARTA, PASSWORD_MARTA, false);
        when(utenteRepository.findByImpostazioni_Email(EMAIL_MARTA)).thenReturn(Optional.of(marta));

        EsitoLogin esito = gestoreUtenti.autentica(EMAIL_MARTA, PASSWORD_MARTA, false);

        assertSame(marta, esito.getUtente());
        assertFalse(esito.isPersistente());
    }

    /** TF-ACC-02-02: login valido, sessione persistente. Esito atteso ES-OK-PERS. */
    @Test
    void tf02_loginValidoConSessionePersistente() {
        Utente marta = utenteRegistrato(EMAIL_MARTA, PASSWORD_MARTA, false);
        when(utenteRepository.findByImpostazioni_Email(EMAIL_MARTA)).thenReturn(Optional.of(marta));

        EsitoLogin esito = gestoreUtenti.autentica(EMAIL_MARTA, PASSWORD_MARTA, true);

        assertSame(marta, esito.getUtente());
        assertTrue(esito.isPersistente());
    }

    /** TF-ACC-02-03: campo e-mail vuoto. Esito atteso ES-ERR-EMAIL; repository non interrogato. */
    @Test
    void tf03_erroreCampoEmailVuoto() {
        LoginException e = assertThrows(LoginException.class,
                () -> gestoreUtenti.autentica("", PASSWORD_MARTA, false));

        assertEquals(MotivoLogin.EMAIL, e.getMotivo());
        verify(utenteRepository, never()).findByImpostazioni_Email(any());
    }

    /** TF-ACC-02-04: campo password vuoto. Esito atteso ES-ERR-PASSWORD; repository non interrogato. */
    @Test
    void tf04_erroreCampoPasswordVuoto() {
        LoginException e = assertThrows(LoginException.class,
                () -> gestoreUtenti.autentica(EMAIL_MARTA, "", false));

        assertEquals(MotivoLogin.PASSWORD, e.getMotivo());
        verify(utenteRepository, never()).findByImpostazioni_Email(any());
    }

    /** TF-ACC-02-05: e-mail sintatticamente non valida (nessuna '@'). Esito atteso ES-ERR-EMAIL. */
    @Test
    void tf05_erroreFormatoEmailNonValido() {
        LoginException e = assertThrows(LoginException.class,
                () -> gestoreUtenti.autentica("martarossi.it", PASSWORD_MARTA, false));

        assertEquals(MotivoLogin.EMAIL, e.getMotivo());
        verify(utenteRepository, never()).findByImpostazioni_Email(any());
    }

    /** TF-ACC-02-06: e-mail non registrata. Esito atteso ES-ERR-CREDENZIALI. */
    @Test
    void tf06_erroreEmailNonRegistrata() {
        when(utenteRepository.findByImpostazioni_Email(EMAIL_INESISTENTE)).thenReturn(Optional.empty());

        LoginException e = assertThrows(LoginException.class,
                () -> gestoreUtenti.autentica(EMAIL_INESISTENTE, PASSWORD_MARTA, false));

        assertEquals(MotivoLogin.CREDENZIALI, e.getMotivo());
    }

    /** TF-ACC-02-07: password non corrispondente. Esito atteso ES-ERR-CREDENZIALI. */
    @Test
    void tf07_errorePasswordNonCorrispondente() {
        Utente marta = utenteRegistrato(EMAIL_MARTA, PASSWORD_MARTA, false);
        when(utenteRepository.findByImpostazioni_Email(EMAIL_MARTA)).thenReturn(Optional.of(marta));

        LoginException e = assertThrows(LoginException.class,
                () -> gestoreUtenti.autentica(EMAIL_MARTA, "PasswordSbagliata!1", false));

        assertEquals(MotivoLogin.CREDENZIALI, e.getMotivo());
    }

    /** TF-ACC-02-08: credenziali corrette ma account bannato. Esito atteso ES-ERR-BANNATO. */
    @Test
    void tf08_erroreAccountBannato() {
        Utente achille = utenteRegistrato(EMAIL_ACHILLE, PASSWORD_ACHILLE, true);
        when(utenteRepository.findByImpostazioni_Email(EMAIL_ACHILLE)).thenReturn(Optional.of(achille));

        LoginException e = assertThrows(LoginException.class,
                () -> gestoreUtenti.autentica(EMAIL_ACHILLE, PASSWORD_ACHILLE, false));

        assertEquals(MotivoLogin.BANNATO, e.getMotivo());
    }
}
