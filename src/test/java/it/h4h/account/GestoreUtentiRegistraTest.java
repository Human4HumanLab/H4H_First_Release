package it.h4h.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import it.h4h.accesso.FormRegistrazione;
import it.h4h.storage.UtenteRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Test funzionali indipendenti per GestoreUtenti.registra (UC-ACC-01).
 * Fonti: RAD UC-ACC-01, SDD category partition, specifica tecnica L1-L5 dell'issue #1.
 */
class GestoreUtentiRegistraTest {

    private static final String MSG_OBBLIGATORIO = "Campo obbligatorio";
    private static final String MSG_EMAIL_FORMATO = "Formato e-mail non valido";
    private static final String MSG_PASSWORD =
            "La password deve contenere almeno 8 caratteri, una lettera maiuscola, un numero e un simbolo speciale";
    private static final String MSG_EMAIL_ESISTENTE = "Credenziali già in uso";

    private static final String NICK = "mrossi";
    private static final String NOME = "Mario";
    private static final String COGNOME = "Rossi";
    private static final String EMAIL = "mario.rossi@example.com";

    private UtenteRepository repository;
    private PasswordEncoder encoder;
    private GestoreUtenti gestore;

    @BeforeEach
    void setUp() {
        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(new MockHttpServletRequest()));
        repository = mock(UtenteRepository.class);
        encoder = mock(PasswordEncoder.class);
        when(encoder.encode(anyString())).thenReturn("HASH-BCRYPT");
        when(repository.save(any(Utente.class))).thenAnswer(inv -> inv.getArgument(0));
        gestore = new GestoreUtenti(repository, encoder);
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    private void assertSuccesso(String email, String emailAttesa, String password) {
        FormRegistrazione form = new FormRegistrazione(NICK, NOME, COGNOME, email, password);
        EsitoRegistrazione esito = gestore.registra(form);

        assertEquals(EsitoRegistrazione.ESITO_POSITIVO, esito);
        ArgumentCaptor<Utente> captor = ArgumentCaptor.forClass(Utente.class);
        verify(repository, times(1)).save(captor.capture());
        ImpostazioniUtente imp = captor.getValue().getImpostazioni();
        assertEquals(emailAttesa, imp.getEmail());
        assertEquals("HASH-BCRYPT", imp.getPassword());
        assertEquals(Ruolo.UTENTE, imp.getRuolo());
        verify(encoder).encode(password);
    }

    private void assertErroreValidazione(FormRegistrazione form, String campo, String messaggio) {
        EsitoRegistrazione esito = gestore.registra(form);
        assertEquals(EsitoRegistrazione.ERRORE_VALIDAZIONE, esito);
        assertEquals(messaggio, form.getErrori().get(campo));
        verify(repository, never()).save(any(Utente.class));
    }

    // TF-ACC-01-01 -> TC-ACC-01.01
    @Test
    void tf01_registrazioneValidaPasswordOttoCaratteri() {
        assertSuccesso(EMAIL, EMAIL, "Abcdef1!"); // 8 caratteri
    }

    // TF-ACC-01-02 -> TC-ACC-01.02 (+ normalizzazione e-mail in minuscolo, L3/L5)
    @Test
    void tf02_registrazioneValidaPasswordOltreOttoCaratteri() {
        assertSuccesso("Mario.Rossi@Example.COM", EMAIL, "Abcdefgh12!?"); // 12 caratteri
    }

    // TF-ACC-01-03 -> TC-ACC-01.04, .05, .06, .07, .10
    @Test
    void tf03_campoObbligatorioVuoto() {
        String[] campi = {"nome", "cognome", "nickname", "email", "password"};
        for (String campo : campi) {
            for (String vuoto : new String[] {"", "   "}) {
                String nickname = "nickname".equals(campo) ? vuoto : NICK;
                String nome = "nome".equals(campo) ? vuoto : NOME;
                String cognome = "cognome".equals(campo) ? vuoto : COGNOME;
                String email = "email".equals(campo) ? vuoto : EMAIL;
                String password = "password".equals(campo) ? vuoto : "Abcdef1!";
                FormRegistrazione form = new FormRegistrazione(nickname, nome, cognome, email, password);
                assertErroreValidazione(form, campo, MSG_OBBLIGATORIO);
            }
        }
    }

    // TF-ACC-01-04 -> TC-ACC-01.08
    @Test
    void tf04_formatoEmailNonValido() {
        for (String email : new String[] {"mario.rossi.example.com", "mario.rossi@", "mario@dominio"}) {
            FormRegistrazione form = new FormRegistrazione(NICK, NOME, COGNOME, email, "Abcdef1!");
            assertErroreValidazione(form, "email", MSG_EMAIL_FORMATO);
        }
        // L5: nessuna query di univocità se la validazione sintattica fallisce
        verify(repository, never()).existsByImpostazioni_Email(anyString());
        verify(repository, never()).existsByNickname(anyString());
    }

    // TF-ACC-01-05 -> TC-ACC-01.09
    @Test
    void tf05_emailGiaRegistrata() {
        when(repository.existsByImpostazioni_Email(EMAIL)).thenReturn(true);
        FormRegistrazione form = new FormRegistrazione(NICK, NOME, COGNOME, EMAIL, "Abcdef1!");

        EsitoRegistrazione esito = gestore.registra(form);

        assertEquals(EsitoRegistrazione.ERRORE_EMAIL_ESISTENTE, esito);
        assertEquals(MSG_EMAIL_ESISTENTE, form.getErrori().get("email"));
        verify(repository, never()).save(any(Utente.class));
    }

    // TF-ACC-01-06 -> TC-ACC-01.11
    @Test
    void tf06_passwordSetteCaratteri() {
        FormRegistrazione form = new FormRegistrazione(NICK, NOME, COGNOME, EMAIL, "Abcde1!"); // 7
        assertErroreValidazione(form, "password", MSG_PASSWORD);
    }

    // TF-ACC-01-07 -> TC-ACC-01.12
    @Test
    void tf07_passwordSenzaMaiuscola() {
        FormRegistrazione form = new FormRegistrazione(NICK, NOME, COGNOME, EMAIL, "abcdef1!");
        assertErroreValidazione(form, "password", MSG_PASSWORD);
    }

    // TF-ACC-01-08 -> TC-ACC-01.13
    @Test
    void tf08_passwordSenzaNumero() {
        FormRegistrazione form = new FormRegistrazione(NICK, NOME, COGNOME, EMAIL, "Abcdefg!");
        assertErroreValidazione(form, "password", MSG_PASSWORD);
    }

    // TF-ACC-01-09 -> TC-ACC-01.14
    @Test
    void tf09_passwordSenzaSimboloSpeciale() {
        FormRegistrazione form = new FormRegistrazione(NICK, NOME, COGNOME, EMAIL, "Abcdefg1");
        assertErroreValidazione(form, "password", MSG_PASSWORD);
        assertNull(form.getErrori().get("email"));
    }
}
