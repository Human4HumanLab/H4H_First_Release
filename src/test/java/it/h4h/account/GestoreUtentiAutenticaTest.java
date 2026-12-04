package it.h4h.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import it.h4h.storage.UtenteRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Test unitari di {@link GestoreUtenti#autentica(String, String, boolean)}.
 *
 * <p>Derivati esclusivamente da UC-ACC-02 (RAD), dalla SDD category partition
 * UC-ACC-02 (regole di validazione, esiti ricorrenti, test frame) e dal modello
 * di sequenza sd_acc02. Il repository e' simulato con Mockito; il
 * PasswordEncoder e' reale (BCrypt), come indicato nella SDD.
 *
 * @h4h-trace UC-ACC-02
 */
class GestoreUtentiAutenticaTest {

    private static final String EMAIL_MARTA = "marta.rossi@example.com";
    private static final String PASSWORD_MARTA = "Marta!2026";
    private static final String EMAIL_ACHILLE = "achille.bianchi@example.com";
    private static final String PASSWORD_ACHILLE = "Achille!2026";
    private static final String EMAIL_INESISTENTE = "utente.inesistente@example.com";
    private static final String PASSWORD_SBAGLIATA = "PasswordSbagliata!1";

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private GestoreUtenti gestoreCon(UtenteRepository repository) {
        return new GestoreUtenti(repository, passwordEncoder);
    }

    private Utente utenteRegistrato(String email, String password, boolean bannato) {
        ImpostazioniUtente impostazioni =
                new ImpostazioniUtente(email, passwordEncoder.encode(password));
        impostazioni.setBannato(bannato);
        return new Utente("nickname", "Nome", "Cognome", impostazioni);
    }

    /** TF-ACC-02-01: login valido con sessione standard. Esito atteso ES-OK-STD. */
    @Test
    void tf01_loginValidoSessioneStandard() {
        UtenteRepository repository = mock(UtenteRepository.class);
        Utente marta = utenteRegistrato(EMAIL_MARTA, PASSWORD_MARTA, false);
        when(repository.findByImpostazioni_Email(EMAIL_MARTA)).thenReturn(Optional.of(marta));

        EsitoLogin esito = gestoreCon(repository).autentica(EMAIL_MARTA, PASSWORD_MARTA, false);

        assertSame(marta, esito.getUtente());
        assertFalse(esito.isPersistente());
    }

    /** TF-ACC-02-02: login valido con sessione persistente. Esito atteso ES-OK-PERS. */
    @Test
    void tf02_loginValidoSessionePersistente() {
        UtenteRepository repository = mock(UtenteRepository.class);
        Utente marta = utenteRegistrato(EMAIL_MARTA, PASSWORD_MARTA, false);
        when(repository.findByImpostazioni_Email(EMAIL_MARTA)).thenReturn(Optional.of(marta));

        EsitoLogin esito = gestoreCon(repository).autentica(EMAIL_MARTA, PASSWORD_MARTA, true);

        assertSame(marta, esito.getUtente());
        assertTrue(esito.isPersistente());
    }

    /** TF-ACC-02-03: e-mail vuoto. Esito atteso ES-ERR-EMAIL; repository non interrogato. */
    @Test
    void tf03_erroreEmailVuoto() {
        UtenteRepository repository = mock(UtenteRepository.class);

        LoginException eccezione = assertThrows(LoginException.class,
                () -> gestoreCon(repository).autentica("", PASSWORD_MARTA, false));

        assertEquals(MotivoLogin.EMAIL, eccezione.getMotivo());
        verify(repository, never()).findByImpostazioni_Email(anyString());
    }

    /** TF-ACC-02-04: password vuota. Esito atteso ES-ERR-PASSWORD; repository non interrogato. */
    @Test
    void tf04_errorePasswordVuota() {
        UtenteRepository repository = mock(UtenteRepository.class);

        LoginException eccezione = assertThrows(LoginException.class,
                () -> gestoreCon(repository).autentica(EMAIL_MARTA, "", false));

        assertEquals(MotivoLogin.PASSWORD, eccezione.getMotivo());
        verify(repository, never()).findByImpostazioni_Email(anyString());
    }

    /** TF-ACC-02-05: e-mail sintatticamente non valida (nessuna @). Esito atteso ES-ERR-EMAIL. */
    @Test
    void tf05_erroreFormatoEmailNonValido() {
        UtenteRepository repository = mock(UtenteRepository.class);

        LoginException eccezione = assertThrows(LoginException.class,
                () -> gestoreCon(repository).autentica("martarossi.it", PASSWORD_MARTA, false));

        assertEquals(MotivoLogin.EMAIL, eccezione.getMotivo());
        verify(repository, never()).findByImpostazioni_Email(anyString());
    }

    /** TF-ACC-02-06: e-mail non registrata. Esito atteso ES-ERR-CREDENZIALI. */
    @Test
    void tf06_erroreEmailNonRegistrata() {
        UtenteRepository repository = mock(UtenteRepository.class);
        when(repository.findByImpostazioni_Email(EMAIL_INESISTENTE)).thenReturn(Optional.empty());

        LoginException eccezione = assertThrows(LoginException.class,
                () -> gestoreCon(repository).autentica(EMAIL_INESISTENTE, PASSWORD_MARTA, false));

        assertEquals(MotivoLogin.CREDENZIALI, eccezione.getMotivo());
    }

    /** TF-ACC-02-07: password non corrispondente. Esito atteso ES-ERR-CREDENZIALI. */
    @Test
    void tf07_errorePasswordNonCorrispondente() {
        UtenteRepository repository = mock(UtenteRepository.class);
        Utente marta = utenteRegistrato(EMAIL_MARTA, PASSWORD_MARTA, false);
        when(repository.findByImpostazioni_Email(EMAIL_MARTA)).thenReturn(Optional.of(marta));

        LoginException eccezione = assertThrows(LoginException.class,
                () -> gestoreCon(repository).autentica(EMAIL_MARTA, PASSWORD_SBAGLIATA, false));

        assertEquals(MotivoLogin.CREDENZIALI, eccezione.getMotivo());
    }

    /** TF-ACC-02-08: account bannato con credenziali corrette. Esito atteso ES-ERR-BANNATO. */
    @Test
    void tf08_erroreAccountBannato() {
        UtenteRepository repository = mock(UtenteRepository.class);
        Utente achille = utenteRegistrato(EMAIL_ACHILLE, PASSWORD_ACHILLE, true);
        when(repository.findByImpostazioni_Email(EMAIL_ACHILLE)).thenReturn(Optional.of(achille));

        LoginException eccezione = assertThrows(LoginException.class,
                () -> gestoreCon(repository).autentica(EMAIL_ACHILLE, PASSWORD_ACHILLE, false));

        assertEquals(MotivoLogin.BANNATO, eccezione.getMotivo());
    }
}
