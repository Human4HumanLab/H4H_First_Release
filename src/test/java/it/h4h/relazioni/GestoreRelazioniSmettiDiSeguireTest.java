package it.h4h.relazioni;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import it.h4h.account.ImpostazioniUtente;
import it.h4h.account.Utente;
import it.h4h.storage.RelazioneRepository;
import it.h4h.storage.UtenteRepository;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.QueryTimeoutException;

/**
 * Test unit derivati da RAD/SDD di UC-REL-02 (Smettere di seguire, unfollow)
 * e dal class diagram (nota su GestoreRelazioni). Nessuna fonte implementativa.
 *
 * @h4h-trace UC-REL-02 REQ-F-REL-02
 */
class GestoreRelazioniSmettiDiSeguireTest {

    private UtenteRepository utenteRepository;
    private RelazioneRepository relazioneRepository;
    private GestoreRelazioni gestore;
    private Utente giuseppe;
    private Utente marianna;

    @BeforeEach
    void setUp() throws ReflectiveOperationException {
        utenteRepository = mock(UtenteRepository.class);
        relazioneRepository = mock(RelazioneRepository.class);
        gestore = new GestoreRelazioni(utenteRepository, relazioneRepository);
        giuseppe = creaUtente("giuseppe", "Giuseppe", 1L);
        marianna = creaUtente("marianna", "Marianna", 2L);
    }

    // TF-01: RC1 (inversa assente), ES1 (rimozione completata) -> ES-OK-NON-RECIPROCA
    @Test
    void tf01_rc1_es1_rimozione_completata_senza_inversa() {
        RelazioneUtente relGM = seguito(giuseppe, marianna);
        configuraLetture(List.of(relGM));
        doNothing().when(relazioneRepository).delete(relGM);

        assertDoesNotThrow(() -> gestore.smettiDiSeguire(1L, 2L));

        verify(relazioneRepository, times(1)).delete(relGM);
        verify(relazioneRepository, times(1)).delete(any(RelazioneUtente.class));
    }

    // TF-02: RC2 (inversa presente), ES1 (rimozione completata) -> ES-OK-RECIPROCA
    @Test
    void tf02_rc2_es1_rimozione_completata_inversa_invariata() {
        RelazioneUtente relGM = seguito(giuseppe, marianna);
        RelazioneUtente relMG = seguito(marianna, giuseppe);
        configuraLetture(List.of(relGM));
        doNothing().when(relazioneRepository).delete(relGM);

        assertDoesNotThrow(() -> gestore.smettiDiSeguire(1L, 2L));

        verify(relazioneRepository, times(1)).delete(relGM);
        verify(relazioneRepository, never()).delete(relMG);
        verify(relazioneRepository, times(1)).delete(any(RelazioneUtente.class));
    }

    // TF-03: RC1 (inversa assente), ES2 (errore di rete su delete) -> ES-ERR-NON-RECIPROCA
    @Test
    void tf03_rc1_es2_errore_rete_solleva_operazione_fallita() {
        RelazioneUtente relGM = seguito(giuseppe, marianna);
        configuraLetture(List.of(relGM));
        doThrow(new QueryTimeoutException("Errore di rete")).when(relazioneRepository).delete(relGM);

        RelazioneException eccezione =
                assertThrows(RelazioneException.class, () -> gestore.smettiDiSeguire(1L, 2L));

        assertEquals(MotivoRelazione.OPERAZIONE_FALLITA, eccezione.getMotivo());
        verify(relazioneRepository, times(1)).delete(any(RelazioneUtente.class));
    }

    // TF-04: RC2 (inversa presente), ES2 (errore di rete su delete) -> ES-ERR-RECIPROCA
    @Test
    void tf04_rc2_es2_errore_rete_inversa_invariata() {
        RelazioneUtente relGM = seguito(giuseppe, marianna);
        RelazioneUtente relMG = seguito(marianna, giuseppe);
        configuraLetture(List.of(relGM));
        doThrow(new QueryTimeoutException("Errore di rete")).when(relazioneRepository).delete(relGM);

        RelazioneException eccezione =
                assertThrows(RelazioneException.class, () -> gestore.smettiDiSeguire(1L, 2L));

        assertEquals(MotivoRelazione.OPERAZIONE_FALLITA, eccezione.getMotivo());
        verify(relazioneRepository, never()).delete(relMG);
    }

    // TF-05: RC1 (inversa assente), ES3 (malfunzionamento DB su delete) -> ES-ERR-NON-RECIPROCA
    @Test
    void tf05_rc1_es3_errore_db_solleva_operazione_fallita() {
        RelazioneUtente relGM = seguito(giuseppe, marianna);
        configuraLetture(List.of(relGM));
        doThrow(new DataIntegrityViolationException("Errore DB")).when(relazioneRepository).delete(relGM);

        RelazioneException eccezione =
                assertThrows(RelazioneException.class, () -> gestore.smettiDiSeguire(1L, 2L));

        assertEquals(MotivoRelazione.OPERAZIONE_FALLITA, eccezione.getMotivo());
        verify(relazioneRepository, times(1)).delete(any(RelazioneUtente.class));
    }

    // TF-06: RC2 (inversa presente), ES3 (malfunzionamento DB su delete) -> ES-ERR-RECIPROCA
    @Test
    void tf06_rc2_es3_errore_db_inversa_invariata() {
        RelazioneUtente relGM = seguito(giuseppe, marianna);
        RelazioneUtente relMG = seguito(marianna, giuseppe);
        configuraLetture(List.of(relGM));
        doThrow(new DataIntegrityViolationException("Errore DB")).when(relazioneRepository).delete(relGM);

        RelazioneException eccezione =
                assertThrows(RelazioneException.class, () -> gestore.smettiDiSeguire(1L, 2L));

        assertEquals(MotivoRelazione.OPERAZIONE_FALLITA, eccezione.getMotivo());
        verify(relazioneRepository, never()).delete(relMG);
    }

    // Caso aggiuntivo (class diagram, nota GestoreRelazioni, precondizione B1: richiedente assente).
    // Nessuna eccezione, nessuna delete.
    @Test
    void b1a_richiedente_assente_termina_senza_delete() {
        when(utenteRepository.findById(1L)).thenReturn(Optional.empty());
        when(utenteRepository.findById(2L)).thenReturn(Optional.of(marianna));

        assertDoesNotThrow(() -> gestore.smettiDiSeguire(1L, 2L));

        verify(relazioneRepository, never()).delete(any(RelazioneUtente.class));
    }

    // Caso aggiuntivo (class diagram, nota GestoreRelazioni, precondizione B1: target assente).
    // Nessuna eccezione, nessuna delete. Nessuna relazione SEGUITO verso un target inesistente
    // viene configurata: lo stato sarebbe incoerente con il modello.
    @Test
    void b1b_target_assente_termina_senza_delete() {
        when(utenteRepository.findById(1L)).thenReturn(Optional.of(giuseppe));
        when(utenteRepository.findById(2L)).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> gestore.smettiDiSeguire(1L, 2L));

        verify(relazioneRepository, never()).delete(any(RelazioneUtente.class));
    }

    // Caso aggiuntivo (class diagram, nota GestoreRelazioni, precondizione B2: relazione SEGUITO assente).
    @Test
    void b2_relazione_seguito_assente_termina_senza_delete() {
        when(utenteRepository.findById(1L)).thenReturn(Optional.of(giuseppe));
        when(utenteRepository.findById(2L)).thenReturn(Optional.of(marianna));
        when(relazioneRepository.findByOrigineAndTipo(giuseppe, TipoRelazione.SEGUITO))
                .thenReturn(List.of());

        assertDoesNotThrow(() -> gestore.smettiDiSeguire(1L, 2L));

        verify(relazioneRepository, never()).delete(any(RelazioneUtente.class));
    }

    private void configuraLetture(List<RelazioneUtente> relazioniSeguite) {
        when(utenteRepository.findById(1L)).thenReturn(Optional.of(giuseppe));
        when(utenteRepository.findById(2L)).thenReturn(Optional.of(marianna));
        when(relazioneRepository.findByOrigineAndTipo(giuseppe, TipoRelazione.SEGUITO))
                .thenReturn(relazioniSeguite);
    }

    private static RelazioneUtente seguito(Utente origine, Utente destinazione) {
        return new RelazioneUtente(TipoRelazione.SEGUITO, origine, destinazione);
    }

    private static Utente creaUtente(String nickname, String nome, Long id)
            throws ReflectiveOperationException {
        Utente utente = new Utente(
                nickname, nome, "Test", new ImpostazioniUtente(nickname + "@example.test", "hash-test"));
        Field campoId = Utente.class.getDeclaredField("idUtente");
        campoId.setAccessible(true);
        campoId.set(utente, id);
        return utente;
    }
}
